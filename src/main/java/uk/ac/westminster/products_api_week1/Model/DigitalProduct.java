package uk.ac.westminster.products_api_week1.Model;

public class DigitalProduct extends Product implements Discountable {
    private String downloadUrl;
    private double fileSizeMb;
    // null until a discount is applied, so getDiscountedPrice() can fall back to the full price
    private Double discountedPrice;

    private static final double MAX_DISCOUNT = 0.20;

    public DigitalProduct() {
    }

    public DigitalProduct(Long id, String name, double price, String downloadUrl, double fileSizeMb) {
        super(id, name, price);
        this.downloadUrl = downloadUrl;
        this.fileSizeMb = fileSizeMb;
    }

    public String getDownloadUrl() {
        return downloadUrl;
    }

    public double getFileSizeMb() {
        return fileSizeMb;
    }

    @Override
    public String getSummary() {
        return "Digital: " + getName() + " | Price:" + getPrice()
                + " | Download:" + getDownloadUrl() + " | File Size:" + getFileSizeMb();
    }

    @Override
    public void applyDiscount(double rate) {
        if (rate < 0 || rate > MAX_DISCOUNT) {
            throw new IllegalArgumentException("Discount must be between 0 and 20%, but was " + rate);
        }
        discountedPrice = getPrice() * (1 - rate);
    }

    @Override
    public double getDiscountedPrice() {
        return (discountedPrice != null) ? discountedPrice : getPrice();
    }
}
