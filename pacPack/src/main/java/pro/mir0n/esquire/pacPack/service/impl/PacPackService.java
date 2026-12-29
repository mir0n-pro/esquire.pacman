/*
 *  Esquire frameworks (tm)
 *  pacPack service
 *
 *  Copyright(c) 2001, 2026 mir0n&co www.mir0n.pro
 *  mailto:mir0n.the.programmer@gmail.com
 *
 *  History:
 * 12/28/2026 mir0n  v2.0.7 -- created: every command checks the root path of the caller and the permission on the
 *                   group; the add and the remove of a user lock the row of the group; the tree is told after the
 *                   commit
 */

package pro.mir0n.esquire.pacPack.service.impl;

import jakarta.persistence.EntityManager;
import jakarta.persistence.FlushModeType;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;
import pro.mir0n.esquire.backend.dto.EsqEntity;
import pro.mir0n.esquire.backend.dto.EsqEntityFactory;
import pro.mir0n.esquire.backend.dto.EsqObjectKind;
import pro.mir0n.esquire.backend.dto.access.EsqPermission;
import pro.mir0n.esquire.backend.error.GenericRuntimeException;
import pro.mir0n.esquire.backend.error.PermissionDeniedException;
import pro.mir0n.esquire.backend.error.ResourceNotFoundException;
import pro.mir0n.esquire.backend.o11y.EsqTraced;
import pro.mir0n.esquire.backend.service.RequestContextUtils;
import pro.mir0n.esquire.backend.storage.EsqObjectKindStorage;
import pro.mir0n.esquire.backend.storage.EsqRolesStorage;
import pro.mir0n.esquire.backend.service.EntityFieldUtils;
import pro.mir0n.esquire.common.EsqConstants;
import pro.mir0n.messaging.BusConstants;
import pro.mir0n.messaging.RodEvent;
import pro.mir0n.messaging.bridge.ICommitBridge;
import pro.mir0n.esquire.pacMan.PacKinds;
import pro.mir0n.esquire.pacMan.jpa.entity.EsqUserGroupJpa;
import pro.mir0n.esquire.pacPack.jpa.EsqUserGroupRepository;
import pro.mir0n.esquire.pacPack.messaging.EntityBusAdapter;
import pro.mir0n.esquire.pacPack.service.IPacPackService;

import java.util.LinkedHashMap;
import java.util.Map;

@Slf4j
@Service
@AllArgsConstructor
public class PacPackService implements IPacPackService {

    private static final org.slf4j.Logger devLog = LoggerFactory.getLogger("develop." + PacPackService.class.getName());

    private final EsqUserGroupRepository groupRepository;
    private final TransactionTemplate transactionTemplate;
    private final EntityManager em;
    private final EntityBusAdapter broadcastPublisher;
    private final ICommitBridge audit;

    @Override
    @EsqTraced(name = "esq.svc.ugrp.read", label = "read user group")
    public EsqEntity esquireCommand(int kind, String id, String cmd) {
        String rootPath = RequestContextUtils.getRootPath();
        devLog.debug("srvc: esquireCommand: kind:{}, id:{}, cmd:{}, rootPath:{}", kind, id, cmd, rootPath);

        EsqObjectKind eek = groupKind("esquireCommand", kind);
        EsqUserGroupJpa jpa = groupRepository.detailGroup(id, rootPath);
        requireGroup("esquireCommand", eek, id, jpa);

        EsqEntity ret = EsqEntityFactory.getInstance().createEntity(jpa, null, null);
        devLog.debug("srvc: esquireCommand(2): entity:{}", ret);
        return ret;
    }

    @Override
    @EsqTraced(name = "esq.svc.ugrp.save", label = "save user group")
    public EsqEntity esquireCommandSave(int kind, String id, String cmd, Map<String, Object> fields) {
        String correlationId = RequestContextUtils.getCorrelationId();
        String requestId = RequestContextUtils.requireRequestId();
        String rootPath = RequestContextUtils.getRootPath();
        String uid = RequestContextUtils.getUid();
        devLog.debug("srvc: esquireCommandSave: kind:{}, id:{}, cmd:{}, rootPath:{}", kind, id, cmd, rootPath);

        EsqObjectKind eek = groupKind("esquireCommandSave", kind);
        requirePermission(eek, EsqRolesStorage.AdminCmd.UPDATE, "modify");

        EsqUserGroupJpa group = transactionTemplate.execute(status -> {
            //xxx: the writes are native queries only: COMMIT keeps Hibernate from flushing the entity before them
            em.setFlushMode(FlushModeType.COMMIT);
            return saveGroup(eek, id, fields, rootPath, uid, correlationId, requestId);
        });

        EsqEntity ret = EsqEntityFactory.getInstance().createEntity(group, null, null);
        publishUpdate(ret, requestId, correlationId);
        devLog.debug("srvc: esquireCommandSave(2): entity:{}", ret);
        return ret;
    }

