package model;

public class Transaksi {
    private final String orderId;
    private final String category;
    private final double discount;
    private final int quantity;

    public Transaksi(String orderId, String category, double discount, int quantity) {
        this.orderId = orderId;
        this.category = category;
        this.discount = discount;
        this.quantity = quantity;
    }

    public String getOrderId() { 
        return orderId; 
    }
    public String getCategory() { 
        return category; 
    }
    public double getDiscount() { 
        return discount;
    }
    public int getQuantity() { 
        return quantity; 
    }
    
    @Override
    public String toString() {
        return String.format("%-16s %-16s diskon=%.2f qty=%d", orderId, category, discount, quantity);
    }
}
