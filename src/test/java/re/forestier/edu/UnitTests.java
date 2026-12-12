package re.forestier.edu;

import org.junit.jupiter.api.*;
import re.forestier.edu.rpg.Inventory;
import re.forestier.edu.rpg.Affichage;
import re.forestier.edu.rpg.UpdatePlayer;
import re.forestier.edu.rpg.player;
import re.forestier.edu.rpg.Item;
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
    @DisplayName("addMoney adds to the balance")
    void addMoney() {
        player p = new player("a", "b", "DWARF", 100, new ArrayList<>());
        p.addMoney(50);
        assertThat(p.money, is(150));
        p.addMoney(0);
        assertThat(p.money, is(150));
    }

    @Test
    @DisplayName("removing money subtracts from the balance")
    void removeMoney() {
        player p = new player("a", "b", "DWARF", 100, new ArrayList<>());
        p.removeMoney(30);
        assertThat(p.money, is(70));
    }

    @Test
    @DisplayName("removing money brings the balance to zero")
    void removeMoneyToZero() {
        player p = new player("a", "b", "DWARF", 100, new ArrayList<>());
        p.removeMoney(100);
        assertThat(p.money, is(0));
    }
    @Test
    @DisplayName("adding exp returns true and gives an item only when the level goes up")
    void testAddXpLevelUp() {
        player p = new player("a", "b", "ARCHER", 0, new ArrayList<>());

        boolean noLevelUp = UpdatePlayer.addXp(p, 9);
        assertThat(noLevelUp, is(false));
        assertThat(p.inventory.size(), is(0));

        boolean levelUp = UpdatePlayer.addXp(p, 1);
        assertThat(levelUp, is(true));
        assertThat(p.inventory.size(), is(1));
    }

    @Test
    @DisplayName("End of turn: KO, half hp, above half and over max hp")
    void testNoHealing() {
        player ko = new player("a", "b", "DWARF", 0, new ArrayList<>());
        ko.healthpoints = 100;
        ko.currenthealthpoints = 0;
        UpdatePlayer.majFinDeTour(ko);
        assertThat(ko.currenthealthpoints, is(0));

        player half = new player("a", "b", "DWARF", 0, new ArrayList<>());
        half.healthpoints = 100;
        half.currenthealthpoints = 50;
        UpdatePlayer.majFinDeTour(half);
        assertThat(half.currenthealthpoints, is(50));

        player above = new player("a", "b", "DWARF", 0, new ArrayList<>());
        above.healthpoints = 100;
        above.currenthealthpoints = 99;
        UpdatePlayer.majFinDeTour(above);
        assertThat(above.currenthealthpoints, is(99));

        player over = new player("a", "b", "ARCHER", 0, new ArrayList<>());
        over.healthpoints = 100;
        over.currenthealthpoints = 150;
        UpdatePlayer.majFinDeTour(over);
        assertThat(over.currenthealthpoints, is(100));
    }

    @Test
    @DisplayName("End of turn: dwarf under half hp heals 1, or 2 with Holy Elixir")
    void testDwarfHealing() {
        player p = new player("a", "b", "DWARF", 0, new ArrayList<>());
        p.healthpoints = 100;
        p.currenthealthpoints = 10;
        UpdatePlayer.majFinDeTour(p);
        assertThat(p.currenthealthpoints, is(11));

        player withElixir = new player("a", "b", "DWARF", 0, new ArrayList<>());
        withElixir.healthpoints = 100;
        withElixir.currenthealthpoints = 10;
        withElixir.inventory.add(new Item("Holy Elixir", "Heal", 1, 15));
        UpdatePlayer.majFinDeTour(withElixir);
        assertThat(withElixir.currenthealthpoints, is(12));
    }

    @Test
    @DisplayName("End of turn: archer under half hp heals 1, more with Magic Bow")
    void testArcherHealing() {
        player p = new player("a", "b", "ARCHER", 0, new ArrayList<>());
        p.healthpoints = 100;
        p.currenthealthpoints = 10;
        UpdatePlayer.majFinDeTour(p);
        assertThat(p.currenthealthpoints, is(11));

        player withBow = new player("a", "b", "ARCHER", 0, new ArrayList<>());
        withBow.healthpoints = 100;
        withBow.currenthealthpoints = 40;
        withBow.inventory.add(new Item("Magic Bow", "Archery boost", 3, 25));
        UpdatePlayer.majFinDeTour(withBow);
        // 40 + 1 = 41, then 41 + (41 / 8 - 1) = 45
        assertThat(withBow.currenthealthpoints, is(45));
    }

    @Test
    @DisplayName("End of turn: adventurer heals 1 below level 3 and 2 from level 3")
    void testAdventurerHealing() {
        player level1 = new player("a", "b", "ADVENTURER", 0, new ArrayList<>());
        level1.healthpoints = 100;
        level1.currenthealthpoints = 10;
        UpdatePlayer.majFinDeTour(level1);
        assertThat(level1.currenthealthpoints, is(11));

        player level3 = new player("a", "b", "ADVENTURER", 0, new ArrayList<>());
        UpdatePlayer.addXp(level3, 27);
        level3.healthpoints = 100;
        level3.currenthealthpoints = 10;
        UpdatePlayer.majFinDeTour(level3);
        assertThat(level3.currenthealthpoints, is(12));
    }

    @Test
    @DisplayName("Level changes exactly at 10, 27, 57 and 111 xp")
    void testLevels() {
        player p = new player("a", "b", "ARCHER", 0, new ArrayList<>());

        UpdatePlayer.addXp(p, 9);
        assertThat(p.retrieveLevel(), is(1));
        UpdatePlayer.addXp(p, 1);
        assertThat(p.retrieveLevel(), is(2));
        UpdatePlayer.addXp(p, 16);
        assertThat(p.retrieveLevel(), is(2));
        UpdatePlayer.addXp(p, 1);
        assertThat(p.retrieveLevel(), is(3));
        UpdatePlayer.addXp(p, 29);
        assertThat(p.retrieveLevel(), is(3));
        UpdatePlayer.addXp(p, 1);
        assertThat(p.retrieveLevel(), is(4));
        UpdatePlayer.addXp(p, 53);
        assertThat(p.retrieveLevel(), is(4));
        UpdatePlayer.addXp(p, 1);
        assertThat(p.retrieveLevel(), is(5));
    }

    @Test
    @DisplayName("afficherJoueur prints name, level, abilities and inventory")
    void testAffichage() {
        player p = new player("Flo", "Gnognak", "DWARF", 0, new ArrayList<>());
        p.abilities = new HashMap<>();
        p.abilities.put("ATK", 3);
        p.inventory.addAll(List.of(
                new Item("Sword", "Blade", 3, 10),
                new Item("Shield", "Defense", 4, 20)));

        String expected = "Joueur Gnognak joué par Flo"
                + "\nNiveau : 1 (XP totale : 0)"
                + "\n\nCapacités :"
                + "\n   ATK : 3"
                + "\n\nInventaire :"
                + "\n   Sword"
                + "\n   Shield";
        assertThat(Affichage.afficherJoueur(p), is(expected));
    }
    @Test
    @DisplayName("XP getter returns updated XP")
    void testXpGetter() {
        player p = new player("a", "b", "ARCHER", 0, new ArrayList<>());
        UpdatePlayer.addXp(p, 5);
        assertThat(p.getXp(), is(5));
    }

    @Test
    @DisplayName("KO player displays KO message")
    void testKoMessage() {
        player p = new player("a", "b", "DWARF", 0, new ArrayList<>());
        p.currenthealthpoints = 0;
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        PrintStream original = System.out;
        try {
            System.setOut(new PrintStream(output));
            UpdatePlayer.majFinDeTour(p);
        } finally {
            System.setOut(original);
        }
        assertThat(output.toString().trim(), is("Le joueur est KO !"));
    }

    @Test
    @DisplayName("Adventurer abilities upgrade at level 2")
    void testAdventurerLevel2Abilities() {
        player p = new player("a", "b", "ADVENTURER", 0, new ArrayList<>());
        assertThat(p.abilities.get("INT"), is(1));
        assertThat(p.abilities.get("CHA"), is(2));
        UpdatePlayer.addXp(p, 10);
        assertThat(p.retrieveLevel(), is(2));
        assertThat(p.abilities.get("INT"), is(2));
        assertThat(p.abilities.get("CHA"), is(3));
    }

    @Test
    @DisplayName("Goblin abilities at levels 1 to 5")
    void testGoblinAbilities() {
        player p = new player("a", "b", "GOBLIN", 0, new ArrayList<>());
        assertThat(p.getAvatarClass(), is("GOBLIN"));
        assertThat(p.abilities.get("INT"), is(2));
        assertThat(p.abilities.get("ATK"), is(2));
        assertThat(p.abilities.get("ALC"), is(1));
        UpdatePlayer.addXp(p, 10);
        assertThat(p.abilities.get("ATK"), is(3));
        assertThat(p.abilities.get("ALC"), is(4));
        UpdatePlayer.addXp(p, 17);
        assertThat(p.abilities.get("VIS"), is(1));
        UpdatePlayer.addXp(p, 30);
        assertThat(p.abilities.get("DEF"), is(1));
        UpdatePlayer.addXp(p, 54);
        assertThat(p.abilities.get("DEF"), is(2));
        assertThat(p.abilities.get("ATK"), is(4));
    }

    @Test
    @DisplayName("Item fields and inventory weight limit")
    void testItemsAndWeightLimit() {
        player p = new player("a", "b", "ARCHER", 50, new ArrayList<>(), 5);
        Item sword = new Item("Sword", "Sharp blade", 3, 20);
        Item shield = new Item("Shield", "Protective shield", 3, 15);
        assertThat(sword.getName(), is("Sword"));
        assertThat(sword.getDescription(), is("Sharp blade"));
        assertThat(sword.getWeight(), is(3));
        assertThat(sword.getValue(), is(20));
        assertThat(p.addItem(sword), is(true));
        assertThat(p.inventory.add(shield), is(false));
        assertThat(p.inventory.size(), is(1));
        assertThat(p.getCurrentWeight(), is(3));
        assertThat(p.getMaxCarryWeight(), is(5));
    }

    @Test
    @DisplayName("Selling credits value once and frees capacity")
    void testSellItem() {
        player p = new player("a", "b", "GOBLIN", 50, new ArrayList<>(), 5);
        Item sword = new Item("Sword", "Sharp blade", 3, 20);
        assertThat(p.addItem(sword), is(true));
        assertThat(p.sell(sword), is(true));
        assertThat(p.money, is(70));
        assertThat(p.getCurrentWeight(), is(0));
        assertThat(p.sell(sword), is(false));
        assertThat(p.money, is(70));
    }

    @Test
    @DisplayName("Inventory prevents invalid objects and atomic overload")
    void testInventoryAtomicAddAll() {
        player p = new player("a", "b", "DWARF", 0, new ArrayList<>(), 5);
        Item a = new Item("A", "First", 3, 1);
        Item b = new Item("B", "Second", 3, 1);
        assertThat(p.inventory.addAll(List.of(a, b)), is(false));
        assertThat(p.inventory.size(), is(0));
        assertThrows(IllegalArgumentException.class,
                () -> new Item("Bad", "invalid", -1, 0));
    }

    @Test
    @DisplayName("Markdown output contains headings, abilities and items")
    void testMarkdownDisplay() {
        player p = new player("Flo", "Gob", "GOBLIN", 50, new ArrayList<>());
        p.abilities.clear();
        p.abilities.put("ATK", 2);
        p.addItem(new Item("Sword", "Sharp blade", 3, 10));
        String expected = "# Gob\n\n"
                + "*Joué par* **Flo**\n"
                + "**Classe :** GOBLIN\n"
                + "**Niveau :** 1\n"
                + "**XP totale :** 0\n"
                + "**Argent :** 50\n\n"
                + "## Capacités\n"
                + "* **ATK** : 2\n\n"
                + "## Inventaire\n"
                + "* **Sword** — Sharp blade (poids : 3, valeur : 10)\n\n"
                + "**Poids porté :** 3 / 100";
        assertThat(Affichage.afficherJoueurMarkdown(p), is(expected));
    }
    @Test
    @DisplayName("Inventory indexed insertion respects weight limit")
    void testInventoryAddAtIndex() {
        Inventory inventory = new Inventory(5);

        Item sword = new Item("Sword", "Blade", 3, 10);
        Item potion = new Item("Potion", "Healing", 2, 5);
        Item stone = new Item("Stone", "Heavy", 1, 1);

        inventory.add(sword);
        inventory.add(0, potion);

        assertThat(inventory.get(0), is(potion));
        assertThat(inventory.getCurrentWeight(), is(5));

        assertThrows(IllegalStateException.class,
                () -> inventory.add(1, stone));

        assertThat(inventory.size(), is(2));
    }
}
