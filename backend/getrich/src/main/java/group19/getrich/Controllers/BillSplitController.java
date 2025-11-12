package group19.getrich.Controllers;

import java.util.Arrays;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import group19.getrich.Services.BillSplitService;
import group19.getrich.Models.*;

@RestController
@RequestMapping("/api/bill-split")
public class BillSplitController {

    private final BillSplitService billSplitService;

    public BillSplitController(BillSplitService billSplitService) {
        this.billSplitService = billSplitService;
    }

    @GetMapping("/minimum")
    public ResponseEntity<List<Transaction>> splitBillMinimum() {   //add parameter later!
        
        List<Expense> expenses = Arrays.asList(     //mock data
                new Expense("Alice", Arrays.asList("Alice", "Bob", "Charlie"),120),
                new Expense("Bob", Arrays.asList("Bob", "Charlie"),60)
        );

        List<Transaction> transactions = billSplitService.splitBillMinimum(expenses);
        return ResponseEntity.ok(transactions);
    }
    
}
