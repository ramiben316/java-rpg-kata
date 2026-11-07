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



}
