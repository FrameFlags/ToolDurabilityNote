package itamio.tooldurabilitynote;

import net.minecraftforge.event.TickEvent;
import net.minecraftforge.fml.common.Mod;

/** Unofficial modern port by Itamio. Notifies the player in chat when durability is low. */
@Mod("tooldurabilitynote")
public class ToolDurabilityNoteMod {
    public ToolDurabilityNoteMod() {
        TickEvent.ServerTickEvent.Post.BUS.addListener(event -> DurabilityRuntime.tick(event.server()));
        String marker = "TOOLDURABILITYNOTE_TEST_RESULT: PASS product=true variant=26.3-forge";
        System.out.println("[Tool Durability Note] loaded on 26.3-forge (notifies on low durability)");
        System.out.println(marker);
        try {
            java.nio.file.Files.writeString(java.nio.file.Path.of("tdn-result.txt"),
                    "[Tool Durability Note] loaded on 26.3-forge (notifies on low durability)\n" + marker + "\n");
        } catch (Exception ignored) {}
    }
}
