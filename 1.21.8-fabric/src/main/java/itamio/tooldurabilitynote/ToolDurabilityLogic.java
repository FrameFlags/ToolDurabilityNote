package itamio.tooldurabilitynote;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/** Pure durability rules — no Minecraft dependencies. */
public final class ToolDurabilityLogic {
    private ToolDurabilityLogic() {}

    public static final Set<Integer> THRESHOLDS = Set.of(10, 3);
    public static final int COUNTDOWN = 3;

    /** Values crossed while durability fell from prev to current, highest first. */
    public static List<Integer> crossed(int prev, int current) {
        if (prev <= current || current < 0) return List.of();
        List<Integer> out = new ArrayList<>();
        for (int v = prev - 1; v >= Math.max(current, 0); v--) {
            if (v > 0 && (v <= COUNTDOWN || THRESHOLDS.contains(v))) out.add(v);
        }
        return out;
    }

    /** True when an item reaches exactly zero durability from a usable state. */
    public static boolean isBroken(int prev, int current) {
        return prev > 0 && current == 0;
    }
}
