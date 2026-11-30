package itamio.tooldurabilitynote_test;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

@Mod("tooldurabilitynote_test")
public final class DurabilityProbeNeoForgeMod {
    private static int ticks;
    public DurabilityProbeNeoForgeMod(IEventBus bus) { NeoForge.EVENT_BUS.register(this); }
    @SubscribeEvent
    public void onLogin(PlayerEvent.PlayerLoggedInEvent e) {
        DurabilityProbe.onJoin((net.minecraft.server.level.ServerPlayer) e.getEntity(), ticks);
    }
    @SubscribeEvent
    public void onTick(ServerTickEvent.Post e) { ticks++; DurabilityProbe.onTick(e.getServer(), ticks); }
}
