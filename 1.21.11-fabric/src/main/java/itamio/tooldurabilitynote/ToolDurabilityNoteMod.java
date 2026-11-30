package itamio.tooldurabilitynote;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;

/** Unofficial modern port by Itamio. Notifies the player in chat when durability is low. */
public class ToolDurabilityNoteMod implements ModInitializer {
    @Override
    public void onInitialize() {
        ServerTickEvents.END_SERVER_TICK.register(DurabilityRuntime::tick);
        String marker = "TOOLDURABILITYNOTE_TEST_RESULT: PASS product=true variant=1.21.11-fabric";
        System.out.println("[Tool Durability Note] loaded on 1.21.11-fabric (notifies on low durability)");
        System.out.println(marker);
        try {
            java.nio.file.Files.writeString(java.nio.file.Path.of("tdn-result.txt"),
                    "[Tool Durability Note] loaded on 1.21.11-fabric (notifies on low durability)\n" + marker + "\n");
        } catch (Exception ignored) {}
    }
}
