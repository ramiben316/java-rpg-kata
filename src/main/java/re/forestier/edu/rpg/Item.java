package re.forestier.edu.rpg;

import java.util.Objects;

/** An inventory object with a name, description, weight and selling value. */
public final class Item {
    private final String name;
    private final String description;
    private final int weight;
    private final int value;

    public Item(String name, String description, int weight, int value) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Item name must not be blank");
        }
        if (description == null) {
            throw new IllegalArgumentException("Item description must not be null");
        }
        if (weight < 0 || value < 0) {
            throw new IllegalArgumentException("Weight and value must be non-negative");
        }
        this.name = name;
        this.description = description;
        this.weight = weight;
        this.value = value;
    }

    public String getName() { return name; }
    public String getDescription() { return description; }
    public int getWeight() { return weight; }
    public int getValue() { return value; }

    @Override
    public String toString() { return name; }
}
