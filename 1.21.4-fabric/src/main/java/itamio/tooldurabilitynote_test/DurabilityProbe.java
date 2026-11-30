package itamio.tooldurabilitynote_test;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import itamio.tooldurabilitynote.DurabilityRuntime;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/** Silent CI probe: crosses 10, 3, 2 and 1 durability and checks one message each. */
public final class DurabilityProbe {
    private DurabilityProbe() {}

    private static final String PREFIX = "TDN_DURABILITY_TEST_RESULT:";
    private static final List<String> EXPECTED = List.of("10", "3", "2", "1");
    private static ServerPlayer targetPlayer;
    private static ItemStack tool;
    private static int startTick;
    private static boolean finished;

    public static void onJoin(ServerPlayer player, int tick) {
        if (targetPlayer == null && player != null) {
            targetPlayer = player;
            startTick = tick;
            System.out.println("[TDN_PROBE] step=begin");
        }
    }

    public static void onTick(MinecraftServer server, int tick) {
        if (finished || targetPlayer == null || server == null) return;
        ServerPlayer player = server.getPlayerList().getPlayers().stream()
                .filter(p -> p == targetPlayer).findFirst().orElse(null);
        if (player == null) { if (tick - startTick > 1200) emit(); return; }
        int t = tick - startTick;
        if (t == 20) {
            tool = new ItemStack(Items.IRON_PICKAXE);
            setRemaining(11);
            player.setItemSlot(EquipmentSlot.MAINHAND, tool);
            DurabilityRuntime.clearNotifications();
            System.out.println("[TDN_PROBE] step=equipped");
        } else if (t == 40) {
            setRemaining(9);
        } else if (t == 60) {
            setRemaining(3);
        } else if (t == 80) {
            setRemaining(1);
        } else if (t >= 100) {
            emit();
        } else if (t > 1800) {
            emit();
        }
    }

    private static void setRemaining(int remaining) {
        tool.setDamageValue(tool.getMaxDamage() - remaining);
    }

    private static void emit() {
        List<String> seen = DurabilityRuntime.getNotifications();
        boolean ok = seen.equals(EXPECTED);
        String line = PREFIX + " " + (ok ? "PASS" : "FAIL")
                + " notifications=" + seen + " expected=" + EXPECTED;
        String text = line + "\n";
        try {
            Files.writeString(Path.of("tdn-durability-result.txt"), text);
            Files.writeString(Path.of("run/tdn-durability-result.txt"), text);
        } catch (Exception ignored) {}
        System.out.println("[TDN_PROBE] " + line);
        finished = true;
    }
}
