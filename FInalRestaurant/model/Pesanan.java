package model;

import java.util.ArrayList;
import java.util.List;

public class Pesanan {
    private final List<MenuItem> items = new ArrayList<>();
    private final List<Integer> quantities = new ArrayList<>();

    public void addItem(MenuItem item, int qty) {
        if (item == null) return;
        items.add(item);
        quantities.add(qty);
    }

    public boolean hasDrink() {
        for (MenuItem mi : items) {
            if (mi.getCategory().equalsIgnoreCase("Minuman")) return true;
        }
        return false;
    }

    public int getTotalPrice() {
        int sum = 0;
        for (int i = 0; i < items.size(); i++) {
            sum += items.get(i).getPrice() * quantities.get(i);
        }
        return sum;
    }

    public int getServiceFee() {
        return 20000;
    }

    public double getTax() {
        return getTotalPrice() * 0.10;
    }

    public double getDiscountAmount() {
        double before = getTotalPrice() + getTax() + getServiceFee();
        if (before > 100000) {
            return before * 0.10;
        }
        return 0;
    }

    public double getFinalTotal() {
        double before = getTotalPrice() + getTax() + getServiceFee();
        return before - getDiscountAmount();
    }

    public String toReceiptString() {
        StringBuilder sb = new StringBuilder();
        sb.append("----------------------------\n");
        sb.append("STRUK PEMBAYARAN\n");
        sb.append("----------------------------\n");
        for (int i = 0; i < items.size(); i++) {
            MenuItem mi = items.get(i);
            int qty = quantities.get(i);
            sb.append(String.format("%s x%d - Rp%,d\n", mi.getName(), qty, mi.getPrice() * qty));
        }
        sb.append("----------------------------\n");
        sb.append(String.format("Total Pesanan: Rp%,d\n", getTotalPrice()));
        sb.append(String.format("Pajak (10%%): Rp%,d\n", (int) getTax()));
        sb.append(String.format("Biaya Pelayanan: Rp%,d\n", getServiceFee()));
        double discount = getDiscountAmount();
        if (discount > 0) {
            sb.append(String.format("Diskon: -Rp%,d\n", (int) discount));
        }
        sb.append(String.format("Total Akhir: Rp%,d\n", (int) getFinalTotal()));
        sb.append("----------------------------\n");
        return sb.toString();
    }
}
