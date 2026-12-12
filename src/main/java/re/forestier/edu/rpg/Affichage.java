package re.forestier.edu.rpg;

public class Affichage {
    public static String afficherJoueur(player player) {
        StringBuilder result = new StringBuilder();
        result.append("Joueur ").append(player.Avatar_name).append(" joué par ").append(player.playerName);
        result.append("\nNiveau : ").append(player.retrieveLevel())
                .append(" (XP totale : ").append(player.xp).append(")");
        result.append("\n\nCapacités :");
        player.abilities.forEach((name, level) ->
                result.append("\n   ").append(name).append(" : ").append(level));
        result.append("\n\nInventaire :");
        player.inventory.forEach(item -> result.append("\n   ").append(item.getName()));
        return result.toString();
    }

    public static String afficherJoueurMarkdown(player player) {
        StringBuilder markdown = new StringBuilder();
        markdown.append("# ").append(player.Avatar_name).append("\n\n");
        markdown.append("*Joué par* **").append(player.playerName).append("**\n");
        markdown.append("**Classe :** ").append(player.getAvatarClass()).append("\n");
        markdown.append("**Niveau :** ").append(player.retrieveLevel()).append("\n");
        markdown.append("**XP totale :** ").append(player.getXp()).append("\n");
        markdown.append("**Argent :** ").append(player.money).append("\n\n");
        markdown.append("## Capacités\n");
        player.abilities.forEach((name, level) ->
                markdown.append("* **").append(name).append("** : ").append(level).append("\n"));
        markdown.append("\n## Inventaire\n");
        player.inventory.forEach(item -> markdown.append("* **").append(item.getName())
                .append("** — ").append(item.getDescription())
                .append(" (poids : ").append(item.getWeight())
                .append(", valeur : ").append(item.getValue())
                .append(")\n"));
        markdown.append("\n**Poids porté :** ").append(player.getCurrentWeight())
                .append(" / ").append(player.getMaxCarryWeight());
        return markdown.toString();
    }
}
