package group19.getrich.Services;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

import group19.getrich.Models.*;

@Service
public class BillSplitService {

    public List<Transaction> splitBillMinimum(List<Expense> expenses){  //using getMinCash algorithm
        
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
}
