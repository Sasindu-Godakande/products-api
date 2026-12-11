package uk.ac.westminster.products_api_week1.Model;


public class PhysicalProduct extends Product implements Discountable {
    private double weightKg;
    private String dimensions;
    private Double discountedPrice;

    private static final double MAX_DISCOUNT = 0.20;

    public PhysicalProduct() {
    }

    public PhysicalProduct(Long id, String name, double price, double weightKg, String dimensions) {
        super(id, name, price);
        this.weightKg = weightKg;
        this.dimensions = dimensions;
    }

    public double getWeightKg() {
        return weightKg;
    }

    public String getDimensions() {
        return dimensions;
    }

    @Override
    public String getSummary() {
        return "Physical: " + getName() + " | Price:" + getPrice()
                + " | Weight (Kg):" + getWeightKg() + " | Product Dimensions:" + getDimensions();
    }

    @Override
    public void applyDiscount(double rate) {
        if (rate < 0 || rate > 1) {
            throw new IllegalArgumentException("Discount rate must be between 0 and 1, but was " + rate);
        }
        double capped = Math.min(rate, MAX_DISCOUNT);
        discountedPrice = getPrice() * (1 - capped);
    }

    @Override
    public double getDiscountedPrice() {
        return (discountedPrice != null) ? discountedPrice : getPrice();
    }
}
