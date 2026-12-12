package model;

public class Pastry extends MenuItem {

    public Pastry(String menuId, String name, double price) {
        super(menuId, name, price);
    }

    @Override
    public String getCategory() {
        return CATEGORY_PASTRY;
    }
}
