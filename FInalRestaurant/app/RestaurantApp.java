package app;

import model.*;
import service.FileService;
import service.MenuService;
import service.PesananService;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class RestaurantApp {
    private final Scanner input = new Scanner(System.in);
    private final FileService fileService = new FileService();
    private final MenuService menuService = new MenuService(fileService);
    private final PesananService pesananService = new PesananService(menuService, fileService);

    public static void main(String[] args) {
        new RestaurantApp().run();
    }

    private void run() {
        boolean exit = false;
        while (!exit) {
            printMainMenu();
            System.out.print("Pilih menu (1-3): ");
            String choice = input.nextLine().trim();
            switch (choice) {
                case "1": customerMenu(); break;
                case "2": managementMenu(); break;
                case "3": System.out.println("Terima kasih."); exit = true; break;
                default: System.out.println("Pilihan tidak valid");
            }
        }
    }

    private void printMainMenu() {
        System.out.println("----------------------------");
        System.out.println("Menu Utama");
        System.out.println("1. Menu Pelanggan");
        System.out.println("2. Menu Pengelolaan");
        System.out.println("3. Keluar");
        System.out.println("----------------------------");
    }

    private void customerMenu() {
        boolean back = false;
        while (!back) {
            System.out.println("----------------------------");
            System.out.println("Menu Pelanggan");
            System.out.println("1. Lihat Menu & Pesan");
            System.out.println("2. Kembali");
            System.out.println("----------------------------");
            System.out.print("Pilih (1-2): ");
            String c = input.nextLine().trim();
            switch (c) {
                case "1": handleOrdering(); break;
                case "2": back = true; break;
                default: System.out.println("Pilihan tidak valid");
            }
        }
    }

    private void handleOrdering() {
        displayMenuSimple();
        List<String> names = new ArrayList<>();
        List<Integer> quantities = new ArrayList<>();
        System.out.println("Masukkan pesanan seperti: Nama Menu = Jumlah");
        System.out.println("Ketik 'selesai' jika selesai");
        while (true) {
            System.out.print("Pesanan: ");
            String line = input.nextLine().trim();
            if (line.equalsIgnoreCase("selesai")) break;
            String[] parts = line.split("=");
            if (parts.length != 2) {
                System.out.println("Format salah. Gunakan: Nama Menu = Jumlah");
                continue;
            }
            String name = parts[0].trim();
            String sQty = parts[1].trim();
            try {
                int qty = Integer.parseInt(sQty);
                if (qty <= 0) {
                    System.out.println("Jumlah harus > 0");
                    continue;
                }
                if (menuService.findByName(name) == null) {
                    System.out.println("Menu tidak ditemukan: " + name);
                    continue;
                }
                names.add(name);
                quantities.add(qty);
            } catch (NumberFormatException e) {
                System.out.println("Jumlah harus angka");
            }
        }

        if (names.isEmpty()) {
            System.out.println("Tidak ada pesanan.");
            return;
        }

        try {
            Pesanan p = pesananService.createPesanan(names, quantities);
            System.out.println(p.toReceiptString());
            try {
                pesananService.saveReceipt(p);
                System.out.println("Struk tersimpan.");
            } catch (IOException e) {
                System.out.println("Gagal menyimpan struk: " + e.getMessage());
            }
        } catch (IllegalArgumentException e) {
            System.out.println("Kesalahan pesanan: " + e.getMessage());
        }
    }

    private void managementMenu() {
        boolean back = false;
        while (!back) {
            System.out.println("----------------------------");
            System.out.println("Menu Pengelolaan");
            System.out.println("1. Lihat Semua Menu");
            System.out.println("2. Tambah Menu Baru");
            System.out.println("3. Ubah Menu");
            System.out.println("4. Hapus Menu");
            System.out.println("5. Kembali");
            System.out.println("----------------------------");
            System.out.print("Pilih (1-5): ");
            String c = input.nextLine().trim();
            switch (c) {
                case "1": displayMenuDetailed(); break;
                case "2": addMenuInteractive(); break;
                case "3": editMenuInteractive(); break;
                case "4": deleteMenuInteractive(); break;
                case "5": back = true; break;
                default: System.out.println("Pilihan tidak valid");
            }
        }
    }

    private void displayMenuSimple() {
        System.out.println("--- MAKANAN ---");
        List<MenuItem> all = menuService.getAll();
        for (int i = 0; i < all.size(); i++) {
            MenuItem mi = all.get(i);
            if (mi.getCategory().equalsIgnoreCase("Makanan")) {
                System.out.printf("%d. %s\n", i + 1, mi.tampilMenu());
            }
        }
        System.out.println("--- MINUMAN ---");
        for (int i = 0; i < all.size(); i++) {
            MenuItem mi = all.get(i);
            if (mi.getCategory().equalsIgnoreCase("Minuman")) {
                System.out.printf("%d. %s\n", i + 1, mi.tampilMenu());
            }
        }
    }

    private void displayMenuDetailed() {
        List<MenuItem> all = menuService.getAll();
        if (all.isEmpty()) {
            System.out.println("Tidak ada menu.");
            return;
        }
        System.out.println("----------------------------");
        System.out.println("Daftar Menu:");
        for (int i = 0; i < all.size(); i++) {
            MenuItem mi = all.get(i);
            System.out.printf("%d. %s (%s)\n", i + 1, mi.tampilMenu(), mi.getCategory());
        }
        System.out.println("----------------------------");
    }

    private void addMenuInteractive() {
        System.out.print("Nama menu: ");
        String name = input.nextLine().trim();
        if (name.isEmpty()) { System.out.println("Nama tidak boleh kosong"); return; }
        if (menuService.findByName(name) != null) { System.out.println("Menu sudah ada"); return; }
        System.out.print("Harga: ");
        String sPrice = input.nextLine().trim();
        int price;
        try { price = Integer.parseInt(sPrice); if (price <= 0) { System.out.println("Harga > 0"); return; } }
        catch (NumberFormatException e) { System.out.println("Harga harus angka"); return; }
        System.out.println("Kategori: 1. Makanan  2. Minuman");
        System.out.print("Pilih (1-2): ");
        String cat = input.nextLine().trim();
        MenuItem mi;
        if (cat.equals("1")) mi = new Makanan(name, price);
        else if (cat.equals("2")) mi = new Minuman(name, price);
        else { System.out.println("Pilihan kategori tidak valid"); return; }
        try {
            menuService.addMenuItem(mi);
            System.out.println("Menu ditambahkan.");
        } catch (IOException e) {
            System.out.println("Gagal menyimpan menu: " + e.getMessage());
        }
    }

    private void editMenuInteractive() {
        displayMenuDetailed();
        System.out.print("Nomor menu untuk diubah (0 batal): ");
        String s = input.nextLine().trim();
        try {
            int num = Integer.parseInt(s);
            if (num == 0) { System.out.println("Batal"); return; }
            MenuItem old = menuService.getByIndex(num - 1);
            if (old == null) { System.out.println("Nomor tidak valid"); return; }
            System.out.print("Nama baru (enter = tidak ubah): ");
            String newName = input.nextLine().trim();
            System.out.print("Harga baru (enter = tidak ubah): ");
            String sPrice = input.nextLine().trim();
            int newPrice = old.getPrice();
            if (!sPrice.isEmpty()) {
                try { newPrice = Integer.parseInt(sPrice); if (newPrice <= 0) { System.out.println("Harga harus > 0"); return; } }
                catch (NumberFormatException e) { System.out.println("Harga harus angka"); return; }
            }
            if (!newName.isEmpty()) old.setName(newName);
            old.setPrice(newPrice);
            menuService.updateMenuItem(num - 1, old);
            System.out.println("Menu diubah.");
        } catch (NumberFormatException e) {
            System.out.println("Input tidak valid");
        } catch (IOException e) {
            System.out.println("Gagal menyimpan perubahan: " + e.getMessage());
        }
    }

    private void deleteMenuInteractive() {
        displayMenuDetailed();
        System.out.print("Nomor menu untuk dihapus (0 batal): ");
        String s = input.nextLine().trim();
        try {
            int num = Integer.parseInt(s);
            if (num == 0) { System.out.println("Batal"); return; }
            MenuItem mi = menuService.getByIndex(num - 1);
            if (mi == null) { System.out.println("Nomor tidak valid"); return; }
            System.out.print("Yakin hapus? (Ya/Tidak): ");
            String conf = input.nextLine().trim();
            if (!conf.equalsIgnoreCase("Ya")) { System.out.println("Batal"); return; }
            menuService.deleteMenuItem(num - 1);
            System.out.println("Menu dihapus.");
        } catch (NumberFormatException e) {
            System.out.println("Input tidak valid");
        } catch (IOException e) {
            System.out.println("Gagal menghapus: " + e.getMessage());
        }
    }
}
