package pro.mir0n.esquire.pacMan;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import pro.mir0n.dataKeep.keep.KeepSqlStore;
import pro.mir0n.esquire.backend.storage.EsqObjectKindStorage;

import static org.assertj.core.api.Assertions.assertThat;

class PacKeepDirectorTest {

    private final PacKeepDirector director = new PacKeepDirector();

    @BeforeAll
    static void loadKinds() {
        EsqObjectKindStorage.getInstance().init((String) null);
    }

    @Test
    @DisplayName("the account's kinds only, each with the account's statement")
    void kinds_areTheAccountsOnly() {
        assertThat(director.kinds()).containsKeys(PacKinds.KIND_CL_ACCT, PacKinds.KIND_MR_ACCT, PacKinds.KIND_P_ACCT)
                .doesNotContainKeys(20, 34);
        assertThat(director.kinds().values()).containsOnly(new PacBiz().auditKey(PacKinds.ACCT));
    }

    @Test
    @DisplayName("the statement it names is in this library, for both databases")
    void statement_isInTheLibrary() {
        KeepSqlStore sql = new KeepSqlStore(director.sqlGroup());
        assertThat(sql.has("postgres", "account")).isTrue();
        assertThat(sql.has("oracle", "account")).isTrue();
    }
}
