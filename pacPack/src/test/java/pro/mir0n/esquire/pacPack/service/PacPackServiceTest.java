/*
 *  Esquire frameworks (tm)
 *  pacPack service -- tests
 *
 *  Copyright(c) 2001, 2026 mir0n&co www.mir0n.pro
 *  mailto:mir0n.the.programmer@gmail.com
 */

package pro.mir0n.esquire.pacPack.service;

import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.support.TransactionCallback;
import org.springframework.transaction.support.TransactionTemplate;
import pro.mir0n.esquire.backend.biz.BizLogic;
import pro.mir0n.esquire.backend.dto.EsqEntity;
import pro.mir0n.esquire.backend.dto.EsqObjectKind;
import pro.mir0n.esquire.backend.error.InvalidValueException;
import pro.mir0n.esquire.backend.error.PermissionDeniedException;
import pro.mir0n.esquire.backend.error.ResourceNotFoundException;
import pro.mir0n.esquire.backend.jpa.access.EsqPermissionJpa;
import pro.mir0n.esquire.backend.jpa.access.EsqRoleJpa;
import pro.mir0n.esquire.backend.service.EsqContextHolder;
import pro.mir0n.esquire.backend.service.EsqRequestContext;
import pro.mir0n.esquire.backend.storage.EsqEntityDictionaryStorage;
import pro.mir0n.esquire.backend.storage.EsqObjectKindStorage;
import pro.mir0n.esquire.backend.storage.EsqRolesStorage;
import pro.mir0n.esquire.backend.storage.roles.JpaRolesRepository;
import pro.mir0n.esquire.common.EsqConstants;
import pro.mir0n.esquire.pacMan.PacBiz;
import pro.mir0n.esquire.pacMan.PacKinds;
import pro.mir0n.esquire.pacMan.dto.entity.EsqUserGroup;
import pro.mir0n.esquire.pacMan.jpa.entity.EsqUserGroupJpa;
import pro.mir0n.esquire.pacPack.jpa.EsqUserGroupRepository;
import pro.mir0n.esquire.pacPack.messaging.EntityBusAdapter;
import pro.mir0n.esquire.pacPack.service.impl.PacPackService;
import pro.mir0n.messaging.BusConstants;
import pro.mir0n.messaging.RodEvent;
import pro.mir0n.messaging.bridge.ICommitBridge;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;


import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;

