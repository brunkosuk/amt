import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

// ==========================================
// 1. 商品 (Item) クラス
// ==========================================
class Item {
    private String name;
    private int price;
    private int stock;

    public Item(String name, int price, int stock) {
        this.name = name;
        this.price = price;
        this.stock = stock;
    }

    public String getName() { return name; }
    public int getPrice() { return price; }
    public int getStock() { return stock; }
    public boolean isSoldOut() { return stock <= 0; }

    public void reduceStock() { if (stock > 0) stock--; }
    
    // Admin ko lagi naya methods
    public void setStock(int newStock) { this.stock = newStock; }
    public void setPrice(int newPrice) { this.price = newPrice; }
}

// ==========================================
// 2. お金管理 (MoneyManager) クラス
// ==========================================
class MoneyManager {
    private int currentInserted = 0;
    private int totalSales = 0;
    private final int MAX_LIMIT = 1990;

    private int count10 = 0, count50 = 0, count100 = 0, count500 = 0, count1000 = 0;
    private final String MONEY_FILE = "money.csv";

    public MoneyManager() { loadMoneyFromCSV(); }

    private void loadMoneyFromCSV() {
        File file = new File(MONEY_FILE);
        if (!file.exists()) {
            count10 = 10; count50 = 10; count100 = 10; count500 = 10; count1000 = 5; totalSales = 0;
            saveMoneyToCSV();
            return;
        }
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line = br.readLine(); 
            if (line != null) totalSales = Integer.parseInt(line.split(",")[1]);
            
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",");
                int denomination = Integer.parseInt(parts[0]);
                int count = Integer.parseInt(parts[1]);
                switch (denomination) {
                    case 10 -> count10 = count;
                    case 50 -> count50 = count;
                    case 100 -> count100 = count;
                    case 500 -> count500 = count;
                    case 1000 -> count1000 = count;
                }
            }
        } catch (Exception e) { System.out.println("⚠️ CSV bata paisa load garna samasya vayo."); }
    }

    public void saveMoneyToCSV() {
        try (PrintWriter pw = new PrintWriter(new FileWriter(MONEY_FILE))) {
            pw.println("TotalSales," + totalSales);
            pw.println("10," + count10);
            pw.println("50," + count50);
            pw.println("100," + count100);
            pw.println("500," + count500);
            pw.println("1000," + count1000);
        } catch (IOException e) { System.out.println("⚠️ CSV ma paisa save garna samasya vayo."); }
    }

    public boolean insertMoney(int amount) {
        if (currentInserted + amount > MAX_LIMIT) {
            System.out.println("⚠️ 投入金額の上限（" + MAX_LIMIT + "円）を超えます。");
            return false;
        }
        switch (amount) {
            case 10 -> count10++; case 50 -> count50++;
            case 100 -> count100++; case 500 -> count500++; case 1000 -> count1000++;
        }
        currentInserted += amount;
        saveMoneyToCSV();
        return true;
    }

    public int getCurrentInserted() { return currentInserted; }
    public int getTotalSales() { return totalSales; }

    public void processPayment(int price) {
        currentInserted -= price;
        totalSales += price;
        saveMoneyToCSV();
    }

    public void refund() {
        if (currentInserted == 0) {
            System.out.println("⚠️ 返却するお金がありません。");
            return;
        }
        int change = currentInserted;
        int r1000 = Math.min(change / 1000, count1000); change -= r1000 * 1000; count1000 -= r1000;
        int r500 = Math.min(change / 500, count500); change -= r500 * 500; count500 -= r500;
        int r100 = Math.min(change / 100, count100); change -= r100 * 100; count100 -= r100;
        int r50 = Math.min(change / 50, count50); change -= r50 * 50; count50 -= r50;
        int r10 = Math.min(change / 10, count10); change -= r10 * 10; count10 -= r10;

        System.out.print("\nジャラジャラ… [お釣り " + currentInserted + "円 返却] ( ");
        if(r1000>0) System.out.print("1000円:" + r1000 + " ");
        if(r500>0) System.out.print("500円:" + r500 + " ");
        if(r100>0) System.out.print("100円:" + r100 + " ");
        if(r50>0) System.out.print("50円:" + r50 + " ");
        if(r10>0) System.out.print("10円:" + r10 + " ");
        System.out.println(")\n");

        currentInserted = 0;
        saveMoneyToCSV();
    }

    // ==========================================
    // Owner le matra use garna milne methods
    // ==========================================
    public void collectSales() {
        System.out.println("💰 売上金 " + totalSales + "円 を回収しました！ (Sales Collected)");
        totalSales = 0;
        saveMoneyToCSV();
    }

    public void displayVault() {
        System.out.println("[金庫] 1000円:"+count1000+"枚, 500円:"+count500+"枚, 100円:"+count100+"枚, 50円:"+count50+"枚, 10円:"+count10+"枚");
    }

    public void addChangeCoins(int denom, int amount) {
        switch (denom) {
            case 10 -> count10 += amount; case 50 -> count50 += amount;
            case 100 -> count100 += amount; case 500 -> count500 += amount;
            case 1000 -> count1000 += amount;
            default -> System.out.println("⚠️ 無効な金種です。");
        }
        saveMoneyToCSV();
        System.out.println(denom + "円を " + amount + "枚 補充しました！");
    }
}

