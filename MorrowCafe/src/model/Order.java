package model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Order {
    private final String orderId;
    private final Customer customer;
    private final List<OrderItem> orderedItems;
    private final IsDiscount discount;

    public Order(String orderId, Customer customer, IsDiscount discount) {
        this.orderId = orderId;
        this.customer = customer;
        this.discount = discount;
        this.orderedItems = new ArrayList<>();
    }

    public String getOrderId() {
        return orderId;
    }

    public Customer getCustomer() {
        return customer;
    }

    public List<OrderItem> getOrderedItems() {
        return Collections.unmodifiableList(orderedItems);
    }

    public IsDiscount getDiscount() {
        return discount;
    }

    public void addOrderItem(MenuItem menuItem, int quantity) {
        for (OrderItem existing : orderedItems) {
            if (existing.getMenuItem().getMenuId().equalsIgnoreCase(menuItem.getMenuId())) {
                existing.addQuantity(quantity);
                return;
            }
        }
        orderedItems.add(new OrderItem(menuItem, quantity));
    }

    public double calculateSubtotal() {
        double subtotal = 0;
        for (OrderItem item : orderedItems) {
            subtotal += item.calculateSubtotal();
        }
        return subtotal;
    }

    public double calculateDiscount() {
        return discount.applyDiscount(calculateSubtotal());
    }

    public double calculateTotal() {
        return calculateSubtotal() - calculateDiscount();
    }

    public void displayReceipt() {
        System.out.println("\n========== MORROW CAFE RECEIPT ==========");
        System.out.println("Order ID : " + orderId);
        System.out.println("Customer : " + customer.getName());
        System.out.println("Type     : " + customer.getCustomerType());
        if (customer.hasCustomerId()) {
            System.out.println("Cust ID  : " + customer.getCustomerId());
        }
        System.out.println("-----------------------------------------");

        for (OrderItem item : orderedItems) {
            System.out.printf("%-25s x%-3d Rp%,.0f%n",
                    item.getMenuItem().getName(),
                    item.getQuantity(),
                    item.calculateSubtotal());
        }

        System.out.println("-----------------------------------------");
        System.out.printf("Subtotal          : Rp%,.0f%n", calculateSubtotal());
        System.out.printf("Discount (%s %.0f%%): Rp%,.0f%n",
                discount.getDiscountName(),
                discount.getDiscountRate() * 100,
                calculateDiscount());
        System.out.printf("Total             : Rp%,.0f%n", calculateTotal());
        System.out.println("=========================================");
    }
}
