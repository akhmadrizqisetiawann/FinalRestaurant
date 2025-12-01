package model;

public class Minuman extends MenuItem {
    public Minuman(String name, int price) {
        super(name, price, "Minuman");
    }

    @Override
    public String tampilMenu() {
        return String.format("%s - Rp%,d", getName(), getPrice());
    }
}
