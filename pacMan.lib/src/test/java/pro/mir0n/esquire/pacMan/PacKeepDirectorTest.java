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
    @DisplayName("the kinds of the account and of the user group, each with its own statement")
    void kinds_areTheDomainsOnly() {
        assertThat(director.kinds()).containsKeys(PacKinds.KIND_CL_ACCT, PacKinds.KIND_MR_ACCT, PacKinds.KIND_P_ACCT)
                .containsEntry(PacKinds.KIND_CL_ACCT, "account").containsEntry(PacKinds.KIND_GROUP, "userGroup")
                .doesNotContainKeys(20, 34);
        assertThat(director.kinds().values()).containsOnly("account", "userGroup");
    }

    @Test
    @DisplayName("the statements it names are in this library, for both databases")
    void statement_isInTheLibrary() {
        KeepSqlStore sql = new KeepSqlStore(director.sqlGroup());
        for (String key : director.kinds().values()) {
            assertThat(sql.has("postgres", key)).as(key).isTrue();
            assertThat(sql.has("oracle", key)).as(key).isTrue();
        }
    }
}
