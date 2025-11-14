package group19.getrich;
import java.util.Arrays;

import java.util.ArrayList;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import group19.getrich.Models.Expense;
import group19.getrich.Models.Transaction;
import group19.getrich.Services.BillSplitService;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.List;

@ExtendWith(MockitoExtension.class)
public class BillSplitServiceTest {
    @Mock
    Transaction transaction;

    @Mock
    Expense expense;

    

    @InjectMocks
    BillSplitService service;


    @Test
    @DisplayName("Should correctly split bill with minimum number of transactions")
    void testSplitBillMinimum() {
        /*
            Alice pays $60 for Alice, Bob, Charlie
            Bob pays $30 for Bob, Charlie
         */

        Expense e1 = new Expense("Alice", Arrays.asList("Alice", "Bob", "Charlie"), 60.0);
        Expense e2 = new Expense("Bob", Arrays.asList("Bob", "Charlie"), 30.0);

        List<Transaction> result =
                service.splitBillMinimum(Arrays.asList(e1, e2));

        // For minimum-settlement
        // the expected final optimized result:
        // Charlie → Alice: 35
        // Bob → Alice: 5
        Transaction t1 = result.get(0);
        Transaction t2 = result.get(1);

        assertEquals(2, result.size());

        

        assertEquals(t1.getFromAccount(), "Charlie");
        assertEquals(t1.getToAccount(), "Alice");
        assertEquals(t1.getAmount(), 35);

        assertEquals(t2.getFromAccount(), "Bob");
        assertEquals(t2.getToAccount(), "Alice");
        assertEquals(t2.getAmount(), 5);
    }


    @Test
    void testSplitBillOneToOne() {
        
        List<Expense> expenses = new ArrayList<>();
        expenses.add(new Expense("Alice", Arrays.asList("Alice", "Bob", "Charlie"), 60.0));

        
        List<Transaction> transactions = service.splitBillOneToOne(expenses);
        Transaction t1 = transactions.get(0);
        Transaction t2 = transactions.get(1);
        
        List<Transaction> expected = Arrays.asList(
                new Transaction("Bob", "Alice", 20.0),
                new Transaction("Charlie", "Alice", 20.0)
        );

        Transaction e1 = expected.get(0);
        Transaction e2 = expected.get(1);

        assertEquals(expected.size(), transactions.size());
        assertEquals(e1.getFromAccount(), t1.getFromAccount());
        assertEquals(e1.getToAccount(), t1.getToAccount());
        assertEquals(e1.getAmount(), t1.getAmount());

        assertEquals(e2.getFromAccount(), t2.getFromAccount());
        assertEquals(e2.getToAccount(), t2.getToAccount());
        assertEquals(e2.getAmount(), t2.getAmount());
    }


}
