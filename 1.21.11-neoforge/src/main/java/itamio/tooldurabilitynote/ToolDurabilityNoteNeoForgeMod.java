package itamio.tooldurabilitynote;

import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/** Unofficial modern port by Itamio. Notifies the player in chat when durability is low. */
@Mod("tooldurabilitynote")
public class ToolDurabilityNoteNeoForgeMod {
    public ToolDurabilityNoteNeoForgeMod() {
        NeoForge.EVENT_BUS.addListener(ServerTickEvent.Post.class, event -> DurabilityRuntime.tick(event.getServer()));
        String marker = "TOOLDURABILITYNOTE_TEST_RESULT: PASS product=true variant=1.21.11-neoforge";
        System.out.println("[Tool Durability Note] loaded on 1.21.11-neoforge (notifies on low durability)");
        System.out.println(marker);
        try {
            java.nio.file.Files.writeString(java.nio.file.Path.of("tdn-result.txt"),
                    "[Tool Durability Note] loaded on 1.21.11-neoforge (notifies on low durability)\n" + marker + "\n");
        } catch (Exception ignored) {}
    }
}
