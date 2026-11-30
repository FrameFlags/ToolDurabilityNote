package itamio.tooldurabilitynote_test;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod("tooldurabilitynote_test")
public final class DurabilityProbeForgeMod {
    private static int ticks;
    public DurabilityProbeForgeMod() { MinecraftForge.EVENT_BUS.register(this); }
    @SubscribeEvent
    public void onLogin(PlayerEvent.PlayerLoggedInEvent e) {
        DurabilityProbe.onJoin((net.minecraft.server.level.ServerPlayer) e.getEntity(), ticks);
    }
    @SubscribeEvent
    public void onTick(TickEvent.ServerTickEvent e) { ticks++; DurabilityProbe.onTick(e.getServer(), ticks); }
}
