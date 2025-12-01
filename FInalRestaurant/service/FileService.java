package service;

import model.MenuItem;
import model.Makanan;
import model.Minuman;
import model.Diskon;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class FileService {
    private final String menuFile = "menu.txt";
    private final String receiptFolder = "receipts";

    public FileService() {
        // ensure receipts folder exists
        try {
            Files.createDirectories(Path.of(receiptFolder));
        } catch (IOException ignored) {
        }
    }

    public List<MenuItem> loadMenu() throws IOException {
        List<MenuItem> list = new ArrayList<>();
        File f = new File(menuFile);
        if (!f.exists()) {
            return list; // empty, caller may initialize defaults
        }

        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;
                // format: type|name|price|extra
                String[] parts = line.split("\\|");
                if (parts.length < 3) continue;
                String type = parts[0];
                String name = parts[1];
                int price = 0;
                int extra = 0;
                try {
                    price = Integer.parseInt(parts[2]);
                } catch (NumberFormatException ignored) {}
                if (parts.length >= 4) {
                    try { extra = Integer.parseInt(parts[3]); } catch (NumberFormatException ignored) {}
                }

                if (type.equalsIgnoreCase("Makanan")) {
                    list.add(new Makanan(name, price));
                } else if (type.equalsIgnoreCase("Minuman")) {
                    list.add(new Minuman(name, price));
                } else if (type.equalsIgnoreCase("Diskon")) {
                    list.add(new Diskon(name, extra));
                }
            }
        }

        return list;
    }

    public void saveMenu(List<MenuItem> list) throws IOException {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(menuFile))) {
            for (MenuItem mi : list) {
                if (mi instanceof Makanan) {
                    bw.write("Makanan|" + mi.getName() + "|" + mi.getPrice() + "|0\n");
                } else if (mi instanceof Minuman) {
                    bw.write("Minuman|" + mi.getName() + "|" + mi.getPrice() + "|0\n");
                } else if (mi instanceof Diskon) {
                    Diskon d = (Diskon) mi;
                    bw.write("Diskon|" + mi.getName() + "|0|" + d.getPercent() + "\n");
                }
            }
        }
    }

    public void saveReceipt(String text) throws IOException {
        String fileName = String.format("%s/struk_%d.txt", receiptFolder, System.currentTimeMillis());
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(fileName))) {
            bw.write(text);
        }
    }
}
