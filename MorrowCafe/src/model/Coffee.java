package model;

public class Coffee extends MenuItem {

    public Coffee(String menuId, String name, double price) {
        super(menuId, name, price);
    }

    @Override
    public String getCategory() {
        return CATEGORY_COFFEE;
    }
}
