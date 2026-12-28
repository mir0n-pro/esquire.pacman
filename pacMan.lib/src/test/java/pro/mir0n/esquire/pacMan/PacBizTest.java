package pro.mir0n.esquire.pacMan;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.core.env.StandardEnvironment;
import org.springframework.core.env.MapPropertySource;
import pro.mir0n.esquire.backend.biz.BizLogic;
import pro.mir0n.esquire.backend.dto.EsqEntityFactory;
import pro.mir0n.esquire.backend.dto.entity.EsqOrg;
import pro.mir0n.esquire.backend.dto.EsqObjectKind;
import pro.mir0n.esquire.backend.storage.EsqObjectKindStorage;
import pro.mir0n.esquire.pacMan.dto.entity.EsqAcct;
import pro.mir0n.esquire.pacMan.jpa.entity.EsqAcctJpa;

import java.util.Map;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

class PacBizTest {

    @BeforeAll
    static void start() {
        assertThat(EsqObjectKindStorage.getInstance().init((String) null)).isTrue();
        StandardEnvironment env = new StandardEnvironment();
        env.getPropertySources().addFirst(new MapPropertySource("test",
                Map.of(BizLogic.MODULE_PROPERTY, PacBiz.class.getName())));
        BizLogic.getInstance().start(env);
    }

    @AfterAll
    static void stop() {
        BizLogic.getInstance().stop();
    }

    @Test
    @DisplayName("the shipped kinds file and the pac module fit: the module starts")
    void moduleStarts() {
        assertThat(BizLogic.getInstance().getBiz()).isInstanceOf(PacBiz.class);
    }

    @Test
    @DisplayName("All accounts only lists; the other folders maintain what they list")
    void allAccounts_listOnly() {
        assertThat(EsqObjectKindStorage.getInstance().get(6).isListOnly()).isTrue();
        assertThat(EsqObjectKindStorage.getInstance().get(8).isListOnly()).isFalse();
        assertThat(EsqObjectKindStorage.getInstance().get(34).isListOnly()).isFalse();
    }

    @Test
    @DisplayName("common's factory makes the account through the module, and still makes an org")
    void factory_makesAccount() {
        EsqEntityFactory factory = EsqEntityFactory.getInstance();
        assertThat(factory.createEntity(PacKinds.KIND_CL_ACCT)).isInstanceOf(EsqAcct.class);
        assertThat(factory.createEntity(PacKinds.KIND_P_ACCT)).isInstanceOf(EsqAcct.class);
        assertThat(factory.createEntity(20)).isInstanceOf(EsqOrg.class);
    }

    @Test
    @DisplayName("a row object carries its kind; a kind of another family gives none")
    void entityJpa_onlyForAccounts() {
        PacBiz biz = new PacBiz();
        assertThat(biz.createEntityJpa(PacKinds.KIND_MR_ACCT)).isInstanceOf(EsqAcctJpa.class);
        assertThat(biz.createEntityJpa(PacKinds.KIND_MR_ACCT).getKind()).isEqualTo(PacKinds.KIND_MR_ACCT);
        assertThat(biz.createEntityJpa(20)).isNull();
    }

    @Test
    @DisplayName("encodeStatus: the letters of an account, for every account kind")
    void encodeStatus_account() {
        PacBiz biz = new PacBiz();
        for (int kind : new int[]{PacKinds.KIND_CL_ACCT, PacKinds.KIND_MR_ACCT, PacKinds.KIND_P_ACCT}) {
            assertThat(biz.encodeStatus(kind, "O")).isEqualTo(0);
            assertThat(biz.encodeStatus(kind, "L")).isEqualTo(2);
            assertThat(biz.encodeStatus(kind, "C")).isEqualTo(1);
            assertThat(biz.encodeStatus(kind, "Y")).isEqualTo(0);
            assertThat(biz.encodeStatus(kind, null)).isEqualTo(0);
        }
    }

    @Test
    @DisplayName("encodeStatus: a user goes to the default, the letters of an account mean nothing there")
    void encodeStatus_user_isTheDefault() {
        PacBiz biz = new PacBiz();
        assertThat(biz.encodeStatus(34, "Y")).isEqualTo(1);
        assertThat(biz.encodeStatus(34, "C")).isEqualTo(0);
        assertThat(biz.encodeStatus(34, "L")).isEqualTo(0);
    }

    @Test
    @DisplayName("auditKey: the account's statement for its own family, null for another")
    void auditKey_ownFamilyOnly() {
        assertThat(new PacBiz().auditKey("acct")).isEqualTo("account");
        assertThat(new PacBiz().auditKey("other")).isNull();
    }

    @Test
    @DisplayName("the user group: a family of its own, only listed, and not an account")
    void userGroup() {
        PacBiz biz = new PacBiz();
        EsqObjectKind group = EsqObjectKindStorage.getInstance().get(PacKinds.KIND_GROUP);
        assertThat(biz.ownsFamily(group.getFamily())).isTrue();
        assertThat(PacKinds.isAcct(group)).isFalse();
        assertThat(group.isListOnly()).isTrue();
        assertThat(group.isPathParentOnly()).isTrue();
        assertThat(biz.createEntityJpa(PacKinds.KIND_GROUP)).isNull();
        assertThat(biz.encodeStatus(PacKinds.KIND_GROUP, null)).isEqualTo(0);
        assertThat(biz.auditKey(PacKinds.GROUP)).isNull();
    }

    @Test
    @DisplayName("a member is a shortcut under the group; the numbers of any database class are read")
    void groupMember() {
        GroupMember member = new GroupMember(new Object[]{new BigDecimal(20), 8L, 36, "merchant", "Mer Chant", "1.2.8.",
                'N', 3L, new BigDecimal(1)});
        assertThat(member.isShortcut()).isTrue();
        assertThat(member.getParentId()).isEqualTo("20");
        assertThat(member.getId()).isEqualTo("8");
        assertThat(member.getKind()).isEqualTo(36);
        assertThat(member.getStatus()).isEqualTo("N");
        assertThat(member.getChangeNo()).isEqualTo(3L);
        assertThat(member.getPathChangeNo()).isEqualTo(1L);
    }
}
