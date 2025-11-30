package group19.getrich;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import group19.getrich.models.*;
import group19.getrich.services.BillSplitService;

import static org.junit.jupiter.api.Assertions.*;

public class BillSplitServiceTest {

    BillSplitService service = new BillSplitService();

    private Transaction findTransaction(List<Transaction> list, String from, String to) {
        for (Transaction t : list) {
            if (t.getFromAccount().equals(from) && t.getToAccount().equals(to)) return t;
        }
        return null;
    }

    @Test
    @DisplayName("Should correctly split bill with minimum number of transactions")
    void testSplitBillMinimum() {
        /*
            Alice pays $60 for Alice, Bob, Charlie
            Bob pays $30 for Bob, Charlie
         */

        Trip trip = new Trip();

        Member alice = new Member(); alice.setNickname("Alice"); alice.setTrip(trip); trip.getMembers().add(alice);
        Member bob = new Member(); bob.setNickname("Bob"); bob.setTrip(trip); trip.getMembers().add(bob);
        Member charlie = new Member(); charlie.setNickname("Charlie"); charlie.setTrip(trip); trip.getMembers().add(charlie);

        // Expense 1: Alice pays 60 for Alice,Bob,Charlie
        Expense e1 = new Expense(); e1.setPayer(alice); e1.setTotalAmount(BigDecimal.valueOf(60)); e1.setTrip(trip); trip.getExpenses().add(e1);
        Item i1 = new Item(); i1.setExpense(e1); i1.setPrice(BigDecimal.valueOf(60)); i1.setQuantity(1); e1.getItems().add(i1);
        // assignations: participants excluding payer (Bob, Charlie)
        Assignation a1 = new Assignation(); a1.setMember(bob); a1.setItem(i1); a1.setQuantity(1); i1.getAssignations().add(a1);
        Assignation a2 = new Assignation(); a2.setMember(charlie); a2.setItem(i1); a2.setQuantity(1); i1.getAssignations().add(a2);

        // Expense 2: Bob pays 30 for Bob,Charlie
        Expense e2 = new Expense(); e2.setPayer(bob); e2.setTotalAmount(BigDecimal.valueOf(30)); e2.setTrip(trip); trip.getExpenses().add(e2);
        Item i2 = new Item(); i2.setExpense(e2); i2.setPrice(BigDecimal.valueOf(30)); i2.setQuantity(1); e2.getItems().add(i2);
        // assignations: participants excluding payer (Charlie)
        Assignation a3 = new Assignation(); a3.setMember(charlie); a3.setItem(i2); a3.setQuantity(1); i2.getAssignations().add(a3);

        List<Transaction> result = service.splitBillMinimum(trip);

        assertEquals(2, result.size());

        Transaction tc = findTransaction(result, "Charlie", "Alice");
        Transaction tb = findTransaction(result, "Bob", "Alice");

        assertNotNull(tc, "Expected transaction Charlie -> Alice");
        assertNotNull(tb, "Expected transaction Bob -> Alice");

        assertEquals(35.0, tc.getAmount(), 1e-6);
        assertEquals(5.0, tb.getAmount(), 1e-6);
    }

    @Test
    void testSplitBillOneToOne() {
        Trip trip = new Trip();
        Member alice = new Member(); alice.setNickname("Alice"); alice.setTrip(trip); trip.getMembers().add(alice);
        Member bob = new Member(); bob.setNickname("Bob"); bob.setTrip(trip); trip.getMembers().add(bob);
        Member charlie = new Member(); charlie.setNickname("Charlie"); charlie.setTrip(trip); trip.getMembers().add(charlie);

        Expense e1 = new Expense(); e1.setPayer(alice); e1.setTotalAmount(BigDecimal.valueOf(60)); e1.setTrip(trip); trip.getExpenses().add(e1);
        Item i1 = new Item(); i1.setExpense(e1); i1.setPrice(BigDecimal.valueOf(60)); i1.setQuantity(1); e1.getItems().add(i1);
        Assignation a1 = new Assignation(); a1.setMember(bob); a1.setItem(i1); a1.setQuantity(1); i1.getAssignations().add(a1);
        Assignation a2 = new Assignation(); a2.setMember(charlie); a2.setItem(i1); a2.setQuantity(1); i1.getAssignations().add(a2);

        List<Transaction> transactions = service.splitBillOneToOne(trip);

        assertEquals(2, transactions.size());

        Transaction tb = findTransaction(transactions, "Bob", "Alice");
        Transaction tc = findTransaction(transactions, "Charlie", "Alice");

        assertNotNull(tb);
        assertNotNull(tc);

        assertEquals(20.0, tb.getAmount(), 1e-6);
        assertEquals(20.0, tc.getAmount(), 1e-6);
    }

}
