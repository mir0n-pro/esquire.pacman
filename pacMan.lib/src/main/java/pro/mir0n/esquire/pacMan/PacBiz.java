/*
 *  Esquire frameworks (tm)
 *  pacMan.lib
 *
 *  Copyright(c) 2001, 2026 mir0n&co www.mir0n.pro
 *  mailto:mir0n.the.programmer@gmail.com
 *
 *  History:
 * 12/13/2026 mir0n  v2.0.5 -- created: the account domain as a biz module (IEsqBiz): the family acct, EsqAcct and
 *                   EsqAcctJpa, the audit key account; insert(), children() and treeNodes() call the service's
 *                   named queries
 * 12/13/2026 mir0n  v2.0.5 -- queries(): biz, the folder of its query files in this library
 * 12/27/2026 mir0n  v2.0.7 -- encodeStatus(): locked is 2, closed is 1; every other kind goes to the default of
 *                   IEsqBiz
 * 12/27/2026 mir0n  v2.0.7 -- the family ugrp, the user group; treeNodes() returns the accounts, the groups and the
 *                   members of the groups; moved() deletes the members who are no longer under the organization of
 *                   the group
 * 12/28/2026 mir0n  v2.0.7 -- the user group is created: entity, row, insert and audit key userGroup;
 *                   deleteRestriction(): an organization that still has user groups, a user who still has accounts
 */

package pro.mir0n.esquire.pacMan;

import jakarta.persistence.EntityManager;
import jakarta.persistence.Query;
import pro.mir0n.esquire.backend.biz.IEsqBiz;
import pro.mir0n.esquire.backend.biz.IEsqBizNode;
import pro.mir0n.esquire.backend.dto.EsqEntity;
import pro.mir0n.esquire.backend.dto.EsqObjectKind;
import pro.mir0n.esquire.backend.jpa.EsqEntityJpa;
import pro.mir0n.esquire.backend.storage.EsqObjectKindStorage;
import pro.mir0n.esquire.pacMan.dto.entity.EsqAcct;
import pro.mir0n.esquire.pacMan.dto.entity.EsqUserGroup;
import pro.mir0n.esquire.pacMan.jpa.entity.EsqAcctJpa;
import pro.mir0n.esquire.pacMan.jpa.entity.EsqUserGroupJpa;

import java.util.ArrayList;
import java.util.List;

/** The pac domain as a biz module: the account and the user group. Its queries are in META-INF/biz, called by name. */
public class PacBiz implements IEsqBiz {

    private static final String QUERY_INSERT   = "EsqAcctJpa.insertAcct";
    private static final String QUERY_INSERT_GROUP = "EsqUserGroupJpa.insertGroup";
    private static final String QUERY_CHILDREN = "EsqAcctJpa.userChildren";
    private static final String QUERY_COUNT_GROUPS = "EsqUserGroupJpa.countGroups";
    private static final String QUERY_COUNT_ACCTS  = "EsqAcctJpa.countAccts";
    private static final String QUERY_LEFT     = "EsqUserGroupJpa.deleteMembersWhoLeft";
    private static final String QUERY_TREE     = "EsqAcctJpa.findAllForTree";
    private static final String QUERY_GROUPS   = "EsqUserGroupJpa.findAllForTree";
    private static final String QUERY_MEMBERS  = "EsqUserGroupJpa.findMembersForTree";

    private static final String QUERIES        = "biz";

    static final String AUDIT_KEY = "account";
    static final String AUDIT_KEY_GROUP = "userGroup";

    private static final String LOCKED = "L";
    private static final String CLOSED = "C";

    static final int STATUS_LOCKED = 2;

    private volatile EntityManager em;

    @Override
    public boolean ownsFamily(String family) {
        return PacKinds.ACCT.equals(family) || PacKinds.GROUP.equals(family);
    }

    @Override
    public String queries() {
        return QUERIES;
    }

    @Override
    public void attach(EntityManager em) {
        this.em = em;
    }

    @Override
    public void stop() {
        this.em = null;
    }

