package group19.getrich.Services;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

import group19.getrich.Models.*;

@Service
public class BillSplitService {

    public Map<String,Double> getNetBalance(List<Expense> expenses){
        Map<String, Double> netBalance = new HashMap<>();   //store net balance of each participant

        for(Expense expense : expenses){
            String payer = expense.getPayer();
            List<String> participants = expense.getParticipants();
            double total = expense.getAmount();
            double share = total / participants.size(); //calculate share
            netBalance.put(payer, netBalance.getOrDefault(payer,0.0)+total); //payer gets total amount first
            for(String participant : participants){
                netBalance.put(participant, netBalance.getOrDefault(participant,0.0)-share); //each participant pays their share (can include or not include payer)
            }
        }
        return netBalance;  //return map of net balances
    }

    public List<Transaction> splitBillMinimum(List<Expense> expenses){  //using getMinCash algorithm, miminze number of transactions
        
        Map<String, Double> netBalance = new HashMap<>();   //store net balance of each participant

        for(Expense expense : expenses){
            String payer = expense.getPayer();
            List<String> participants = expense.getParticipants();
            double total = expense.getAmount();
            double share = total / participants.size(); //calculate share
            netBalance.put(payer, netBalance.getOrDefault(payer,0.0)+total); //payer gets total amount first
            for(String participant : participants){
                netBalance.put(participant, netBalance.getOrDefault(participant,0.0)-share); //each participant pays their share (can include or not include payer)
            }
        }

        List<Transaction> result = new ArrayList<>();

        while(true){
            String maxCreditor = null;
            String maxDebtor = null;
            double maxCredit = 0.0;
            double maxDebt = 0.0;

            for(Map.Entry<String, Double> entry : netBalance.entrySet()){   //locate max creditor and max debtor
                String person = entry.getKey();
                double balance = entry.getValue();

                if(balance > maxCredit){    
                    maxCredit = balance;
                    maxCreditor = person;
                }
                if(balance < maxDebt){
                    maxDebt = balance;
                    maxDebtor = person;
                }
            }

            if(Math.abs(maxCredit) < 1e-6 && Math.abs(maxDebt) < 1e-6){ //no more debts, end condition
                break; //all settled
            }

            double settleAmount = Math.min(maxCredit, -maxDebt);    //determine settlement amount

            result.add(new Transaction(maxDebtor, maxCreditor, settleAmount)); //record transaction, add to result list

            netBalance.put(maxCreditor, netBalance.get(maxCreditor) - settleAmount);    //update net balances
            netBalance.put(maxDebtor, netBalance.get(maxDebtor) + settleAmount);
        }

        return result;  //return list of transactions
    }

    public List<Transaction> splitBillOneToOne(List<Expense> expenses){ //one to one settlement, ideally this should also return the history of transactions, maybe in the future, so that users can see what and whom they payed
        Map<String, Map<String, Double>> oneToOneBalance = new HashMap<>(); //map to track one-to-one balances
        for(Expense expense : expenses){
            String payer = expense.getPayer();
            List<String> participants = expense.getParticipants();
            double total = expense.getAmount();
            double share = total / participants.size();

            for(String participant : participants){
                if(participant.equals(payer)) continue; //skip payer paying themselves
                oneToOneBalance.putIfAbsent(participant, new HashMap<>());
                Map<String, Double> debtMap = oneToOneBalance.get(participant); //get or create debt map for participant
                debtMap.put(payer, debtMap.getOrDefault(payer, 0.0) + share); //participant owes payer their share
            }
        }
        
        List<Transaction> result = new ArrayList<>();
        for(Map.Entry<String, Map<String, Double>> entry : oneToOneBalance.entrySet()){
            String debtor = entry.getKey();
            Map<String, Double> debtMap = entry.getValue();
            for(Map.Entry<String, Double> debtEntry : debtMap.entrySet()){
                String creditor = debtEntry.getKey();
                double amount = debtEntry.getValue();
                result.add(new Transaction(debtor, creditor, amount)); //record transaction
            }
        }
        return result;  //return list of transactions
    }

}
