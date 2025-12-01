package group19.getrich.services;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

import group19.getrich.models.*;

@Service
public class BillSplitService {

    public Map<Member,BigDecimal> getNetBalance(Trip trip){
        Map<Member, BigDecimal> netBalance = new HashMap<>();   //store net balance of each participant
        
        // initialize participants
        for(Member member : trip.getMembers()){
            netBalance.put(member, BigDecimal.ZERO);    //initialize net balance
        }

        for(Expense expense : trip.getExpenses()){
            Member payer = expense.getPayer();
            if (payer != null) {
                netBalance.putIfAbsent(payer, BigDecimal.ZERO);
                netBalance.put(payer, netBalance.get(payer).add(expense.getTotalAmount())); //payer receives the paid amount
            }

            List<Item> items = expense.getItems();  //items for this expense
            for(Item item : items){
                BigDecimal itemTotal = item.getPrice().multiply(BigDecimal.valueOf(item.getQuantity()));
                int shareCount = Math.max(1, item.getAssignations().size());
                BigDecimal share = itemTotal.divide(BigDecimal.valueOf(shareCount), BigDecimal.ROUND_HALF_EVEN);

                for(Assignation assignation : item.getAssignations()){
                    Member participant = assignation.getMember();
                    if (participant == null) continue;
                    netBalance.putIfAbsent(participant, BigDecimal.ZERO);
                    netBalance.put(participant, netBalance.get(participant).subtract(share)); //each participant pays their share
                }
            }
        }
        return netBalance;  //return map of net balances
    }

    public List<Transaction> splitBillMinimum(Trip trip){  //using getMinCash algorithm from painful leetcode, miminze number of transactions
        
        Map<Member, BigDecimal> netBalance = getNetBalance(trip);   //store net balance of each participant

        List<Transaction> result = new ArrayList<>();

        while(true){
            Member maxCreditor = null;
            Member maxDebtor = null;
            BigDecimal maxCredit = BigDecimal.ZERO;
            BigDecimal maxDebt = BigDecimal.ZERO;

            for(Map.Entry<Member, BigDecimal> entry : netBalance.entrySet()){   //locate max creditor and max debtor
                Member person = entry.getKey();
                BigDecimal balance = entry.getValue();

                if(balance.compareTo(maxCredit) > 0){    
                    maxCredit = balance;
                    maxCreditor = person;
                }
                if(balance.compareTo(maxDebt) < 0){
                    maxDebt = balance;
                    maxDebtor = person;
                }
            }

            // if no meaningful creditor or debtor, stop
            boolean nearZeroCredit = (maxCredit == null) || (Math.abs(maxCredit.doubleValue()) < 1e-6);
            boolean nearZeroDebt = (maxDebt == null) || (Math.abs(maxDebt.doubleValue()) < 1e-6);
            if (nearZeroCredit && nearZeroDebt) {
                break;
            }

            if (maxCreditor == null || maxDebtor == null) {
                break; // nothing to settle
            }

            double settleAmount = Math.min(maxCredit.doubleValue(), maxDebt.negate().doubleValue());    //determine settlement amount
            if (Math.abs(settleAmount) < 1e-6) {
                break;
            }

            result.add(new Transaction(maxDebtor.getNickname(), maxCreditor.getNickname(), settleAmount)); //record transaction, add to result list

            netBalance.put(maxCreditor, netBalance.get(maxCreditor).subtract(BigDecimal.valueOf(settleAmount)));    //update net balances
            netBalance.put(maxDebtor, netBalance.get(maxDebtor).add(BigDecimal.valueOf(settleAmount)));
        }
        return result;  //return list of transactions
    }

    public List<Transaction> splitBillOneToOne(Trip trip){ //one to one settlement, ideally this should also return the history of transactions, maybe in the future, so that users can see what and whom they payed
        Map<Member, Map<Member, BigDecimal>> oneToOneBalance = new HashMap<>(); //map to track one-to-one balances
        for(Expense expense : trip.getExpenses()){
            Member payer = expense.getPayer();
            List<Item> items = expense.getItems();
            for(Item item : items){
                for(Assignation assignation : item.getAssignations()){
                    Member participant = assignation.getMember();
                    BigDecimal share = item.getPrice()
                        .multiply(BigDecimal.valueOf(item.getQuantity()))
                        .divide(BigDecimal.valueOf(item.getAssignations().size())); //calculate share
                    oneToOneBalance.putIfAbsent(participant, new HashMap<>());
                    Map<Member, BigDecimal> debtMap = oneToOneBalance.get(participant); //get or create debt map for participant
                    debtMap.put(payer, debtMap.getOrDefault(payer, BigDecimal.ZERO).add(share)); //participant owes payer their share
                }
            }
        }

        List<Transaction> result = new ArrayList<>();
        for(Map.Entry<Member, Map<Member, BigDecimal>> entry : oneToOneBalance.entrySet()){
            Member debtor = entry.getKey();
            Map<Member, BigDecimal> debtMap = entry.getValue();
            for(Map.Entry<Member, BigDecimal> debtEntry : debtMap.entrySet()){
                Member creditor = debtEntry.getKey();
                if(debtor.equals(creditor)) continue; //skip self-transactions
                BigDecimal amount = debtEntry.getValue();
                result.add(new Transaction(debtor.getNickname(), creditor.getNickname(), amount.doubleValue())); //record transaction
            }
        }
        return result;  //return list of transactions
    }

}
