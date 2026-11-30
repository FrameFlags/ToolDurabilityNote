package itamio.tooldurabilitynote_test;

import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.event.TickEvent;

@Mod("tooldurabilitynote_test")
public final class DurabilityProbeForgeMod {
    private static int ticks;
    public DurabilityProbeForgeMod() {
        TickEvent.ServerTickEvent.Post.BUS.addListener(event -> DurabilityProbe.onTick(event.server(), ++ticks));
        PlayerEvent.PlayerLoggedInEvent.BUS.addListener(event ->
                DurabilityProbe.onJoin((net.minecraft.server.level.ServerPlayer) event.getEntity(), ticks));
    }
}
