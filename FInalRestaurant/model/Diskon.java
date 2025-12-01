package model;

public class Diskon extends MenuItem {
    private int percent; // discount percent

    public Diskon(String name, int percent) {
        super(name, 0, "Diskon");
        this.percent = percent;
    }

    public int getPercent() {
        return percent;
    }

    public void setPercent(int percent) {
        this.percent = percent;
    }

    @Override
    public String tampilMenu() {
        return String.format("%s - %d%%", getName(), percent);
    }

    public double apply(double amount) {
        return amount * percent / 100.0;
    }
}