// ==========================================
// 3. 自動販売機本体 (VendingMachine) クラス
// ==========================================
class VendingMachine {
    private List<Item> items = new ArrayList<>();
    private MoneyManager moneyManager = new MoneyManager();
    private final String ITEM_FILE = "items.csv";

    public VendingMachine() { loadItemsFromCSV(); }

    private void loadItemsFromCSV() {
        File file = new File(ITEM_FILE);
        if (!file.exists()) {
            items.add(new Item("お茶", 110, 5)); items.add(new Item("水", 120, 3));
            items.add(new Item("缶コーヒー", 130, 2)); items.add(new Item("コーラ", 150, 4));
            items.add(new Item("リンゴジュース", 160, 0));
            saveItemsToCSV();
            return;
        }
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",");
                items.add(new Item(parts[0], Integer.parseInt(parts[1]), Integer.parseInt(parts[2])));
            }
        } catch (Exception e) { System.out.println("⚠️ CSV load error."); }
    }

    public void saveItemsToCSV() {
        try (PrintWriter pw = new PrintWriter(new FileWriter(ITEM_FILE))) {
            for (Item item : items) {
                pw.println(item.getName() + "," + item.getPrice() + "," + item.getStock());
            }
        } catch (IOException e) { System.out.println("⚠️ CSV save error."); }
    }

    public void showMoneyInsertionMenu(Scanner scanner) {
        System.out.println("\n【お金を入れる】 1:10円, 2:50円, 3:100円, 4:500円, 5:1000円, 0:戻る");
        System.out.print("選択: ");
        int choice = scanner.nextInt();
        int amountToInsert = switch(choice) {
            case 1 -> 10; case 2 -> 50; case 3 -> 100;
            case 4 -> 500; case 5 -> 1000; default -> 0;
        };
        if (amountToInsert > 0 && moneyManager.insertMoney(amountToInsert)) {
            System.out.println(amountToInsert + "円投入 (現在: " + moneyManager.getCurrentInserted() + "円)");
        }
    }

    public void buyItem(int itemNumber) {
        int index = itemNumber - 1;
        if (index < 0 || index >= items.size()) { System.out.println("⚠️ 無効な番号"); return; }
        Item item = items.get(index);
        
        if (item.isSoldOut()) { System.out.println("❌ 売り切れです。"); return; }
        if (moneyManager.getCurrentInserted() < item.getPrice()) { System.out.println("⚠️ お金が足りません。"); return; }

        item.reduceStock();
        moneyManager.processPayment(item.getPrice());
        saveItemsToCSV();
        System.out.println("ガタンッ！ ✨ 「" + item.getName() + "」が出てきました！");
    }

    public void pressRefundButton() { moneyManager.refund(); }

    public void displayStatus() {
        System.out.println("\n--- 商品リスト ---");
        for (int i = 0; i < items.size(); i++) {
            Item item = items.get(i);
            System.out.println((i + 1) + ". " + item.getName() + " - " + item.getPrice() + "円 [残:" + item.getStock() + "]");
        }
        System.out.println("-------------------");
    }

    // ==========================================
    // 👑 俺モード (Owner/Admin Mode)
    // ==========================================
    public void ownerMenu(Scanner scanner) {
        System.out.print("パスワードを入力 (Password=ore): ");
        String pass = scanner.next();
        if (!pass.equals("ore")) {
            System.out.println("❌ パスワードが違います！ (Wrong Password)");
            return;
        }

        while (true) {
            System.out.println("\n👑 === 俺の自販機管理システム (Owner Menu) ===");
            System.out.println("1. 商品の補充 (Restock Items)");
            System.out.println("2. 価格の変更 (Change Price)");
            System.out.println("3. 売上の回収 (Collect Total Sales)");
            System.out.println("4. 釣銭の補充 (Refill Change/Coins)");
            System.out.println("5. 金庫の確認 (Check Vault)");
            System.out.println("0. 戻る (Exit Owner Mode)");
            System.out.print("選択してください: ");
            int choice = scanner.nextInt();

            if (choice == 0) break;

            switch (choice) {
                case 1 -> { // 1. Restock
                    displayStatus();
                    System.out.print("補充する商品の番号: ");
                    int id = scanner.nextInt() - 1;
                    if (id >= 0 && id < items.size()) {
                        System.out.print("いくつ追加しますか？: ");
                        int add = scanner.nextInt();
                        items.get(id).setStock(items.get(id).getStock() + add);
                        saveItemsToCSV();
                        System.out.println("✅ 補充完了しました！");
                    }
                }
                case 2 -> { // 2. Change Price
                    displayStatus();
                    System.out.print("価格変更する商品の番号: ");
                    int id = scanner.nextInt() - 1;
                    if (id >= 0 && id < items.size()) {
                        System.out.print("新しい価格を入力: ");
                        int newPrice = scanner.nextInt();
                        items.get(id).setPrice(newPrice);
                        saveItemsToCSV();
                        System.out.println("✅ 価格を変更しました！");
                    }
                }
                case 3 -> { // 3. Collect Money
                    System.out.println("現在の売上: " + moneyManager.getTotalSales() + "円");
                    moneyManager.collectSales();
                }
                case 4 -> { // 4. Add Coins
                    System.out.print("補充する金種 (10, 50, 100, 500, 1000): ");
                    int denom = scanner.nextInt();
                    System.out.print("何枚入れますか？: ");
                    int amount = scanner.nextInt();
                    moneyManager.addChangeCoins(denom, amount);
                }
                case 5 -> moneyManager.displayVault(); // Check Vault
                default -> System.out.println("⚠️ 無効な番号");
            }
        }
    }
}

