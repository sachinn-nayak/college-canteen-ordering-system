package canteen.model;

public class FoodItem {
    private final int id;
    private final String name;
    private final double price;
    private final int stock;

    public FoodItem(int id, String name, double price, int stock) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.stock = stock;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public double getPrice() {
        return price;
    }

    public int getStock() {
        return stock;
    }

    @Override
    public String toString() {
        return name + " (Rs. " + price + ")";
    }
}