    @Override
    @EsqTraced(name = "esq.svc.ugrp.delete", label = "delete user group")
    public void esquireCommandDelete(int kind, String id, String cmd) {
        String correlationId = RequestContextUtils.getCorrelationId();
        String requestId = RequestContextUtils.requireRequestId();
        String rootPath = RequestContextUtils.getRootPath();
        devLog.debug("srvc: esquireCommandDelete: kind:{}, id:{}, cmd:{}, rootPath:{}", kind, id, cmd, rootPath);

        if (PacKinds.isUserLink(kind)) {
            deleteMember(kind, id, rootPath, requestId, correlationId);
        } else {
            EsqObjectKind eek = groupKind("esquireCommandDelete", kind);
            requirePermission(eek, EsqRolesStorage.AdminCmd.DELETE, "delete");

            Long changeNo = transactionTemplate.execute(status -> {
                em.setFlushMode(FlushModeType.COMMIT);
                return deleteGroup(eek, id, rootPath);
            });

            publishDelete(kind, id, requestId, correlationId, changeNo);
        }
        devLog.debug("srvc: esquireCommandDelete(2): kind:{}, id:{}", kind, id);
    }

    private Long deleteGroup(EsqObjectKind kind, String id, String rootPath) {
        EsqUserGroupJpa group = groupRepository.detailGroupForUpdate(id, rootPath);
        requireGroup("deleteGroup", kind, id, group);
        //xxx: the order is fixed by the database: the group row refers to its path row
        groupRepository.deleteGroup(id);
        groupRepository.deleteEntityPath(id);
        Long ret = group.bumpChangeNo();
        audit.post(RodEvent.Op.DELETE, group.getKind(), id, null, group);
        return ret;
    }

    @Override
    @EsqTraced(name = "esq.svc.ugrp.member", label = "add a user to a group")
    public void esquireCommandMember(int kind, String id, String cmd, String userId) {
        String correlationId = RequestContextUtils.getCorrelationId();
        String requestId = RequestContextUtils.requireRequestId();
        String rootPath = RequestContextUtils.getRootPath();
        devLog.debug("srvc: esquireCommandMember: kind:{}, id:{}, cmd:{}, userId:{}, rootPath:{}", kind, id, cmd, userId, rootPath);

        EsqObjectKind eek = groupKind("esquireCommandMember", kind);
        requirePermission(eek, EsqRolesStorage.AdminCmd.UPDATE, "modify");

        if (!CMD_ADD.equals(cmd)) {
            throw new ResourceNotFoundException("esquireCommandMember", "cmd", cmd);
        }
        Integer userKind = transactionTemplate.execute(status -> {
            em.setFlushMode(FlushModeType.COMMIT);
            //xxx: the lock on the group keeps the check and the write of a member together: two commands on one group
            // go one after the other
            requireGroup("esquireCommandMember", eek, id, groupRepository.detailGroupForUpdate(id, rootPath));
            return addMember(eek, id, userId);
        });
        publishMember(BusConstants.EVENT_CREATE, id, userId, PacKinds.linkKind(userKind), requestId, correlationId);
        devLog.debug("srvc: esquireCommandMember(2): kind:{}, id:{}, cmd:{}, userId:{}", kind, id, cmd, userId);
    }

    private Integer addMember(EsqObjectKind group, String groupId, String userId) {
        Integer ret = groupRepository.candidateKindForUpdate(groupId, userId);
        if (ret == null) {
            throw new ResourceNotFoundException("user under the organization of the group", "usr_id", userId);
        }
        if (!PacKinds.canContain(group, ret)) {
            throw new GenericRuntimeException(group.getTitle() + " cannot contain "
                    + EsqObjectKindStorage.getInstance().get(ret).getTitle());
        }
        if (groupRepository.memberKind(groupId, userId) != null) {
            throw new GenericRuntimeException("The user is already in the group");
        }
        groupRepository.insertMember(groupId, userId);
        return ret;
    }

    //xxx: the id of a shortcut is <group id>~<user id>; to take a user out is to modify the group
    private void deleteMember(int linkKind, String linkId, String rootPath, String requestId, String correlationId) {
        int separator = linkId.indexOf(EsqConstants.SHORTCUT_SEPARATOR);
        if (separator < 1) {
            throw new ResourceNotFoundException("user in the group", "kind, id", linkKind + "," + linkId);
        }
        String groupId = linkId.substring(0, separator);
        String userId = linkId.substring(separator + 1);
        transactionTemplate.executeWithoutResult(status -> {
            em.setFlushMode(FlushModeType.COMMIT);
            EsqUserGroupJpa group = groupRepository.detailGroupForUpdate(groupId, rootPath);
            if (group == null) {
                throw new ResourceNotFoundException("user in the group", "kind, id", linkKind + "," + linkId);
            }
            requirePermission(groupKind("deleteMember", group.getKind()), EsqRolesStorage.AdminCmd.UPDATE, "modify");
            Integer userKind = groupRepository.memberKind(groupId, userId);
            if (userKind == null || PacKinds.linkKind(userKind) != linkKind) {
                throw new ResourceNotFoundException("user in the group", "kind, id", linkKind + "," + linkId);
            }
            groupRepository.deleteMember(groupId, userId);
        });
        publishMember(BusConstants.EVENT_DELETE, groupId, userId, linkKind, requestId, correlationId);
    }

