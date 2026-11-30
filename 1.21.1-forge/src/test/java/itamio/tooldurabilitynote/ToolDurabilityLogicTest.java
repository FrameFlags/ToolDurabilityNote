package itamio.tooldurabilitynote;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ToolDurabilityLogicTest {
    @Test void crossesTen() { assertEquals(java.util.List.of(10), ToolDurabilityLogic.crossed(11, 9)); }
    @Test void countdownOnceEach() { assertEquals(java.util.List.of(3, 2, 1), ToolDurabilityLogic.crossed(4, 1)); }
    @Test void brokenIsSingle() {
        assertEquals(java.util.List.of(3, 2, 1), ToolDurabilityLogic.crossed(3, 0));
        assertTrue(ToolDurabilityLogic.isBroken(3, 0));
    }
    @Test void repairNeverWarns() { assertTrue(ToolDurabilityLogic.crossed(5, 8).isEmpty()); }
}
