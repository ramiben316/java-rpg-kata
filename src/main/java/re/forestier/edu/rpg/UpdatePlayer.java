package re.forestier.edu.rpg;

import java.util.HashMap;
import java.util.Random;

public class UpdatePlayer {

    private final static String[] objectList = {"Lookout Ring : Prevents surprise attacks", "Scroll of Stupidity : INT-2 when applied to an enemy", "Draupnir : Increases XP gained by 100%", "Magic Charm : Magic +10 for 5 rounds", "Rune Staff of Curse : May burn your ennemies... Or yourself. Who knows?", "Combat Edge : Well, that's an edge", "Holy Elixir : Recover your HP"
    };

    private static HashMap<String, Integer> abilityMap(
            String[] names, int[] values) {

        HashMap<String, Integer> abilities = new HashMap<>();

        for (int i = 0; i < names.length; i++) {
            abilities.put(names[i], values[i]);
        }

        return abilities;
    }

    public static HashMap<String, HashMap<Integer, HashMap<String, Integer>>> abilitiesPerTypeAndLevel() {

        HashMap<String, HashMap<Integer, HashMap<String, Integer>>> result =
                new HashMap<>();

        // ADVENTURER
        HashMap<Integer, HashMap<String, Integer>> adventurer =
                new HashMap<>();

        adventurer.put(1, abilityMap(
                new String[]{"INT", "DEF", "ATK", "CHA"},
                new int[]{1, 1, 3, 2}));

        adventurer.put(2, abilityMap(
                new String[]{"INT", "CHA"},
                new int[]{2, 3}));


        adventurer.put(3, abilityMap(
                new String[]{"ATK", "ALC"},
                new int[]{5, 1}));

        adventurer.put(4, abilityMap(
                new String[]{"DEF"},
                new int[]{3}));

        adventurer.put(5, abilityMap(
                new String[]{"VIS", "DEF"},
                new int[]{1, 4}));

        result.put("ADVENTURER", adventurer);

        // ARCHER
        HashMap<Integer, HashMap<String, Integer>> archer =
                new HashMap<>();

        archer.put(1, abilityMap(
                new String[]{"INT", "ATK", "CHA", "VIS"},
                new int[]{1, 3, 1, 3}));

        archer.put(2, abilityMap(
                new String[]{"DEF", "CHA"},
                new int[]{1, 2}));

        archer.put(3, abilityMap(
                new String[]{"ATK"},
                new int[]{3}));

        archer.put(4, abilityMap(
                new String[]{"DEF"},
                new int[]{2}));

        archer.put(5, abilityMap(
                new String[]{"ATK"},
                new int[]{4}));

        result.put("ARCHER", archer);

        // DWARF
        HashMap<Integer, HashMap<String, Integer>> dwarf =
                new HashMap<>();

        dwarf.put(1, abilityMap(
                new String[]{"ALC", "INT", "ATK"},
                new int[]{4, 1, 3}));

        dwarf.put(2, abilityMap(
                new String[]{"DEF", "ALC"},
                new int[]{1, 5}));

        dwarf.put(3, abilityMap(
                new String[]{"ATK"},
                new int[]{4}));

        dwarf.put(4, abilityMap(
                new String[]{"DEF"},
                new int[]{2}));

        dwarf.put(5, abilityMap(
                new String[]{"CHA"},
                new int[]{1}));

        result.put("DWARF", dwarf);

        return result;
    }
    public static boolean addXp(player player, int xp) {
        int currentLevel = player.retrieveLevel();
        player.xp += xp;
        int newLevel = player.retrieveLevel();

        if (newLevel != currentLevel) {
            // Player leveled-up!
            // Give a random object
            Random random = new Random();
            player.inventory.add(objectList[random.nextInt(objectList.length)]);
            // Add/upgrade abilities to player
            HashMap<String, Integer> abilities = abilitiesPerTypeAndLevel().get(player.getAvatarClass()).get(newLevel);
            player.abilities.putAll(abilities);
            return true;
        }
        return false;
    }

    // majFinDeTour met à jour les points de vie
    public static void majFinDeTour(player player) {
        if (player.currenthealthpoints == 0) {
            System.out.println("Le joueur est KO !");
            return;
        }

        if (player.currenthealthpoints < player.healthpoints / 2) {
            switch (player.getAvatarClass()) {
                case "DWARF":
                    player.currenthealthpoints +=
                            player.inventory.contains("Holy Elixir") ? 2 : 1;
                    break;

                case "ARCHER":
                    player.currenthealthpoints += 1;
                    if (player.inventory.contains("Magic Bow")) {
                        player.currenthealthpoints +=
                                player.currenthealthpoints / 8 - 1;
                    }
                    break;

                case "ADVENTURER":
                    player.currenthealthpoints +=
                            player.retrieveLevel() < 3 ? 1 : 2;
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