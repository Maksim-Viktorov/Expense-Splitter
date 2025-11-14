package group19.getrich.Models;

public class Transaction {  //mock class for transaction. will need to match with database
    String fromAccount;
    String toAccount;
    double amount;

    public Transaction(String fromAccount, String toAccount, double amount) {
        this.fromAccount = fromAccount;
        this.toAccount = toAccount;
        this.amount = amount;
    }
    public String getFromAccount() {
        return fromAccount;
    }
    public String getToAccount() {
        return toAccount;
    }
    public double getAmount() {
        return amount;
    }

}
