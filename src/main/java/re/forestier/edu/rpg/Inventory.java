package re.forestier.edu.rpg;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Objects;
import java.util.function.UnaryOperator;

/** An item list enforcing its carrying limit, including direct add/addAll/set calls. */
public class Inventory extends ArrayList<Item> {
    private final int maxWeight;

    public Inventory(int maxWeight) {
        if (maxWeight < 0) {
            throw new IllegalArgumentException("Maximum weight must be non-negative");
        }
        this.maxWeight = maxWeight;
    }

    public int getMaxWeight() { return maxWeight; }

    public int getCurrentWeight() {
        int total = 0;
        for (Item item : this) {
            total += item.getWeight();
        }
        return total;
    }

    private boolean fits(long totalWeight) {
        return totalWeight <= maxWeight;
    }

    @Override
    public boolean add(Item item) {
        Objects.requireNonNull(item, "item");
        return fits((long) getCurrentWeight() + item.getWeight()) && super.add(item);
    }

    @Override
    public void add(int index, Item item) {
        Objects.requireNonNull(item, "item");
        if (!fits((long) getCurrentWeight() + item.getWeight())) {
            throw new IllegalStateException("Inventory weight limit exceeded");
        }
        super.add(index, item);
    }

    @Override
    public boolean addAll(Collection<? extends Item> items) {
        return addAll(size(), items);
    }

    @Override
    public boolean addAll(int index, Collection<? extends Item> items) {
        long total = getCurrentWeight();
        for (Item item : items) {
            total += Objects.requireNonNull(item, "item").getWeight();
        }
        // Unlike add(index, ...) this API can report failure with false.
        return fits(total) && super.addAll(index, items);
    }

    @Override
    public Item set(int index, Item item) {
        Objects.requireNonNull(item, "item");
        long newWeight = (long) getCurrentWeight() - get(index).getWeight() + item.getWeight();
        if (!fits(newWeight)) {
            throw new IllegalStateException("Inventory weight limit exceeded");
        }
        return super.set(index, item);
    }

    @Override
    public void replaceAll(UnaryOperator<Item> operator) {
        ArrayList<Item> updated = new ArrayList<>();
        long weight = 0;
        for (Item item : this) {
            Item replacement = Objects.requireNonNull(operator.apply(item), "item");
            updated.add(replacement);
            weight += replacement.getWeight();
        }
        if (!fits(weight)) {
            throw new IllegalStateException("Inventory weight limit exceeded");
        }
        for (int i = 0; i < updated.size(); i++) {
            super.set(i, updated.get(i));
        }
    }
}
