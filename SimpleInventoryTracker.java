import java.util.*;
import java.io.*;

public class SimpleInventoryTracker {

    static class Item {
        String id, name;
        int qty;
        double price;

        Item(String id, String name, int qty, double price) {
            this.id = id;
            this.name = name;
            this.qty = qty;
            this.price = price;
        }

        public String toString() {
            return id + " | " + name + " | Qty: " + qty
                    + " | Price: " + price;
        }
    }

    static ArrayList<Item> items = new ArrayList<>();
    static Scanner sc = new Scanner(System.in);
    static int nextId = 101;

    public static void main(String[] args) {
        loadItems();

        int choice = 0;

        while (choice != 7) {
            System.out.println("\n--- INVENTORY TRACKER ---");
            System.out.println("1. Add Item");
            System.out.println("2. Display Items");
            System.out.println("3. Search Item");
            System.out.println("4. Sell Item");
            System.out.println("5. Low Stock Report");
            System.out.println("6. Sort by Quantity");
            System.out.println("7. Exit");

            System.out.print("Enter choice: ");

            try {
                choice = Integer.parseInt(sc.nextLine());
            } catch (Exception e) {
                choice = 0;
            }

            switch (choice) {
                case 1: addItem(); break;
                case 2: displayItems(); break;
                case 3: searchItem(); break;
                case 4: sellItem(); break;
                case 5: lowStock(); break;
                case 6: sortItems(); break;
                case 7:
                    saveItems();
                    System.out.println("Thank you!");
                    break;
                default:
                    System.out.println("Invalid choice!");
            }
        }
    }

    static void addItem() {
        System.out.print("Enter name: ");
        String name = sc.nextLine();

        System.out.print("Enter quantity: ");
        int qty = Integer.parseInt(sc.nextLine());

        System.out.print("Enter price: ");
        double price = Double.parseDouble(sc.nextLine());

        if (name.trim().isEmpty() || qty < 0 || price <= 0) {
            System.out.println("Invalid details!");
            return;
        }

        String id = "I" + nextId++;

        items.add(new Item(id, name, qty, price));
        saveItems();

        System.out.println("Item added. ID: " + id + " | "
                + name + " | Qty: " + qty + " | " + price);
    }

    static void displayItems() {
        if (items.isEmpty()) {
            System.out.println("No items found.");
            return;
        }

        for (Item i : items) {
            System.out.println(i);
        }
    }

    static void searchItem() {
        System.out.print("Enter item ID or name: ");
        String key = sc.nextLine();

        boolean found = false;

        for (Item i : items) {
            if (i.id.equalsIgnoreCase(key)
                    || i.name.equalsIgnoreCase(key)) {
                System.out.println(i);
                found = true;
            }
        }

        if (!found) {
            System.out.println("Item not found.");
        }
    }

    static void sellItem() {
        System.out.print("Enter item ID: ");
        String id = sc.nextLine();

        Item selected = null;

        for (Item i : items) {
            if (i.id.equalsIgnoreCase(id)) {
                selected = i;
                break;
            }
        }

        if (selected == null) {
            System.out.println("Item not found.");
            return;
        }

        System.out.print("Enter quantity to sell: ");
        int sell = Integer.parseInt(sc.nextLine());

        if (sell <= 0) {
            System.out.println("Invalid quantity!");
        }
        else if (sell > selected.qty) {
            System.out.println("Insufficient stock. Available: "
                    + selected.qty);
        }
        else {
            selected.qty = selected.qty - sell;
            saveItems();

            System.out.println("Stock updated. "
                    + selected.id + " | " + selected.name
                    + " | Qty: " + selected.qty);

            if (selected.qty == 0) {
                System.out.println("Item is now out of stock.");
            }
        }
    }

    static void lowStock() {
        boolean found = false;

        for (Item i : items) {
            if (i.qty < 5) {
                System.out.println(i);
                found = true;
            }
        }

        if (!found) {
            System.out.println("No low stock items.");
        }
    }

    static void sortItems() {
        Collections.sort(items,
            Comparator.comparingInt(i -> i.qty));

        System.out.println("Sorted by quantity:");
        displayItems();
    }

    static void saveItems() {
        try {
            BufferedWriter bw = new BufferedWriter(
                    new FileWriter("inventory.txt"));

            for (Item i : items) {
                bw.write(i.id + "|" + i.name + "|"
                        + i.qty + "|" + i.price);
                bw.newLine();
            }

            bw.close();

        } catch (IOException e) {
            System.out.println("File error!");
        }
    }

    static void loadItems() {
        try {
            BufferedReader br = new BufferedReader(
                    new FileReader("inventory.txt"));

            String line;

            while ((line = br.readLine()) != null) {
                String[] d = line.split("\\|");

                if (d.length == 4) {
                    items.add(new Item(
                        d[0], d[1],
                        Integer.parseInt(d[2]),
                        Double.parseDouble(d[3])
                    ));

                    int num = Integer.parseInt(d[0].substring(1));
                    if (num >= nextId) {
                        nextId = num + 1;
                    }
                }
            }

            br.close();

        } catch (FileNotFoundException e) {
            // File will be created when saving items.
        } catch (Exception e) {
            System.out.println("Error loading data.");
        }
    }
}
