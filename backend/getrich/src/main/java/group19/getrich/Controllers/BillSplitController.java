package group19.getrich.Controllers;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import group19.getrich.Services.BillSplitService;
import group19.getrich.Services.TempExpenseService;
import group19.getrich.Models.*;

@RestController
@RequestMapping("/api/bill-split")
public class BillSplitController {

    private final BillSplitService billSplitService;
    private final TempExpenseService tempExpenseService;

    public BillSplitController(BillSplitService billSplitService, TempExpenseService tempExpenseService) {
        this.billSplitService = billSplitService;
        this.tempExpenseService = tempExpenseService;
    }

    @PostMapping("/createSession")      //create new session for temporary storage
    public ResponseEntity<Long> createSession() {
        Long sessionId = tempExpenseService.createSession();
        return ResponseEntity.ok(sessionId);
    }

    @PostMapping("/createSession/{customId}")      //create new session with custom id for temporary storage
    public ResponseEntity<Long> createSession(@PathVariable Long customId) {
        Long sessionId = tempExpenseService.createSession(customId);
        return ResponseEntity.ok(sessionId);
    }

    //to do : add delete session after database

    @PostMapping("/{sessionId}/addExpenses")       //add expense to temporary storage
    public ResponseEntity<?> addExpense(
            @PathVariable Long sessionId,
            @RequestBody Expense expense) {
                if (!tempExpenseService.sessionExists(sessionId)) {
            return ResponseEntity.badRequest()
                    .body("Session not found. Please create a session first.");
        }
        tempExpenseService.addExpense(sessionId, expense);
        return ResponseEntity.ok().build();
    }

    //to do: add delete expense after database

    @GetMapping("/{sessionId}/getExpenses")        //get all expenses from temporary storage
    public ResponseEntity<?> getExpenses(@PathVariable Long sessionId) {
        if (!tempExpenseService.sessionExists(sessionId)) {
            return ResponseEntity.badRequest()
                    .body("Session not found. Please create a session first.");
        }
        List<Expense> expenses = tempExpenseService.getExpenses(sessionId);
        return ResponseEntity.ok(expenses);
    }

    @GetMapping("/{sessionId}/minimum")
    public ResponseEntity<?> splitBillMinimum(@PathVariable Long sessionId) {   //add parameter later!
        if (!tempExpenseService.sessionExists(sessionId)) {
            return ResponseEntity.badRequest()
                    .body("Session not found. Please create a session first.");
        }
        List<Expense> expenses = tempExpenseService.getExpenses(sessionId);
        List<Transaction> transactions = billSplitService.splitBillMinimum(expenses);
        return ResponseEntity.ok(transactions);
    }

    @GetMapping("/{sessionId}/getNet")
    public ResponseEntity<?> getNetBalances(@PathVariable Long sessionId) {   //add parameter later!
        if (!tempExpenseService.sessionExists(sessionId)) {
            return ResponseEntity.badRequest()
                    .body("Session not found. Please create a session first.");
        }
        List<Expense> expenses = tempExpenseService.getExpenses(sessionId);
        Map<String,Double> netBalances = billSplitService.getNetBalance(expenses);
        return ResponseEntity.ok(netBalances);
    }
    
}
