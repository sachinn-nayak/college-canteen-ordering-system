package canteen.model;

public class OrderItem {
    private final FoodItem foodItem;
    private final int quantity;

    public OrderItem(FoodItem foodItem, int quantity) {
        this.foodItem = foodItem;
        this.quantity = quantity;
    }

    public FoodItem getFoodItem() {
        return foodItem;
    }

    public int getQuantity() {
        return quantity;
    }

    public double getLineTotal() {
        return foodItem.getPrice() * quantity;
    }
}
