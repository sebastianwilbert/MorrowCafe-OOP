package model;

public interface IsDiscount {
    String getDiscountName();

    double getDiscountRate();

    default double applyDiscount(double originalPrice) {
        return originalPrice * getDiscountRate();
    }

    static IsDiscount fromName(String discountName) {
        return DiscountType.fromName(discountName);
    }
}
