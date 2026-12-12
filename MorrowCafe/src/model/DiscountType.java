package model;

public enum DiscountType implements IsDiscount {
    STUDENT("Student", 0.10, true),
    MEMBER("Member", 0.15, true),
    REGULAR("Regular", 0.0, false);

    private final String discountName;
    private final double discountRate;
    private final boolean requiresCustomerId;

    DiscountType(String discountName, double discountRate, boolean requiresCustomerId) {
        this.discountName = discountName;
        this.discountRate = discountRate;
        this.requiresCustomerId = requiresCustomerId;
    }

    @Override
    public String getDiscountName() {
        return discountName;
    }

    @Override
    public double getDiscountRate() {
        return discountRate;
    }

    public boolean requiresCustomerId() {
        return requiresCustomerId;
    }

    public static DiscountType fromName(String name) {
        for (DiscountType type : values()) {
            if (type.discountName.equalsIgnoreCase(name)) {
                return type;
            }
        }
        return REGULAR;
    }
}
