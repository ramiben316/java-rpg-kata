package re.forestier.edu.rpg;

import java.util.HashMap;
import java.util.List;

public class player {
    public String playerName;
    public String Avatar_name;
    private String AvatarClass;

    public Integer money;
    private Float __real_money__;
    public int level;
    public int healthpoints;
    public int currenthealthpoints;
    protected int xp;

    public HashMap<String, Integer> abilities;
    public Inventory inventory;

    public player(String playerName, String avatar_name, String avatarClass, int money, List<Item> initialInventory) {
        this(playerName, avatar_name, avatarClass, money, initialInventory, 100);
    }

    public player(String playerName, String avatar_name, String avatarClass, int money,
                  List<Item> initialInventory, int maxCarryWeight) {
        if (!avatarClass.equals("ARCHER") && !avatarClass.equals("ADVENTURER")
                && !avatarClass.equals("DWARF") && !avatarClass.equals("GOBLIN")) {
            return;
        }
        Inventory bag = new Inventory(maxCarryWeight);
        if (!bag.addAll(initialInventory) && !initialInventory.isEmpty()) {
            throw new IllegalArgumentException("Initial inventory exceeds maximum weight");
        }
        this.playerName = playerName;
        this.Avatar_name = avatar_name;
        this.AvatarClass = avatarClass;
        this.money = money;
        this.inventory = bag;
        this.abilities = UpdatePlayer.abilitiesPerTypeAndLevel().get(AvatarClass).get(1);
    }

    public String getAvatarClass() { return AvatarClass; }

    public void removeMoney(int amount) throws IllegalArgumentException {
        if (money - amount < 0) {
            throw new IllegalArgumentException("Player can't have a negative money!");
        }
        money -= amount;
    }

    public void addMoney(int amount) { money += amount; }

    /** Returns false without modifying the inventory if the weight limit is exceeded. */
    public boolean addItem(Item item) { return inventory.add(item); }

    /** Sells a single owned item and credits its value. */
    public boolean sell(Item item) {
        if (!inventory.remove(item)) {
            return false;
        }
        money += item.getValue();
        return true;
    }

    public boolean hasItem(String name) {
        return inventory.stream().anyMatch(item -> item.getName().equals(name));
    }

    public int getCurrentWeight() { return inventory.getCurrentWeight(); }
    public int getMaxCarryWeight() { return inventory.getMaxWeight(); }

    public int retrieveLevel() {
        if (xp < 10) return 1;
        if (xp < 27) return 2;
        if (xp < 57) return 3;
        if (xp < 111) return 4;
        return 5;
    }

    public int getXp() { return this.xp; }
}
