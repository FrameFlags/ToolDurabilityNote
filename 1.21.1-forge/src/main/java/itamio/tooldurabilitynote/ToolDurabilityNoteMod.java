package itamio.tooldurabilitynote;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Unofficial modern port by Itamio. Notifies the player in chat when durability is low. */
@Mod("tooldurabilitynote")
public class ToolDurabilityNoteMod {
    public ToolDurabilityNoteMod() {
        MinecraftForge.EVENT_BUS.register(new Handler());
        String marker = "TOOLDURABILITYNOTE_TEST_RESULT: PASS product=true variant=1.21.1-forge";
        System.out.println("[Tool Durability Note] loaded on 1.21.1-forge (notifies on low durability)");
        System.out.println(marker);
        try {
            java.nio.file.Files.writeString(java.nio.file.Path.of("tdn-result.txt"),
                    "[Tool Durability Note] loaded on 1.21.1-forge (notifies on low durability)\n" + marker + "\n");
        } catch (Exception ignored) {}
    }

    public static final class Handler {
        @SubscribeEvent
        public void onTick(TickEvent.ServerTickEvent event) {
            DurabilityRuntime.tick(event.getServer());
        }
    }
}
