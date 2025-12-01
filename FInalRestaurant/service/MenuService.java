package service;

import model.*;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class MenuService {
    private final List<MenuItem> menuList = new ArrayList<>();
    private final FileService fileService;

    public MenuService(FileService fileService) {
        this.fileService = fileService;
        try {
            List<MenuItem> loaded = fileService.loadMenu();
            if (loaded.isEmpty()) {
                initializeDefaults();
                fileService.saveMenu(menuList);
            } else {
                menuList.addAll(loaded);
            }
        } catch (IOException e) {
            // if file fails to load, initialize defaults and continue
            initializeDefaults();
        }
    }

    private void initializeDefaults() {
        menuList.clear();
        menuList.add(new Makanan("Bakmi Polos", 20000));
        menuList.add(new Makanan("Bakmi Ceker", 30000));
        menuList.add(new Makanan("Bakmi Pangsit", 35000));
        menuList.add(new Makanan("Bakmi Spesial", 50000));
        menuList.add(new Minuman("Es Teh", 10000));
        menuList.add(new Minuman("Jus Jeruk", 10000));
        menuList.add(new Minuman("Kopi Hitam", 8000));
        menuList.add(new Minuman("Air Mineral", 3000));
    }

    public List<MenuItem> getAll() {
        return new ArrayList<>(menuList);
    }

    public void addMenuItem(MenuItem mi) throws IOException {
        menuList.add(mi);
        fileService.saveMenu(menuList);
    }

    public void updateMenuItem(int index, MenuItem mi) throws IOException {
        if (index < 0 || index >= menuList.size()) throw new IndexOutOfBoundsException("Nomor menu tidak valid");
        menuList.set(index, mi);
        fileService.saveMenu(menuList);
    }

    public void deleteMenuItem(int index) throws IOException {
        if (index < 0 || index >= menuList.size()) throw new IndexOutOfBoundsException("Nomor menu tidak valid");
        menuList.remove(index);
        fileService.saveMenu(menuList);
    }

    public MenuItem findByName(String name) {
        for (MenuItem mi : menuList) {
            if (mi.getName().equalsIgnoreCase(name)) return mi;
        }
        return null;
    }

    public MenuItem getByIndex(int index) {
        if (index < 0 || index >= menuList.size()) return null;
        return menuList.get(index);
    }

    public int size() {
        return menuList.size();
    }
}