import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PacPackServiceTest {

    private static final int KIND_GROUP = 60;
    private static final int KIND_MERCHANTS = 62;
    private static final String ROOT = "1.2.";
    private static final String ROLE_ADMIN = "ROLE_ADMIN";

    @Mock
    private EsqUserGroupRepository groupRepository;

    @Mock
    private TransactionTemplate transactionTemplate;

    @Mock
    private EntityManager em;

    @Mock
    private EntityBusAdapter broadcastPublisher;

    @Mock
    private ICommitBridge audit;

    private PacPackService service;

    @BeforeAll
    static void initStorage() {
        assertThat(EsqObjectKindStorage.getInstance().init((String) null)).isTrue();
        assertThat(EsqEntityDictionaryStorage.getInstance().init((String) null)).isTrue();
        EsqObjectKindStorage.getInstance().init(new EsqObjectKind(KIND_MERCHANTS, "merchantgroup", "Merchant Group",
                "merchantgroups", "A group for merchants only", false, false, "", true, true, "BTb", null, List.of(37),
                null, false, true, true, "New", "Delete", PacKinds.GROUP));
        BizLogic.getInstance().start(new PacBiz());

        EsqRoleJpa roleJpa = new EsqRoleJpa();
        roleJpa.setId("1");
        roleJpa.setName(ROLE_ADMIN);
        roleJpa.setKind(EsqConstants.KIND_ADMIN_ROLE);
        EsqPermissionJpa permJpa = new EsqPermissionJpa();
        permJpa.setId("60");
        permJpa.setKind(KIND_GROUP);
        permJpa.setFlags("Y,Y,Y");
        EsqPermissionJpa merchantsPerm = new EsqPermissionJpa();
        merchantsPerm.setId("62");
        merchantsPerm.setKind(KIND_MERCHANTS);
        merchantsPerm.setFlags("Y,Y,Y");
        JpaRolesRepository rolesRepo = Mockito.mock(JpaRolesRepository.class);
        when(rolesRepo.roles()).thenReturn(List.of(roleJpa));
        when(rolesRepo.permissions("1")).thenReturn(List.of(permJpa, merchantsPerm));
        EsqRolesStorage.getInstance().init(rolesRepo);
    }

    @AfterAll
    static void stopBiz() {
        BizLogic.getInstance().stop();
    }

    @BeforeEach
    void setUp() {
        service = new PacPackService(groupRepository, transactionTemplate, em, broadcastPublisher, audit);
        EsqContextHolder.set(new EsqRequestContext(null, "req-test", "99", ROOT, List.of(ROLE_ADMIN)));
    }

    @AfterEach
    void tearDown() {
        EsqContextHolder.clear();
    }

    @Test
    @DisplayName("details: the group with its name, description and organization")
    void details_returnsTheGroup() {
        EsqUserGroupJpa jpa = group();
        when(groupRepository.detailGroup("20", ROOT)).thenReturn(jpa);

        EsqEntity ret = service.esquireCommand(KIND_GROUP, "20", "details");

        assertThat(ret).isInstanceOf(EsqUserGroup.class);
        assertThat(ret.getId()).isEqualTo("20");
        assertThat(ret.getName()).isEqualTo("Demo User Group");
        assertThat(ret.getDesc()).isEqualTo("Demonstration user group");
        assertThat(ret.getParentId()).isEqualTo("2");
    }

    @Test
    @DisplayName("details: a group that is not under the caller's root path is not found")
    void details_outOfThePath_notFound() {
        when(groupRepository.detailGroup("20", ROOT)).thenReturn(null);

        assertThatThrownBy(() -> service.esquireCommand(KIND_GROUP, "20", "details"))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    @DisplayName("details: a kind of another family, or an unknown kind, is refused before the database")
    void details_otherKind_refused() {
        assertThatThrownBy(() -> service.esquireCommand(50, "12", "details"))
                .isInstanceOf(ResourceNotFoundException.class);
        assertThatThrownBy(() -> service.esquireCommand(999, "12", "details"))
                .isInstanceOf(ResourceNotFoundException.class);
        verifyNoInteractions(groupRepository);
    }

    @Test
    @DisplayName("save: the row takes the new name, the description and the next change number, and the tree is told")
    void save_writesAndPublishes() {
        inTransaction();
        when(groupRepository.detailGroupForUpdate("20", ROOT)).thenReturn(group());

        EsqEntity ret = service.esquireCommandSave(KIND_GROUP, "20", "save", fields("New name", "New text"));

        assertThat(ret.getName()).isEqualTo("New name");
        verify(groupRepository).updateGroup("20", "New name", "New text", 2L, "99", null, "req-test");
        Map<String, Object> text = new HashMap<>();
        text.put("id", "20");
        text.put("kind", KIND_GROUP);
        text.put("parentId", "2");
        text.put("name", "New name");
        text.put("desc", "New text");
        verify(broadcastPublisher).publish(KIND_GROUP, "20", BusConstants.EVENT_UPDATE, "req-test", null, text, 2L);
        ArgumentCaptor<EsqUserGroupJpa> row = ArgumentCaptor.forClass(EsqUserGroupJpa.class);
        verify(audit).post(eq(RodEvent.Op.UPDATE), eq(KIND_GROUP), eq("20"), isNull(), row.capture());
        assertThat(row.getValue().getChangeNo()).isEqualTo(2L);
        Map<String, Object> body = new HashMap<>();
        row.getValue().fillMap(body);
        assertThat(body).containsEntry("name", "New name").containsEntry("desc", "New text").containsEntry("parentId", "2");
    }

    @Test
    @DisplayName("save: with no field sent nothing is written, to the group and to the audit")
    void save_noField_noAudit() {
        inTransaction();
        when(groupRepository.detailGroupForUpdate("20", ROOT)).thenReturn(group());

        service.esquireCommandSave(KIND_GROUP, "20", "save", Map.of());

        verify(groupRepository, never()).updateGroup(any(), any(), any(), any(), any(), any(), any());
        verifyNoInteractions(audit);
    }

    @Test
    @DisplayName("save: an empty name is refused, and nothing is written")
    void save_badName_refused() {
        inTransaction();
        when(groupRepository.detailGroupForUpdate("20", ROOT)).thenReturn(group());

        for (String name : new String[]{null, "", "  "}) {
            assertThatThrownBy(() -> service.esquireCommandSave(KIND_GROUP, "20", "save", fields(name, "text")))
                    .as("name: %s", name).isInstanceOf(InvalidValueException.class);
        }
        verify(groupRepository, never()).updateGroup(any(), any(), any(), any(), any(), any(), any());
        verifyNoInteractions(broadcastPublisher, audit);
    }

    @Test
    @DisplayName("save: a login without the permission is refused before the database")
    void save_noPermission_refused() {
        EsqContextHolder.set(new EsqRequestContext(null, "req-test", "99", ROOT, List.of("ROLE_OTHER")));

        assertThatThrownBy(() -> service.esquireCommandSave(KIND_GROUP, "20", "save", fields("New name", null)))
                .isInstanceOf(PermissionDeniedException.class);
        verifyNoInteractions(groupRepository, broadcastPublisher, audit);
    }

    @Test
    @DisplayName("save: a group that is not under the caller's root path is not found")
    void save_outOfThePath_notFound() {
        inTransaction();
        assertThatThrownBy(() -> service.esquireCommandSave(KIND_GROUP, "20", "save", fields("New name", null)))
                .isInstanceOf(ResourceNotFoundException.class);
        verifyNoInteractions(broadcastPublisher, audit);
    }

    @Test
    @DisplayName("save: the answer is the same when the broker does not take the event")
    void save_brokerDown_stillSaved() {
        inTransaction();
        when(groupRepository.detailGroupForUpdate("20", ROOT)).thenReturn(group());
        doThrow(new IllegalStateException("broker down")).when(broadcastPublisher)
                .publish(anyInt(), any(), any(), any(), any(), any(), any());

        assertThat(service.esquireCommandSave(KIND_GROUP, "20", "save", fields("New name", null)).getName()).isEqualTo("New name");
    }

    @Test
    @DisplayName("delete: the group row goes before its path row, and the tree is told with the next change number")
    void delete_removesAndPublishes() {
        inTransaction();
        when(groupRepository.detailGroupForUpdate("20", ROOT)).thenReturn(group());

        service.esquireCommandDelete(KIND_GROUP, "20", "delete");

        InOrder order = inOrder(groupRepository, broadcastPublisher);
        order.verify(groupRepository).deleteGroup("20");
        order.verify(groupRepository).deleteEntityPath("20");
        order.verify(broadcastPublisher).publish(KIND_GROUP, "20", BusConstants.EVENT_DELETE, "req-test", null,
                Map.of("id", "20", "kind", KIND_GROUP), 2L);
        ArgumentCaptor<EsqUserGroupJpa> row = ArgumentCaptor.forClass(EsqUserGroupJpa.class);
        verify(audit).post(eq(RodEvent.Op.DELETE), eq(KIND_GROUP), eq("20"), isNull(), row.capture());
        assertThat(row.getValue().getChangeNo()).isEqualTo(2L);
    }

    @Test
    @DisplayName("delete: refused without the permission, and not found out of the caller's root path")
    void delete_refused() {
        inTransaction();
        assertThatThrownBy(() -> service.esquireCommandDelete(KIND_GROUP, "20", "delete"))
                .isInstanceOf(ResourceNotFoundException.class);
        EsqContextHolder.set(new EsqRequestContext(null, "req-test", "99", ROOT, List.of("ROLE_OTHER")));
        assertThatThrownBy(() -> service.esquireCommandDelete(KIND_GROUP, "20", "delete"))
                .isInstanceOf(PermissionDeniedException.class);
        verify(groupRepository, never()).deleteGroup(any());
        verify(groupRepository, never()).deleteEntityPath(any());
        verifyNoInteractions(broadcastPublisher, audit);
    }

    @Test
    @DisplayName("add: a user under the organization, who is not in the group yet, gets a member row")
    void add_insertsTheMember() {
        inTransaction();
        when(groupRepository.detailGroupForUpdate("20", ROOT)).thenReturn(group());
        when(groupRepository.candidateKindForUpdate("20", "10")).thenReturn(34);
        when(groupRepository.memberKind("20", "10")).thenReturn(null);

        service.esquireCommandMember(KIND_GROUP, "20", "add", "10");

        verify(groupRepository).insertMember("20", "10");
        verify(broadcastPublisher).publish(35, "20~10", BusConstants.EVENT_CREATE, "req-test", null,
                Map.of("id", "20~10", "kind", 35, "parentId", "20"), null);
    }

    @Test
    @DisplayName("add: refused for a user of another place, a kind the group does not contain, and a user who is in the group")
    void add_refused() {
        inTransaction();
        when(groupRepository.detailGroupForUpdate("20", ROOT)).thenReturn(group());
        when(groupRepository.candidateKindForUpdate("20", "4")).thenReturn(30);
        when(groupRepository.candidateKindForUpdate("20", "8")).thenReturn(36);
        when(groupRepository.candidateKindForUpdate("20", "15")).thenReturn(null);
        when(groupRepository.memberKind("20", "8")).thenReturn(36);

        assertThatThrownBy(() -> service.esquireCommandMember(KIND_GROUP, "20", "add", "15"))
                .isInstanceOf(ResourceNotFoundException.class);
        assertThatThrownBy(() -> service.esquireCommandMember(KIND_GROUP, "20", "add", "4"))
                .hasMessageStartingWith("User Group cannot contain ");
        assertThatThrownBy(() -> service.esquireCommandMember(KIND_GROUP, "20", "add", "8"))
                .hasMessage("The user is already in the group");
        verify(groupRepository, never()).insertMember(any(), any());
    }

    @Test
    @DisplayName("add: the kinds file says what a group contains: a group for merchants only takes a merchant only")
    void add_byTheContentOfTheKind() {
        inTransaction();
        EsqUserGroupJpa merchants = group();
        merchants.setKind(KIND_MERCHANTS);
        when(groupRepository.detailGroupForUpdate("20", ROOT)).thenReturn(merchants);
        when(groupRepository.candidateKindForUpdate("20", "8")).thenReturn(36);
        when(groupRepository.candidateKindForUpdate("20", "10")).thenReturn(34);
        when(groupRepository.candidateKindForUpdate("20", "9")).thenReturn(32);
        when(groupRepository.memberKind("20", "8")).thenReturn(null);

        service.esquireCommandMember(KIND_MERCHANTS, "20", "add", "8");
        for (String userId : new String[]{"10", "9"}) {
            assertThatThrownBy(() -> service.esquireCommandMember(KIND_MERCHANTS, "20", "add", userId))
                    .hasMessageStartingWith("Merchant Group cannot contain ");
        }
        verify(groupRepository).insertMember("20", "8");
        verify(groupRepository, never()).insertMember("20", "10");
        verify(groupRepository, never()).insertMember("20", "9");
    }

    @Test
    @DisplayName("a group asked for by the kind of another group is not found, in every command")
    void otherGroupKind_notFound() {
        inTransaction();
        EsqUserGroupJpa merchants = group();
        merchants.setKind(KIND_MERCHANTS);
        when(groupRepository.detailGroup("20", ROOT)).thenReturn(merchants);
        when(groupRepository.detailGroupForUpdate("20", ROOT)).thenReturn(merchants);

        assertThatThrownBy(() -> service.esquireCommand(KIND_GROUP, "20", "details"))
                .isInstanceOf(ResourceNotFoundException.class);
        assertThatThrownBy(() -> service.esquireCommandSave(KIND_GROUP, "20", "save", fields("New name", null)))
                .isInstanceOf(ResourceNotFoundException.class);
        assertThatThrownBy(() -> service.esquireCommandDelete(KIND_GROUP, "20", "delete"))
                .isInstanceOf(ResourceNotFoundException.class);
        assertThatThrownBy(() -> service.esquireCommandMember(KIND_GROUP, "20", "add", "10"))
                .isInstanceOf(ResourceNotFoundException.class);
        verify(groupRepository, never()).insertMember(any(), any());
        verifyNoInteractions(broadcastPublisher, audit);
    }

    @Test
    @DisplayName("delete of a shortcut: the member row goes, the group and the user stay, and the tree drops one shortcut")
    void deleteShortcut() {
        inVoidTransaction();
        when(groupRepository.detailGroupForUpdate("20", ROOT)).thenReturn(group());
        when(groupRepository.memberKind("20", "8")).thenReturn(36);

        service.esquireCommandDelete(37, "20~8", "delete");

        verify(groupRepository).deleteMember("20", "8");
        verify(groupRepository, never()).deleteGroup(any());
        verify(groupRepository, never()).deleteEntityPath(any());
        verify(broadcastPublisher).publish(37, "20~8", BusConstants.EVENT_DELETE, "req-test", null,
                Map.of("id", "20~8", "kind", 37, "parentId", "20"), null);
        verifyNoMoreInteractions(broadcastPublisher);
    }

    @Test
    @DisplayName("delete of a shortcut: not found for the id of the user, another group, a user not in it, and the wrong kind")
    void deleteShortcut_notFound() {
        inVoidTransaction();
        when(groupRepository.detailGroupForUpdate("20", ROOT)).thenReturn(group());
        when(groupRepository.memberKind("20", "8")).thenReturn(36);
        when(groupRepository.memberKind("20", "10")).thenReturn(null);
        when(groupRepository.detailGroupForUpdate("21", ROOT)).thenReturn(null);

        for (String id : new String[]{"8", "~8", "21~8", "20~10"}) {
            assertThatThrownBy(() -> service.esquireCommandDelete(37, id, "delete"))
                    .as(id).isInstanceOf(ResourceNotFoundException.class);
        }
        assertThatThrownBy(() -> service.esquireCommandDelete(35, "20~8", "delete"))
                .isInstanceOf(ResourceNotFoundException.class);
        verify(groupRepository, never()).deleteMember(any(), any());
        verifyNoInteractions(broadcastPublisher, audit);
    }

    @Test
    @DisplayName("add, and delete of a shortcut: refused without the permission; add for an unknown group or another command too")
    void member_refused() {
        inTransaction();
        inVoidTransaction();
        assertThatThrownBy(() -> service.esquireCommandMember(KIND_GROUP, "20", "add", "10"))
                .isInstanceOf(ResourceNotFoundException.class);
        for (String cmd : new String[]{"swap", "remove"}) {
            assertThatThrownBy(() -> service.esquireCommandMember(KIND_GROUP, "20", cmd, "10"))
                    .isInstanceOf(ResourceNotFoundException.class);
        }
        when(groupRepository.detailGroupForUpdate("20", ROOT)).thenReturn(group());
        EsqContextHolder.set(new EsqRequestContext(null, "req-test", "99", ROOT, List.of("ROLE_OTHER")));
        assertThatThrownBy(() -> service.esquireCommandMember(KIND_GROUP, "20", "add", "10"))
                .isInstanceOf(PermissionDeniedException.class);
        assertThatThrownBy(() -> service.esquireCommandDelete(37, "20~8", "delete"))
                .isInstanceOf(PermissionDeniedException.class);
        verify(groupRepository, never()).insertMember(any(), any());
        verify(groupRepository, never()).deleteMember(any(), any());
    }

    private void inVoidTransaction() {
        doAnswer(call -> {
            ((Consumer<TransactionStatus>) call.getArgument(0)).accept(null);
            return null;
        }).when(transactionTemplate).executeWithoutResult(any());
    }

    private void inTransaction() {
        when(transactionTemplate.execute(any())).thenAnswer(call ->
                ((TransactionCallback<?>) call.getArgument(0)).doInTransaction(null));
    }

    private static Map<String, Object> fields(String name, String desc) {
        Map<String, Object> ret = new HashMap<>();
        ret.put("name", name);
        ret.put("desc", desc);
        return ret;
    }

    private static EsqUserGroupJpa group() {
        EsqUserGroupJpa ret = new EsqUserGroupJpa();
        ret.setId("20");
        ret.setKind(KIND_GROUP);
        ret.setName("Demo User Group");
        ret.setDesc("Demonstration user group");
        ret.setParentId("2");
        ret.setChangeNo(1L);
        return ret;
    }
}
