package re.forestier.edu;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import re.forestier.edu.rpg.Affichage;
import re.forestier.edu.rpg.UpdatePlayer;
import re.forestier.edu.rpg.player;
import re.forestier.edu.rpg.Item;

import java.util.ArrayList;

import static org.approvaltests.Approvals.verify;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import static org.junit.jupiter.api.Assertions.fail;

public class GlobalTest {

    @Test
    void testAffichageBase() {
        player player = new player("Florian", "Gnognak le Barbare", "ADVENTURER", 200, new ArrayList<>());
        UpdatePlayer.addXp(player, 20);
        player.inventory.clear();

        verify(Affichage.afficherJoueur(player));
    }
    @Test
    void testToString() {
        player p = new player("Flo", "Gob", "GOBLIN", 50, new ArrayList<>());
        p.abilities.clear();
        p.abilities.put("ATK", 2);
        p.addItem(new Item("Sword", "Sharp blade", 3, 10));
        verify(Affichage.afficherJoueurMarkdown(p));
    }
}
