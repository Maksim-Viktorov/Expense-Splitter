package group19.getrich.Models;

import java.util.List;

public class Expense {      //mock class for expense.  will need to match with database
    private String payer;
    private List<String> participants;
    private double amount;

    public Expense(String payer, List<String> participants, double amount) {
        this.payer = payer;
        this.participants = participants;
        this.amount = amount;
    }
    
    //basic encapsulations
    public String getPayer() {
        return payer;
    }
    public List<String> getParticipants() {
        return participants;
    }
    public double getAmount() {
        return amount;
    }
}
