package re.forestier.edu.rpg;

import java.util.HashMap;
import java.util.Random;

public class UpdatePlayer {
    // Weight/value are illustrative game-balance choices, not specified by the assignment.
    private static final Item[] objectList = {
            new Item("Lookout Ring", "Prevents surprise attacks", 1, 40),
            new Item("Scroll of Stupidity", "INT-2 when applied to an enemy", 1, 20),
            new Item("Draupnir", "Increases XP gained by 100%", 2, 100),
            new Item("Magic Charm", "Magic +10 for 5 rounds", 1, 35),
            new Item("Rune Staff of Curse", "May burn your enemies or yourself", 4, 60),
            new Item("Combat Edge", "Well, that's an edge", 3, 25),
            new Item("Holy Elixir", "Recover your HP", 1, 15)
    };

    private static HashMap<String, Integer> abilityMap(String[] names, int[] values) {
        HashMap<String, Integer> result = new HashMap<>();
        for (int i = 0; i < names.length; i++) {
            result.put(names[i], values[i]);
        }
        return result;
    }

    public static HashMap<String, HashMap<Integer, HashMap<String, Integer>>> abilitiesPerTypeAndLevel() {
        HashMap<String, HashMap<Integer, HashMap<String, Integer>>> result = new HashMap<>();

        HashMap<Integer, HashMap<String, Integer>> adventurer = new HashMap<>();
        adventurer.put(1, abilityMap(new String[]{"INT", "DEF", "ATK", "CHA"}, new int[]{1, 1, 3, 2}));
        adventurer.put(2, abilityMap(new String[]{"INT", "CHA"}, new int[]{2, 3}));
        adventurer.put(3, abilityMap(new String[]{"ATK", "ALC"}, new int[]{5, 1}));
        adventurer.put(4, abilityMap(new String[]{"DEF"}, new int[]{3}));
        adventurer.put(5, abilityMap(new String[]{"VIS", "DEF"}, new int[]{1, 4}));
        result.put("ADVENTURER", adventurer);

        HashMap<Integer, HashMap<String, Integer>> archer = new HashMap<>();
        archer.put(1, abilityMap(new String[]{"INT", "ATK", "CHA", "VIS"}, new int[]{1, 3, 1, 3}));
        archer.put(2, abilityMap(new String[]{"DEF", "CHA"}, new int[]{1, 2}));
        archer.put(3, abilityMap(new String[]{"ATK"}, new int[]{3}));
        archer.put(4, abilityMap(new String[]{"DEF"}, new int[]{2}));
        archer.put(5, abilityMap(new String[]{"ATK"}, new int[]{4}));
        result.put("ARCHER", archer);

        HashMap<Integer, HashMap<String, Integer>> dwarf = new HashMap<>();
        dwarf.put(1, abilityMap(new String[]{"ALC", "INT", "ATK"}, new int[]{4, 1, 3}));
        dwarf.put(2, abilityMap(new String[]{"DEF", "ALC"}, new int[]{1, 5}));
        dwarf.put(3, abilityMap(new String[]{"ATK"}, new int[]{4}));
        dwarf.put(4, abilityMap(new String[]{"DEF"}, new int[]{2}));
        dwarf.put(5, abilityMap(new String[]{"CHA"}, new int[]{1}));
        result.put("DWARF", dwarf);

        HashMap<Integer, HashMap<String, Integer>> goblin = new HashMap<>();
        goblin.put(1, abilityMap(new String[]{"INT", "ATK", "ALC"}, new int[]{2, 2, 1}));
        goblin.put(2, abilityMap(new String[]{"ATK", "ALC"}, new int[]{3, 4}));
        goblin.put(3, abilityMap(new String[]{"VIS"}, new int[]{1}));
        goblin.put(4, abilityMap(new String[]{"DEF"}, new int[]{1}));
        goblin.put(5, abilityMap(new String[]{"DEF", "ATK"}, new int[]{2, 4}));
        result.put("GOBLIN", goblin);

        return result;
    }

    public static boolean addXp(player player, int xp) {
        int currentLevel = player.retrieveLevel();
        player.xp += xp;
        int newLevel = player.retrieveLevel();
        if (newLevel != currentLevel) {
            // A level-up succeeds even if the bonus item does not fit in the inventory.
            player.addItem(objectList[new Random().nextInt(objectList.length)]);
            HashMap<String, Integer> abilities = abilitiesPerTypeAndLevel()
                    .get(player.getAvatarClass()).get(newLevel);
            player.abilities.putAll(abilities);
            return true;
        }
        return false;
    }

    public static void majFinDeTour(player player) {
        if (player.currenthealthpoints == 0) {
            System.out.println("Le joueur est KO !");
            return;
        }
        if (player.currenthealthpoints < player.healthpoints / 2) {
            switch (player.getAvatarClass()) {
                case "DWARF":
                    player.currenthealthpoints += player.hasItem("Holy Elixir") ? 2 : 1;
                    break;
                case "ARCHER":
                    player.currenthealthpoints += 1;
                    if (player.hasItem("Magic Bow")) {
                        player.currenthealthpoints += player.currenthealthpoints / 8 - 1;
                    }
                    break;
                case "ADVENTURER":
                    player.currenthealthpoints += player.retrieveLevel() < 3 ? 1 : 2;
                    break;
                default:
                    break;
            }
        }
        if (player.currenthealthpoints >= player.healthpoints) {
            player.currenthealthpoints = player.healthpoints;
        }
    }
}