// ==========================================
// 実行用メインクラス
// ==========================================
public class Vmachine {
    public static void main(String[] args) {
        VendingMachine vm = new VendingMachine();
        Scanner scanner = new Scanner(System.in);

        while (true) {
            System.out.println("\n=========================================");
            System.out.println("  自動販売機 (Vending Machine)");
            System.out.println("=========================================");
            vm.displayStatus();
            System.out.println(" 1. お金を入れる (Insert Money)");
            System.out.println(" 2. 商品を買う (Buy Item)");
            System.out.println(" 3. お釣りを返却する (Refund)");
            System.out.println(" 99. 管理者モード (Owner Mode - 俺専用)");
            System.out.println(" 0. 終了する (Exit)");
            System.out.println("=========================================");
            System.out.print("選択: ");
            
            int choice = scanner.nextInt();
            
            if (choice == 0) { System.out.println("終了します。"); break; }
            
            switch (choice) {
                case 1 -> vm.showMoneyInsertionMenu(scanner);
                case 2 -> {
                    System.out.print("欲しい商品の番号を入力: ");
                    int itemNumber = scanner.nextInt();
                    vm.buyItem(itemNumber);
                }
                case 3 -> vm.pressRefundButton();
                case 99 -> vm.ownerMenu(scanner); // Naya Owner mode call gareko
                default -> System.out.println("⚠️ 無効な番号");
            }
        }
        scanner.close();
    }
}