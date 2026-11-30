package itamio.tooldurabilitynote;

import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

/** Server-side: notifies players once per crossed durability threshold. */
public final class DurabilityRuntime {
    private DurabilityRuntime() {}

    private static final EquipmentSlot[] SLOTS = {
        EquipmentSlot.MAINHAND, EquipmentSlot.OFFHAND,
        EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET
    };
    private static final WeakHashMap<ServerPlayer, Map<EquipmentSlot, Integer>> LAST = new WeakHashMap<>();
    private static final List<String> NOTIFICATIONS = Collections.synchronizedList(new ArrayList<>());

    public static void tick(MinecraftServer server) {
        if (server == null) return;
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            if (player == null) continue;
            Map<EquipmentSlot, Integer> state = LAST.computeIfAbsent(player, p -> new EnumMap<>(EquipmentSlot.class));
            for (EquipmentSlot slot : SLOTS) {
                ItemStack stack = player.getItemBySlot(slot);
                int remaining = (!stack.isEmpty() && stack.isDamageableItem())
                        ? stack.getMaxDamage() - stack.getDamageValue() : -1;
                Integer previous = state.get(slot);
                state.put(slot, remaining < 0 ? null : remaining);
                if (previous == null || remaining < 0 || remaining >= previous) continue;
                String name = stack.getHoverName().getString();
                for (int value : ToolDurabilityLogic.crossed(previous, remaining)) {
                    notify(player, slot, name, value + " durability remaining!");
                    NOTIFICATIONS.add(String.valueOf(value));
                }
                if (ToolDurabilityLogic.isBroken(previous, remaining)) {
                    notify(player, slot, name, "broken!");
                    NOTIFICATIONS.add("broken");
                }
            }
        }
    }

    private static void notify(ServerPlayer player, EquipmentSlot slot, String name, String detail) {
        String line = "[Tool Durability Note] " + name + " (" + slot.getName() + "): " + detail;
        player.sendSystemMessage(Component.literal(line));
        System.out.println("[TDN_NOTIFY] " + line);
    }

    public static void clearNotifications() { NOTIFICATIONS.clear(); }
    public static List<String> getNotifications() { return new ArrayList<>(NOTIFICATIONS); }
}
