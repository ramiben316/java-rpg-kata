package re.forestier.edu;

import org.junit.jupiter.api.*;
import re.forestier.edu.rpg.Affichage;
import re.forestier.edu.rpg.UpdatePlayer;
import re.forestier.edu.rpg.player;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.fail;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class UnitTests {

    @Test
    @DisplayName("Sample test")
    void testPlayerName() {
        player player = new player("Florian", "Grognak le barbare", "ADVENTURER", 100, new ArrayList<>());
        assertThat(player.playerName, is("Florian"));
    }

    @Test
    @DisplayName("Impossible to have negative money")
    void testNegativeMoney() {
        player p = new player("Florian", "Grognak le barbare", "ADVENTURER", 100, new ArrayList<>());

        try {
            p.removeMoney(200);
        } catch (IllegalArgumentException e) {
            return;
        }
        fail();
    }

    // ---------- helpers ----------

    private static player make(String cls, int hp, int current) {
        player p = new player("Flo", "Avatar", cls, 0, new ArrayList<>());
        p.healthpoints = hp;
        p.currenthealthpoints = current;
        return p;
    }

    private static player withXp(int xp) {
        player p = new player("Flo", "Avatar", "ARCHER", 0, new ArrayList<>());
        UpdatePlayer.addXp(p, xp);
        return p;
    }

    // ---------- constructor ----------

    @Test
    @DisplayName("Valid classes are accepted and fields are set")
    void constructorValidClasses() {
        for (String cls : new String[]{"ARCHER", "ADVENTURER", "DWARF"}) {
            player p = new player("Flo", "Avatar", cls, 50, new ArrayList<>());
            assertThat(p.playerName, is("Flo"));
            assertThat(p.Avatar_name, is("Avatar"));
            assertThat(p.getAvatarClass(), is(cls));
            assertThat(p.money, is(50));
            assertThat(p.inventory, is(empty()));
            assertThat(p.abilities, is(notNullValue()));
            assertThat(p.getXp(), is(0));
        }
    }

    @Test
    @DisplayName("Invalid class leaves the player uninitialised")
    void constructorInvalidClass() {
        player p = new player("Flo", "Avatar", "WIZARD", 50, new ArrayList<>());
        assertThat(p.getAvatarClass(), is(nullValue()));
        assertThat(p.playerName, is(nullValue()));
        assertThat(p.money, is(nullValue()));
        assertThat(p.abilities, is(nullValue()));
    }

    @Test
    @DisplayName("Class names are case-sensitive")
    void constructorLowercaseClassRejected() {
        player p = new player("Flo", "Avatar", "archer", 50, new ArrayList<>());
        assertThat(p.getAvatarClass(), is(nullValue()));
    }

    @Test
    @DisplayName("Level 1 abilities per class")
    void constructorInitialAbilities() {
        player archer = new player("a", "b", "ARCHER", 0, new ArrayList<>());
        assertThat(archer.abilities.get("ATK"), is(3));
        assertThat(archer.abilities.get("VIS"), is(3));

        player dwarf = new player("a", "b", "DWARF", 0, new ArrayList<>());
        assertThat(dwarf.abilities.get("ALC"), is(4));
        assertThat(dwarf.abilities.get("ATK"), is(3));
    }

    // ---------- money ----------

    @Test
    @DisplayName("addMoney adds to the balance")
    void addMoney() {
        player p = new player("a", "b", "DWARF", 100, new ArrayList<>());
        p.addMoney(50);
        assertThat(p.money, is(150));
        p.addMoney(0);
        assertThat(p.money, is(150));
    }

    @Test
    @DisplayName("removeMoney subtracts from the balance")
    void removeMoney() {
        player p = new player("a", "b", "DWARF", 100, new ArrayList<>());
        p.removeMoney(30);
        assertThat(p.money, is(70));
    }

    @Test
    @DisplayName("removeMoney can bring the balance to exactly zero")
    void removeMoneyToZero() {
        player p = new player("a", "b", "DWARF", 100, new ArrayList<>());
        p.removeMoney(100);
        assertThat(p.money, is(0));
    }

    @Test
    @DisplayName("removeMoney by one too much throws and keeps the balance")
    void removeMoneyTooMuch() {
        player p = new player("a", "b", "DWARF", 100, new ArrayList<>());
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () -> p.removeMoney(101));
        assertThat(e.getMessage(), is("Player can't have a negative money!"));
        assertThat(p.money, is(100));
    }

    // ---------- levels ----------

    @Test
    @DisplayName("Level thresholds: 10 / 27 / 57 / 111")
    void retrieveLevelBoundaries() {
        assertThat(withXp(0).retrieveLevel(), is(1));
        assertThat(withXp(9).retrieveLevel(), is(1));
        assertThat(withXp(10).retrieveLevel(), is(2));
        assertThat(withXp(26).retrieveLevel(), is(2));
        assertThat(withXp(27).retrieveLevel(), is(3));
        assertThat(withXp(56).retrieveLevel(), is(3));
        assertThat(withXp(57).retrieveLevel(), is(4));
        assertThat(withXp(110).retrieveLevel(), is(4));
        assertThat(withXp(111).retrieveLevel(), is(5));
    }

    @Test
    @DisplayName("Level is capped at 5")
    void retrieveLevelCap() {
        assertThat(withXp(100000).retrieveLevel(), is(5));
    }

    @Test
    @DisplayName("getXp returns the accumulated xp")
    void getXp() {
        player p = withXp(5);
        assertThat(p.getXp(), is(5));
        UpdatePlayer.addXp(p, 7);
        assertThat(p.getXp(), is(12));
    }

    // ---------- abilitiesPerTypeAndLevel ----------

    @Test
    @DisplayName("Ability table has the three classes with levels 1 to 5")
    void abilityTableStructure() {
        HashMap<String, HashMap<Integer, HashMap<String, Integer>>> table = UpdatePlayer.abilitiesPerTypeAndLevel();
        assertThat(table.keySet(), containsInAnyOrder("ADVENTURER", "ARCHER", "DWARF"));
        for (String cls : table.keySet()) {
            assertThat(cls, table.get(cls).keySet(), containsInAnyOrder(1, 2, 3, 4, 5));
        }
    }

    @Test
    @DisplayName("Ability table returns a fresh copy on each call")
    void abilityTableIsFresh() {
        UpdatePlayer.abilitiesPerTypeAndLevel().get("DWARF").get(1).put("ATK", 999);
        assertThat(UpdatePlayer.abilitiesPerTypeAndLevel().get("DWARF").get(1).get("ATK"), is(3));
    }

    // ---------- addXp ----------

    @Test
    @DisplayName("addXp without level change returns false and gives no item")
    void addXpNoLevelUp() {
        player p = make("ARCHER", 100, 100);
        boolean leveled = UpdatePlayer.addXp(p, 9);
        assertThat(leveled, is(false));
        assertThat(p.getXp(), is(9));
        assertThat(p.inventory, is(empty()));
    }

    @Test
    @DisplayName("addXp with level change returns true and gives one item")
    void addXpLevelUp() {
        player p = make("ARCHER", 100, 100);
        boolean leveled = UpdatePlayer.addXp(p, 10);
        assertThat(leveled, is(true));
        assertThat(p.retrieveLevel(), is(2));
        assertThat(p.inventory, hasSize(1));
        assertThat(p.inventory.get(0), is(not(emptyOrNullString())));
    }

    @Test
    @DisplayName("Each level-up gives one more item")
    void addXpSuccessiveLevelUps() {
        player p = make("DWARF", 100, 100);
        assertThat(UpdatePlayer.addXp(p, 10), is(true));
        assertThat(UpdatePlayer.addXp(p, 17), is(true));
        assertThat(UpdatePlayer.addXp(p, 1), is(false));
        assertThat(p.retrieveLevel(), is(3));
        assertThat(p.inventory, hasSize(2));
    }

    @Test
    @DisplayName("Archer level 2 abilities are applied on top of level 1")
    void addXpArcherAbilities() {
        player p = make("ARCHER", 100, 100);
        UpdatePlayer.addXp(p, 10);
        assertThat(p.abilities.get("DEF"), is(1));
        assertThat(p.abilities.get("CHA"), is(2));
        assertThat(p.abilities.get("ATK"), is(3));
    }

    @Test
    @DisplayName("Dwarf abilities at levels 3, 4 and 5")
    void addXpDwarfAbilities() {
        player p = make("DWARF", 100, 100);
        UpdatePlayer.addXp(p, 27);
        assertThat(p.abilities.get("ATK"), is(4));
        UpdatePlayer.addXp(p, 30);
        assertThat(p.abilities.get("DEF"), is(2));
        UpdatePlayer.addXp(p, 54);
        assertThat(p.abilities.get("CHA"), is(1));
        assertThat(p.abilities.get("ALC"), is(4));
    }

    @Test
    @DisplayName("Adventurer abilities at levels 3, 4 and 5")
    void addXpAdventurerAbilities() {
        player p = make("ADVENTURER", 100, 100);
        UpdatePlayer.addXp(p, 27);
        assertThat(p.abilities.get("ATK"), is(5));
        assertThat(p.abilities.get("ALC"), is(1));
        UpdatePlayer.addXp(p, 30);
        assertThat(p.abilities.get("DEF"), is(3));
        UpdatePlayer.addXp(p, 54);
        assertThat(p.abilities.get("VIS"), is(1));
        assertThat(p.abilities.get("DEF"), is(4));
    }

    @Test
    @DisplayName("Archer abilities at levels 3, 4 and 5")
    void addXpArcherHigherLevels() {
        player p = make("ARCHER", 100, 100);
        UpdatePlayer.addXp(p, 27);
        assertThat(p.abilities.get("ATK"), is(3));
        UpdatePlayer.addXp(p, 30);
        assertThat(p.abilities.get("DEF"), is(2));
        UpdatePlayer.addXp(p, 54);
        assertThat(p.abilities.get("ATK"), is(4));
    }

    // ---------- majFinDeTour ----------

    @Test
    @DisplayName("KO player is not healed and a message is printed")
    void majKo() {
        player p = make("DWARF", 100, 0);
        PrintStream original = System.out;
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        System.setOut(new PrintStream(out));
        try {
            UpdatePlayer.majFinDeTour(p);
        } finally {
            System.setOut(original);
        }
        assertThat(p.currenthealthpoints, is(0));
        assertThat(out.toString(), containsString("Le joueur est KO !"));
    }

    @Test
    @DisplayName("Dwarf below half HP heals 1")
    void majDwarfLowHp() {
        player p = make("DWARF", 100, 10);
        UpdatePlayer.majFinDeTour(p);
        assertThat(p.currenthealthpoints, is(11));
    }

    @Test
    @DisplayName("Dwarf with Holy Elixir below half HP heals 2")
    void majDwarfWithElixir() {
        player p = make("DWARF", 100, 10);
        p.inventory.add("Holy Elixir");
        UpdatePlayer.majFinDeTour(p);
        assertThat(p.currenthealthpoints, is(12));
    }

    @Test
    @DisplayName("Archer below half HP heals 1")
    void majArcherLowHp() {
        player p = make("ARCHER", 100, 10);
        UpdatePlayer.majFinDeTour(p);
        assertThat(p.currenthealthpoints, is(11));
    }

    @Test
    @DisplayName("Archer with Magic Bow below half HP gets the bonus")
    void majArcherWithBow() {
        player p = make("ARCHER", 100, 40);
        p.inventory.add("Magic Bow");
        UpdatePlayer.majFinDeTour(p);
        // 40 + 1 = 41, then 41 + (41 / 8 - 1) = 45
        assertThat(p.currenthealthpoints, is(45));
    }

    @Test
    @DisplayName("Level 1 adventurer below half HP heals 1 (2 - 1)")
    void majAdventurerLevel1() {
        player p = make("ADVENTURER", 100, 10);
        UpdatePlayer.majFinDeTour(p);
        assertThat(p.currenthealthpoints, is(11));
    }

    @Test
    @DisplayName("Level 3 adventurer below half HP heals 2")
    void majAdventurerLevel3() {
        player p = make("ADVENTURER", 100, 10);
        UpdatePlayer.addXp(p, 27);
        UpdatePlayer.majFinDeTour(p);
        assertThat(p.currenthealthpoints, is(12));
    }

    @Test
    @DisplayName("At exactly half HP nobody is healed")
    void majExactlyHalf() {
        for (String cls : new String[]{"ARCHER", "ADVENTURER", "DWARF"}) {
            player p = make(cls, 100, 50);
            UpdatePlayer.majFinDeTour(p);
            assertThat(cls, p.currenthealthpoints, is(50));
        }
    }

    @Test
    @DisplayName("Above half but below max HP is unchanged")
    void majAboveHalf() {
        player p = make("DWARF", 100, 99);
        UpdatePlayer.majFinDeTour(p);
        assertThat(p.currenthealthpoints, is(99));
    }

    @Test
    @DisplayName("Full HP stays at max")
    void majFullHp() {
        player p = make("DWARF", 100, 100);
        UpdatePlayer.majFinDeTour(p);
        assertThat(p.currenthealthpoints, is(100));
    }

    @Test
    @DisplayName("HP above max is capped to max")
    void majOverMaxIsCapped() {
        player p = make("ARCHER", 100, 150);
        UpdatePlayer.majFinDeTour(p);
        assertThat(p.currenthealthpoints, is(100));
    }

    // ---------- Affichage ----------

    @Test
    @DisplayName("Affichage: exact output with controlled abilities and inventory")
    void affichageExactOutput() {
        player p = new player("Flo", "Gnognak", "DWARF", 0, new ArrayList<>());
        p.abilities = new HashMap<>();
        p.abilities.put("ATK", 3);
        p.inventory = new ArrayList<>(List.of("Sword", "Shield"));

        assertThat(Affichage.afficherJoueur(p),
                is("Joueur Gnognak joué par Flo"
                        + "\nNiveau : 1 (XP totale : 0)"
                        + "\n\nCapacités :"
                        + "\n   ATK : 3"
                        + "\n\nInventaire :"
                        + "\n   Sword"
                        + "\n   Shield"));
    }

    @Test
    @DisplayName("Affichage: empty abilities and inventory still print the headers")
    void affichageEmptySections() {
        player p = new player("Flo", "Gnognak", "ARCHER", 0, new ArrayList<>());
        p.abilities = new HashMap<>();

        assertThat(Affichage.afficherJoueur(p),
                is("Joueur Gnognak joué par Flo"
                        + "\nNiveau : 1 (XP totale : 0)"
                        + "\n\nCapacités :"
                        + "\n\nInventaire :"));
    }

    @Test
    @DisplayName("Affichage: level and xp reflect the player's progress")
    void affichageLevelAndXp() {
        player p = new player("Flo", "Gnognak", "DWARF", 0, new ArrayList<>());
        UpdatePlayer.addXp(p, 27);
        assertThat(Affichage.afficherJoueur(p), containsString("Niveau : 3 (XP totale : 27)"));
    }

    @Test
    @DisplayName("Affichage: every ability of a real class is listed")
    void affichageListsAllAbilities() {
        player p = new player("Flo", "Gnognak", "DWARF", 0, new ArrayList<>());
        String s = Affichage.afficherJoueur(p);
        assertThat(s, containsString("\n   ALC : 4"));
        assertThat(s, containsString("\n   INT : 1"));
        assertThat(s, containsString("\n   ATK : 3"));
    }

    // ---------- Main ----------

    @Test
    @DisplayName("Main runs and prints the player before and after the second xp gain")
    void mainOutput() {
        PrintStream original = System.out;
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        System.setOut(new PrintStream(out));
        try {
            Main.main(new String[0]);
        } finally {
            System.setOut(original);
        }
        String s = out.toString();
        assertThat(s, containsString("Joueur Ruzberg de Rivehaute joué par Florian"));
        assertThat(s, containsString("Niveau : 2 (XP totale : 15)"));
        assertThat(s, containsString("------------------"));
        assertThat(s, containsString("Niveau : 3 (XP totale : 35)"));
    }
}
