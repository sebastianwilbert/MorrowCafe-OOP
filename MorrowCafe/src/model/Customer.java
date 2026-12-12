package model;

public class Customer {
    public static final String NO_ID = "-";

    private final String customerId;
    private String name;
    private String customerType;

    public Customer(String name, String customerType, String customerId) {
        this.name = name;
        this.customerType = customerType;
        this.customerId = (customerId == null || customerId.isBlank()) ? NO_ID : customerId;
    }

    public String getCustomerId() {
        return customerId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCustomerType() {
        return customerType;
    }

    public void setCustomerType(String customerType) {
        this.customerType = customerType;
    }

    public boolean hasCustomerId() {
        return !NO_ID.equals(customerId);
    }

    public void displayDetails() {
        System.out.printf("%-12s | %-24s | %-10s%n", customerId, name, customerType);
    }
}
