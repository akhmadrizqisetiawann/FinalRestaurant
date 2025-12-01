package service;

import model.MenuItem;
import model.Pesanan;

import java.io.IOException;
import java.util.List;

public class PesananService {
    private final MenuService menuService;
    private final FileService fileService;

    public PesananService(MenuService menuService, FileService fileService) {
        this.menuService = menuService;
        this.fileService = fileService;
    }

    public Pesanan createPesanan(List<String> names, List<Integer> quantities) throws IllegalArgumentException {
        if (names.size() != quantities.size()) throw new IllegalArgumentException("Ukuran nama dan kuantitas tidak sama");
        Pesanan p = new Pesanan();
        for (int i = 0; i < names.size(); i++) {
            String name = names.get(i);
            int qty = quantities.get(i);
            if (qty <= 0) throw new IllegalArgumentException("Jumlah harus lebih dari 0");
            MenuItem mi = menuService.findByName(name);
            if (mi == null) throw new IllegalArgumentException("Menu tidak ditemukan: " + name);
            p.addItem(mi, qty);
        }
        return p;
    }

    public void saveReceipt(Pesanan p) throws IOException {
        String text = p.toReceiptString();
        fileService.saveReceipt(text);
    }
}
