package model;

public class Makanan extends MenuItem {
    public Makanan(String name, int price) {
        super(name, price, "Makanan");
    }

    @Override
    public String tampilMenu() {
        return String.format("%s - Rp%,d", getName(), getPrice());
    }
}
