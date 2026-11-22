package re.forestier.edu.rpg;

public class Affichage {

    public static String afficherJoueur(player player) {
        StringBuilder result = new StringBuilder();

        result.append("Joueur ")
                .append(player.Avatar_name)
                .append(" joué par ")
                .append(player.playerName);

        result.append("\nNiveau : ")
                .append(player.retrieveLevel())
                .append(" (XP totale : ")
                .append(player.xp)
                .append(")");

        result.append("\n\nCapacités :");

        player.abilities.forEach((name, level) ->
                result.append("\n   ")
                        .append(name)
                        .append(" : ")
                        .append(level));

        result.append("\n\nInventaire :");

        player.inventory.forEach(item ->
                result.append("\n   ")
                        .append(item));

        return result.toString();
    }
}
