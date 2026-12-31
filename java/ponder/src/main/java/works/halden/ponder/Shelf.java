package works.halden.ponder;

import java.util.ArrayList;
import java.util.List;
import net.createmod.ponder.api.scene.PonderStoryBoard;

/** The list of scenes. One line per scene: which schematic, which method, which blocks it is about. */
public final class Shelf {
    public record Entry(String schematic, PonderStoryBoard board, List<String> blocks) { }
    private final List<Entry> list = new ArrayList<>();

    /** @param schematic path under assets/haldenponder/ponder, without .nbt
     *  @param blocks full ids. Ids that do not exist are skipped, so a scene may be written before its block is */
    public Shelf add(String schematic, PonderStoryBoard board, String... blocks) { list.add(new Entry(schematic, board, List.of(blocks))); return this; }
    public List<Entry> entries() { return list; }
}
