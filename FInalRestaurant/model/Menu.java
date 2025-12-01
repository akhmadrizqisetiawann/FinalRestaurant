package model;

// Helper DTO for file parsing / serialization and converting to MenuItem
public class Menu {
    private String type;
    private String name;
    private int price;
    private int extra; // used for diskon percent or future fields

    public Menu(String type, String name, int price, int extra) {
        this.type = type;
        this.name = name;
        this.price = price;
        this.extra = extra;
    }

    public String getType() {
        return type;
    }

    public String getName() {
        return name;
    }

    public int getPrice() {
        return price;
    }

    public int getExtra() {
        return extra;
    }

    public MenuItem toMenuItem() {
        if (type.equalsIgnoreCase("Makanan")) {
            return new Makanan(name, price);
        } else if (type.equalsIgnoreCase("Minuman")) {
            return new Minuman(name, price);
        } else if (type.equalsIgnoreCase("Diskon")) {
            return new Diskon(name, extra);
        } else {
            return null;
        }
    }

    public static Menu fromMenuItem(MenuItem mi) {
        if (mi instanceof Makanan) {
            return new Menu("Makanan", mi.getName(), mi.getPrice(), 0);
        } else if (mi instanceof Minuman) {
            return new Menu("Minuman", mi.getName(), mi.getPrice(), 0);
        } else if (mi instanceof Diskon) {
            Diskon d = (Diskon) mi;
            return new Menu("Diskon", d.getName(), 0, d.getPercent());
        } else {
            return new Menu(mi.getCategory(), mi.getName(), mi.getPrice(), 0);
        }
    }
}
