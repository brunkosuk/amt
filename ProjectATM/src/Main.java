class Account {
    private String accountNumber; // 口座番号
    private String pin;           // 暗証番号
    private int balance;          // 残高

    public Account(String accountNumber, String pin, int initialBalance) {
        this.accountNumber = accountNumber;
        this.pin = pin;
        this.balance = initialBalance;
    }

    public boolean verifyPin(String inputPin) {
        return this.pin.equals(inputPin);
    }

    public int getBalance() {
        return balance;
    }

    // タイポを deposit に修正
    public void deposit(int amount) {
        if (amount > 0) {
            this.balance = balance + amount;
            System.out.println(amount + "円を預け入れました。");
        }
    }

    public boolean withdraw(int amount) {
        if (amount > 0 && this.balance >= amount) {
            this.balance = balance - amount;
            System.out.println(amount + "円を引き出しました。");
            return true;
        }
        System.out.println("金額が不足しているか、金額不正です。");
        return false;
    }
}

class ATM {
    private Account currentAccount;
    // 認証が成功したかどうかを管理するフラグ（追加するとより安全になります）
    private boolean isAuthenticated = false; 

    public void insertCard(Account account) {
        this.currentAccount = account;
        this.isAuthenticated = false; // カード挿入時は未認証
        System.out.println("カードが挿入されました。");
    }

    public void authenticate(String pin) {
        if (currentAccount != null && currentAccount.verifyPin(pin)) {
            System.out.println("認証に成功しました。");
            this.isAuthenticated = true;
        } else {
            System.out.println("暗証番号が間違っています。カードをお受け取りください。");
            ejectCard(); // 安全のためカードを自動で返却
        }
    }

    public void checkBalance() {
        if (currentAccount != null && isAuthenticated) {
            System.out.println("現在の残高は " + currentAccount.getBalance() + " 円です。");
        } else {
            System.out.println("エラー: 認証されていません。");
        }
    }

    public void deposit(int amount) {
        if (currentAccount != null && isAuthenticated) {
            currentAccount.deposit(amount);
        } else {
            System.out.println("エラー: 認証されていません。");
        }
    }

    public void withdraw(int amount) {
        if (currentAccount != null && isAuthenticated) {
            currentAccount.withdraw(amount);
        } else {
            System.out.println("エラー: 認証されていません。");
        }
    }

    public void ejectCard() {
        this.currentAccount = null;
        this.isAuthenticated = false;
        System.out.println("カードを取り出しました。");
    }
}

public class Main {
    public static void main(String[] args) {
        Account myAccount = new Account("123456789", "1234", 999999);
        ATM atm = new ATM();
        
        // シナリオの実行
        atm.insertCard(myAccount);
        atm.authenticate("1234");
        atm.checkBalance();
        atm.deposit(999999);
        atm.withdraw(129831);
        atm.checkBalance();
        atm.ejectCard();
    }
}
