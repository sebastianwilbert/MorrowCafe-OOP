package model;

public class NonCoffee extends MenuItem {

    public NonCoffee(String menuId, String name, double price) {
        super(menuId, name, price);
    }

    @Override
    public String getCategory() {
        return CATEGORY_NON_COFFEE;
    }
}
