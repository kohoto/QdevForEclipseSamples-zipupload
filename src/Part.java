import java.io.Serializable;

public class Part implements Serializable {
    private String id, name, category;
    private int quantity;
    private double price;

    public Part(String id, String name, String category, int quantity, double price) {
        this.id = id; this.name = name; this.category = category;
        this.quantity = quantity; this.price = price;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getCategory() { return category; }
    public int getQuantity() { return quantity; }
    public double getPrice() { return price; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
    
    public Object[] toTableRow() {
        return new Object[]{id, name, category, quantity, price};
    }
}