    @Override
    public EsqEntity createEntity(int kind) {
        EsqEntity ret = null;
        if (isAcct(kind)) {
            ret = new EsqAcct();
        } else if (isGroup(kind)) {
            ret = new EsqUserGroup();
        }
        return ret;
    }

    @Override
    public EsqEntityJpa createEntityJpa(int kind) {
        EsqEntityJpa ret = null;
        if (isAcct(kind)) {
            ret = new EsqAcctJpa();
            ret.setKind(kind);
        } else if (isGroup(kind)) {
            ret = new EsqUserGroupJpa();
            ret.setKind(kind);
        }
        return ret;
    }

    @Override
    public void insert(EsqEntityJpa entity, String uid, String correlationId, String requestId) {
        Query query;
        if (isGroup(entity.getKind())) {
            query = em.createNamedQuery(QUERY_INSERT_GROUP);
        } else {
            EsqAcctJpa acct = (EsqAcctJpa) entity;
            query = em.createNamedQuery(QUERY_INSERT);
            query.setParameter("ccy", acct.getCcy());
            query.setParameter("status", acct.getStatus());
            query.setParameter("negativeAllowed", acct.getNegativeAllowed());
        }
        query.setParameter("id", Long.parseLong(entity.getId()));
        query.setParameter("kind", entity.getKind());
        query.setParameter("name", entity.getName());
        query.setParameter("desc", entity.getDesc());
        query.setParameter("parentId", entity.getParentId());
        query.setParameter("uid", uid);
        query.setParameter("correlationId", correlationId);
        query.setParameter("requestId", requestId);
        query.executeUpdate();
        //xxx: the insert goes past the persistence context, so what it holds may be old now
        em.clear();
    }

    @Override
    public void moved(String newPath) {
        em.createNamedQuery(QUERY_LEFT).setParameter("newPath", newPath).executeUpdate();
    }

    @Override
    public String deleteRestriction(int kind, String id) {
        String ret = null;
        EsqObjectKind holder = EsqObjectKindStorage.getInstance().get(kind);
        if (holder.isOrg()) {
            if (hasRows(QUERY_COUNT_GROUPS, id)) {
                ret = "it still has user groups";
            }
        } else if (holder.isUsr()) {
            if (hasRows(QUERY_COUNT_ACCTS, id)) {
                ret = "the user still has accounts";
            }
        }
        return ret;
    }

    private boolean hasRows(String query, String id) {
        Number count = (Number) em.createNamedQuery(query).setParameter("id", id).getSingleResult();
        return count.longValue() > 0;
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<EsqEntityJpa> children(String parentId, String rootPath) {
        Query query = em.createNamedQuery(QUERY_CHILDREN);
        query.setParameter("id", parentId);
        query.setParameter("rootPath", rootPath);
        return query.getResultList();
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<? extends IEsqBizNode> treeNodes() {
        List<IEsqBizNode> ret = new ArrayList<>(em.createNamedQuery(QUERY_TREE).getResultList());
        ret.addAll(em.createNamedQuery(QUERY_GROUPS).getResultList());
        for (Object[] row : (List<Object[]>) em.createNamedQuery(QUERY_MEMBERS).getResultList()) {
            ret.add(new GroupMember(row));
        }
        return ret;
    }

    @Override
    public int encodeStatus(int kind, String status) {
        int ret = STATUS_OK;
        if (isAcct(kind)) {
            if (LOCKED.equals(status)) {
                ret = STATUS_LOCKED;
            } else if (CLOSED.equals(status)) {
                ret = STATUS_DELETED;
            }
        } else {
            ret = IEsqBiz.super.encodeStatus(kind, status);
        }
        return ret;
    }

    @Override
    public String auditKey(String family) {
        String ret = null;
        if (PacKinds.ACCT.equals(family)) {
            ret = AUDIT_KEY;
        } else if (PacKinds.GROUP.equals(family)) {
            ret = AUDIT_KEY_GROUP;
        }
        return ret;
    }

    private static boolean isAcct(int kind) {
        return PacKinds.isAcct(EsqObjectKindStorage.getInstance().get(kind));
    }

    private static boolean isGroup(int kind) {
        return PacKinds.isGroup(EsqObjectKindStorage.getInstance().get(kind));
    }
}
