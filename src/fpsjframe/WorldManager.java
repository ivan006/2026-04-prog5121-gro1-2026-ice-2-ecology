package fpsjframe;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class WorldManager {

    private static final List<World> worlds = new ArrayList<>();

    /**
     * Creates a new World with separate stat sets for Grass, Prey, and Carnivore.
     *
     * @param name           display name (auto-generated if blank/null)
     * @param grassAttack    Grass photosynthesis rate
     * @param grassDefense   Grass shield strength per energy unit
     * @param grassMovement  Grass travel speed toward unclaimed tile
     * @param grassSight     Grass tile-search radius
     * @param preyAttack     Prey bite damage per attack tick
     * @param preyDefense    Prey shield strength per energy unit
     * @param preyMovement   Prey travel speed across the grid
     * @param preySight      Prey vision range for hunting and social checks
     * @param carnAttack     Carnivore bite damage per attack tick
     * @param carnDefense    Carnivore shield strength per energy unit
     * @param carnMovement   Carnivore travel speed across the grid
     * @param carnSight      Carnivore vision range for hunting and social checks
     */
    public static World createWorld(String name,
                                    int grassAttack,  int grassDefense,
                                    int grassMovement, int grassSight,
                                    int preyAttack,   int preyDefense,
                                    int preyMovement,  int preySight,
                                    int carnAttack,   int carnDefense,
                                    int carnMovement,  int carnSight) {
        if (name == null || name.isBlank()) {
            name = "New World " + LocalDateTime.now()
                    .format(DateTimeFormatter.ofPattern("dd MMM yyyy HH:mm"));
        }
        World w = new World(name,
                grassAttack,  grassDefense,  grassMovement,  grassSight,
                preyAttack,   preyDefense,   preyMovement,   preySight,
                carnAttack,   carnDefense,   carnMovement,   carnSight);
        worlds.add(w);
        w.startThread();
        return w;
    }

    public static List<World> getWorlds() {
        return Collections.unmodifiableList(worlds);
    }

    public static void removeWorld(World w) {
        w.pause();
        worlds.remove(w);
    }
}