    private EsqUserGroupJpa saveGroup(EsqObjectKind kind, String id, Map<String, Object> fields, String rootPath,
                                      String uid, String correlationId, String requestId) {
        EsqUserGroupJpa ret = groupRepository.detailGroupForUpdate(id, rootPath);
        requireGroup("saveGroup", kind, id, ret);
        if (EntityFieldUtils.applyFields(ret, fields)) {
            groupRepository.updateGroup(id, ret.getName(), ret.getDesc(), ret.bumpChangeNo(), uid, correlationId, requestId);
            audit.post(RodEvent.Op.UPDATE, ret.getKind(), id, null, ret);
        }
        return ret;
    }

    private static EsqObjectKind groupKind(String command, int kind) {
        EsqObjectKind ret = EsqObjectKindStorage.getInstance().get(kind);
        if (!PacKinds.isGroup(ret)) {
            throw new ResourceNotFoundException(command, "kind", String.valueOf(kind));
        }
        return ret;
    }

    //xxx: the kind of the request is the one the permission and the content were read for, so it must be the group's own
    private static void requireGroup(String command, EsqObjectKind kind, String id, EsqUserGroupJpa group) {
        if (group == null || kind.getId() != group.getKind()) {
            throw new ResourceNotFoundException(command, "kind, id", kind.getId() + "," + id);
        }
    }

    private static void requirePermission(EsqObjectKind kind, EsqRolesStorage.AdminCmd cmd, String action) {
        Map<Integer, EsqPermission> permissions =
                EsqRolesStorage.getInstance().findAdminPermissions(RequestContextUtils.getRoles());
        if (permissions == null || !EsqRolesStorage.getInstance().isAdminCmdPermitted(permissions.get(kind.getId()), cmd)) {
            throw new PermissionDeniedException(kind.getTitle(), action);
        }
    }

    private void publishUpdate(EsqEntity group, String requestId, String correlationId) {
        Map<String, Object> text = new LinkedHashMap<>();
        text.put(EsqConstants.TEXT_ID, group.getId());
        text.put(EsqConstants.TEXT_KIND, group.getKind());
        text.put(EsqConstants.TEXT_PARENT_ID, group.getParentId());
        text.put(EsqConstants.TEXT_NAME, group.getName());
        text.put(EsqConstants.TEXT_DESC, group.getDesc());
        publish(group.getKind(), group.getId(), BusConstants.EVENT_UPDATE, requestId, correlationId, text, group.getChangeNo());
    }

    private void publishDelete(int kind, String id, String requestId, String correlationId, Long changeNo) {
        Map<String, Object> text = new LinkedHashMap<>();
        text.put(EsqConstants.TEXT_ID, id);
        text.put(EsqConstants.TEXT_KIND, kind);
        publish(kind, id, BusConstants.EVENT_DELETE, requestId, correlationId, text, changeNo);
    }

    private void publishMember(String eventType, String groupId, String userId, int linkKind, String requestId,
                               String correlationId) {
        String linkId = groupId + EsqConstants.SHORTCUT_SEPARATOR + userId;
        Map<String, Object> text = new LinkedHashMap<>();
        text.put(EsqConstants.TEXT_ID, linkId);
        text.put(EsqConstants.TEXT_KIND, linkKind);
        text.put(EsqConstants.TEXT_PARENT_ID, groupId);
        publish(linkKind, linkId, eventType, requestId, correlationId, text, null);
    }

    //xxx: the change is committed already: a broker that is down must not fail the answer
    private void publish(int kind, String id, String eventType, String requestId, String correlationId,
                         Map<String, Object> text, Long changeNo) {
        try {
            broadcastPublisher.publish(kind, id, eventType, requestId, correlationId, text, changeNo);
        } catch (Exception e) {
            log.error("publish: broadcast failed for event={}, kind={}, id={}: {}", eventType, kind, id, e.getMessage());
            devLog.error("publish: broadcast failed for event={}, kind={}, id={}, requestId={}, correlationId={}: {}",
                    eventType, kind, id, requestId, correlationId, e.getMessage(), e);
        }
    }
}
