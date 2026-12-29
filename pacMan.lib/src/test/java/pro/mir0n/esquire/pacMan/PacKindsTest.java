package pro.mir0n.esquire.pacMan;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import pro.mir0n.esquire.backend.storage.EsqObjectKindStorage;

import static org.assertj.core.api.Assertions.assertThat;

class PacKindsTest {

    @BeforeAll
    static void loadKinds() {
        assertThat(EsqObjectKindStorage.getInstance().init((String) null)).isTrue();
    }

    @Test
    void kindsOf_theFamilyWithItsShortcuts() {
        assertThat(PacKinds.kindsOf(PacKinds.ACCT)).containsExactlyInAnyOrder(50, 51, 52, 53, 54, 55);
        assertThat(PacKinds.kindsOf(PacKinds.GROUP)).containsExactly(60);
    }
}
