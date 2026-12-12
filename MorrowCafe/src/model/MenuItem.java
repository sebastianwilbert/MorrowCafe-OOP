package model;

public abstract class MenuItem {
    public static final String CATEGORY_COFFEE = "Coffee";
    public static final String CATEGORY_NON_COFFEE = "Non-Coffee";
    public static final String CATEGORY_PASTRY = "Pastry";

    private final String menuId;
    private String name;
    private double price;

    public MenuItem(String menuId, String name, double price) {
        this.menuId = menuId;
        this.name = name;
        this.price = price;
    }

    public static MenuItem create(String category, String menuId, String name, double price) {
        if (category == null) {
            throw new IllegalArgumentException("Menu category cannot be null.");
        }
        if (CATEGORY_COFFEE.equalsIgnoreCase(category)) {
            return new Coffee(menuId, name, price);
        } else if (CATEGORY_NON_COFFEE.equalsIgnoreCase(category)) {
            return new NonCoffee(menuId, name, price);
        } else if (CATEGORY_PASTRY.equalsIgnoreCase(category)) {
            return new Pastry(menuId, name, price);
        }
        throw new IllegalArgumentException("Unknown menu category: " + category);
    }

    public String getMenuId() {
        return menuId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public abstract String getCategory();

    public void displayDetails() {
        System.out.printf("%-6s | %-28s | %-12s | Rp%,.0f%n",
                menuId, name, getCategory(), price);
    }
}
