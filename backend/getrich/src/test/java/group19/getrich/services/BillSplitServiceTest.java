package group19.getrich.services;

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

        // Note: Don't set member.setTrip(trip) to avoid circular reference in hashCode()
        Member alice = new Member(); alice.setNickname("Alice"); trip.getMembers().add(alice);
        Member bob = new Member(); bob.setNickname("Bob"); trip.getMembers().add(bob);
        Member charlie = new Member(); charlie.setNickname("Charlie"); trip.getMembers().add(charlie);

        // Expense 1: Alice pays 60 for Alice,Bob,Charlie
        Expense e1 = new Expense(); e1.setPayer(alice); e1.setTotalAmount(BigDecimal.valueOf(60)); trip.getExpenses().add(e1);
        Item i1 = new Item(); i1.setPrice(BigDecimal.valueOf(60)); i1.setQuantity(1); e1.getItems().add(i1);
        // assignations: participants 
        Assignation a1 = new Assignation(); a1.setMember(bob); a1.setQuantity(1); i1.getAssignations().add(a1);
        Assignation a2 = new Assignation(); a2.setMember(charlie); a2.setQuantity(1); i1.getAssignations().add(a2);
        Assignation a3 = new Assignation(); a3.setMember(alice); a3.setQuantity(1); i1.getAssignations().add(a3);

        // Expense 2: Bob pays 30 for Bob,Charlie
        Expense e2 = new Expense(); e2.setPayer(bob); e2.setTotalAmount(BigDecimal.valueOf(30)); trip.getExpenses().add(e2);
        Item i2 = new Item(); i2.setPrice(BigDecimal.valueOf(30)); i2.setQuantity(1); e2.getItems().add(i2);
        // assignations: participants excluding payer (Charlie)
        Assignation a4 = new Assignation(); a4.setMember(charlie); a4.setQuantity(1); i2.getAssignations().add(a4);
        Assignation a5 = new Assignation(); a5.setMember(bob); a5.setQuantity(1); i2.getAssignations().add(a5);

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
    @DisplayName("Should correctly track one-to-one debts between members")
    void testSplitBillOneToOne() {
        /*
            Alice pays $60 for Alice, Bob, Charlie
            Bob pays $30 for Bob, Charlie
         */
        Trip trip = new Trip();

        // Note: Don't set member.setTrip(trip) to avoid circular reference in hashCode()
        Member alice = new Member(); alice.setNickname("Alice"); trip.getMembers().add(alice);
        Member bob = new Member(); bob.setNickname("Bob"); trip.getMembers().add(bob);
        Member charlie = new Member(); charlie.setNickname("Charlie"); trip.getMembers().add(charlie);

        // Expense 1: Alice pays 60 for Alice,Bob,Charlie
        Expense e1 = new Expense(); e1.setPayer(alice); e1.setTotalAmount(BigDecimal.valueOf(60)); trip.getExpenses().add(e1);
        Item i1 = new Item(); i1.setPrice(BigDecimal.valueOf(60)); i1.setQuantity(1); e1.getItems().add(i1);
        // assignations: participants 
        Assignation a1 = new Assignation(); a1.setMember(bob); a1.setQuantity(1); i1.getAssignations().add(a1);
        Assignation a2 = new Assignation(); a2.setMember(charlie); a2.setQuantity(1); i1.getAssignations().add(a2);
        Assignation a3 = new Assignation(); a3.setMember(alice); a3.setQuantity(1); i1.getAssignations().add(a3);

        // Expense 2: Bob pays 30 for Bob,Charlie
        Expense e2 = new Expense(); e2.setPayer(bob); e2.setTotalAmount(BigDecimal.valueOf(30)); trip.getExpenses().add(e2);
        Item i2 = new Item(); i2.setPrice(BigDecimal.valueOf(30)); i2.setQuantity(1); e2.getItems().add(i2);
        // assignations: participants excluding payer (Charlie)
        Assignation a4 = new Assignation(); a4.setMember(charlie); a4.setQuantity(1); i2.getAssignations().add(a4);
        Assignation a5 = new Assignation(); a5.setMember(bob); a5.setQuantity(1); i2.getAssignations().add(a5);

        List<Transaction> result = service.splitBillOneToOne(trip);

        assertEquals(3, result.size());

        Transaction a = findTransaction(result, "Charlie", "Alice");
        Transaction b = findTransaction(result, "Bob", "Alice");
        Transaction c = findTransaction(result, "Charlie", "Bob");

        assertNotNull(a, "Expected transaction Charlie -> Alice");
        assertNotNull(b, "Expected transaction Bob -> Alice");
        assertNotNull(c, "Expected transaction Charlie -> Bob");

        assertEquals(20, a.getAmount(), 1e-6);
        assertEquals(20, b.getAmount(), 1e-6);
        assertEquals(15, c.getAmount(), 1e-6);
    }

    // ==================== getNetBalance Tests ====================

    @Test
    @DisplayName("Should calculate correct net balance for each member")
    void testGetNetBalance() {
        /*
            Alice pays $60 for Alice, Bob, Charlie
            Bob pays $30 for Bob, Charlie
         */
        Trip trip = new Trip();

        // Note: Don't set member.setTrip(trip) to avoid circular reference in hashCode()
        Member alice = new Member(); alice.setNickname("Alice"); trip.getMembers().add(alice);
        Member bob = new Member(); bob.setNickname("Bob"); trip.getMembers().add(bob);
        Member charlie = new Member(); charlie.setNickname("Charlie"); trip.getMembers().add(charlie);

        // Expense 1: Alice pays 60 for Alice,Bob,Charlie
        Expense e1 = new Expense(); e1.setPayer(alice); e1.setTotalAmount(BigDecimal.valueOf(60)); trip.getExpenses().add(e1);
        Item i1 = new Item(); i1.setPrice(BigDecimal.valueOf(60)); i1.setQuantity(1); e1.getItems().add(i1);
        // assignations: participants 
        Assignation a1 = new Assignation(); a1.setMember(bob); a1.setQuantity(1); i1.getAssignations().add(a1);
        Assignation a2 = new Assignation(); a2.setMember(charlie); a2.setQuantity(1); i1.getAssignations().add(a2);
        Assignation a3 = new Assignation(); a3.setMember(alice); a3.setQuantity(1); i1.getAssignations().add(a3);

        // Expense 2: Bob pays 30 for Bob,Charlie
        Expense e2 = new Expense(); e2.setPayer(bob); e2.setTotalAmount(BigDecimal.valueOf(30)); trip.getExpenses().add(e2);
        Item i2 = new Item(); i2.setPrice(BigDecimal.valueOf(30)); i2.setQuantity(1); e2.getItems().add(i2);
        // assignations: participants excluding payer (Charlie)
        Assignation a4 = new Assignation(); a4.setMember(charlie); a4.setQuantity(1); i2.getAssignations().add(a4);
        Assignation a5 = new Assignation(); a5.setMember(bob); a5.setQuantity(1); i2.getAssignations().add(a5);

        java.util.Map<Member, BigDecimal> netBalance = service.getNetBalance(trip);
        assertEquals(40, netBalance.get(alice).doubleValue(), 1e-6, "Alice should have +40 balance");
        assertEquals(-5.0, netBalance.get(bob).doubleValue(), 1e-6, "Bob should have -5 balance");
        assertEquals(-35.0, netBalance.get(charlie).doubleValue(), 1e-6, "Charlie should have -35 balance");

    }

    // ==================== Edge Case Tests ====================

    @Test
    @DisplayName("Should handle trip with no expenses")
    void testNoExpenses() {
        Trip trip = new Trip();
        Member alice = new Member(); alice.setNickname("Alice"); trip.getMembers().add(alice);
        Member bob = new Member(); bob.setNickname("Bob"); trip.getMembers().add(bob);

        List<Transaction> result = service.splitBillMinimum(trip);
        assertTrue(result.isEmpty(), "No transactions should be generated for a trip with no expenses");

        List<Transaction> oneToOne = service.splitBillOneToOne(trip);
        assertTrue(oneToOne.isEmpty(), "No one-to-one transactions for a trip with no expenses");
    }

    @Test
    @DisplayName("Should handle single member trip")
    void testSingleMember() {
        Trip trip = new Trip();
        Member alice = new Member(); alice.setNickname("Alice"); trip.getMembers().add(alice);

        // Alice pays for herself
        Expense e1 = new Expense(); e1.setPayer(alice); e1.setTotalAmount(BigDecimal.valueOf(50)); trip.getExpenses().add(e1);
        Item i1 = new Item(); i1.setPrice(BigDecimal.valueOf(50)); i1.setQuantity(1); e1.getItems().add(i1);
        // No assignation to others since Alice pays for herself

        List<Transaction> result = service.splitBillMinimum(trip);
        assertTrue(result.isEmpty(), "No transactions needed when single member pays for themselves");
    }

    @Test
    @DisplayName("Should handle expense with zero amount")
    void testZeroAmountExpense() {
        Trip trip = new Trip();
        Member alice = new Member(); alice.setNickname("Alice"); trip.getMembers().add(alice);
        Member bob = new Member(); bob.setNickname("Bob"); trip.getMembers().add(bob);

        Expense e1 = new Expense(); e1.setPayer(alice); e1.setTotalAmount(BigDecimal.ZERO); trip.getExpenses().add(e1);
        Item i1 = new Item(); i1.setPrice(BigDecimal.ZERO); i1.setQuantity(1); e1.getItems().add(i1);
        Assignation a1 = new Assignation(); a1.setMember(bob); a1.setQuantity(1); i1.getAssignations().add(a1);

        List<Transaction> result = service.splitBillMinimum(trip);
        assertTrue(result.isEmpty(), "No transactions needed for zero amount expense");
    }

    // ==================== Complex Scenario Tests ====================

    @Test
    @DisplayName("Should handle multiple payers with balanced spending")
    void testBalancedSpending() {
        Trip trip = new Trip();
        Member alice = new Member(); alice.setNickname("Alice"); trip.getMembers().add(alice);
        Member bob = new Member(); bob.setNickname("Bob"); trip.getMembers().add(bob);

        // Alice pays $20 for Bob
        Expense e1 = new Expense(); e1.setPayer(alice); e1.setTotalAmount(BigDecimal.valueOf(20)); trip.getExpenses().add(e1);
        Item i1 = new Item(); i1.setPrice(BigDecimal.valueOf(20)); i1.setQuantity(1); e1.getItems().add(i1);
        Assignation a1 = new Assignation(); a1.setMember(bob); a1.setQuantity(1); i1.getAssignations().add(a1);

        // Bob pays $20 for Alice
        Expense e2 = new Expense(); e2.setPayer(bob); e2.setTotalAmount(BigDecimal.valueOf(20)); trip.getExpenses().add(e2);
        Item i2 = new Item(); i2.setPrice(BigDecimal.valueOf(20)); i2.setQuantity(1); e2.getItems().add(i2);
        Assignation a2 = new Assignation(); a2.setMember(alice); a2.setQuantity(1); i2.getAssignations().add(a2);

        // Net balance should be zero for both
        java.util.Map<Member, BigDecimal> balances = service.getNetBalance(trip);
        assertEquals(0.0, balances.get(alice).doubleValue(), 1e-6);
        assertEquals(0.0, balances.get(bob).doubleValue(), 1e-6);

        // No transactions needed
        List<Transaction> result = service.splitBillMinimum(trip);
        assertTrue(result.isEmpty(), "No transactions needed when spending is balanced");
    }

    @Test
    @DisplayName("Should handle multiple items in single expense")
    void testMultipleItemsInExpense() {
        Trip trip = new Trip();
        Member alice = new Member(); alice.setNickname("Alice"); trip.getMembers().add(alice);
        Member bob = new Member(); bob.setNickname("Bob"); trip.getMembers().add(bob);
        Member charlie = new Member(); charlie.setNickname("Charlie"); trip.getMembers().add(charlie);

        // Alice pays for a meal with multiple items
        Expense e1 = new Expense(); e1.setPayer(alice); e1.setTotalAmount(BigDecimal.valueOf(50)); trip.getExpenses().add(e1);
        
        // Item 1: $20 pizza for Bob
        Item i1 = new Item(); i1.setDescription("Pizza"); i1.setPrice(BigDecimal.valueOf(20)); i1.setQuantity(1); e1.getItems().add(i1);
        Assignation a1 = new Assignation(); a1.setMember(bob); a1.setQuantity(1); i1.getAssignations().add(a1);
        
        // Item 2: $30 steak for Charlie
        Item i2 = new Item(); i2.setDescription("Steak"); i2.setPrice(BigDecimal.valueOf(30)); i2.setQuantity(1); e1.getItems().add(i2);
        Assignation a2 = new Assignation(); a2.setMember(charlie); a2.setQuantity(1); i2.getAssignations().add(a2);

        List<Transaction> result = service.splitBillMinimum(trip);

        Transaction tb = findTransaction(result, "Bob", "Alice");
        Transaction tc = findTransaction(result, "Charlie", "Alice");

        assertNotNull(tb, "Bob should owe Alice for pizza");
        assertNotNull(tc, "Charlie should owe Alice for steak");

        assertEquals(20.0, tb.getAmount(), 1e-6);
        assertEquals(30.0, tc.getAmount(), 1e-6);
    }

    @Test
    @DisplayName("Should handle item shared by multiple members")
    void testSharedItem() {
        Trip trip = new Trip();
        Member alice = new Member(); alice.setNickname("Alice"); trip.getMembers().add(alice);
        Member bob = new Member(); bob.setNickname("Bob"); trip.getMembers().add(bob);
        Member charlie = new Member(); charlie.setNickname("Charlie"); trip.getMembers().add(charlie);

        // Alice pays $30 for a shared food 
        Expense e1 = new Expense(); e1.setPayer(alice); e1.setTotalAmount(BigDecimal.valueOf(30)); trip.getExpenses().add(e1);
        Item i1 = new Item(); i1.setDescription("Shared Food"); i1.setPrice(BigDecimal.valueOf(30)); i1.setQuantity(1); e1.getItems().add(i1);
        
        // Both Bob and Charlie share the item (each takes 1 quantity)
        Assignation a1 = new Assignation(); a1.setMember(bob); a1.setQuantity(1); i1.getAssignations().add(a1);
        Assignation a2 = new Assignation(); a2.setMember(charlie); a2.setQuantity(1); i1.getAssignations().add(a2);

        List<Transaction> result = service.splitBillOneToOne(trip);

        Transaction tb = findTransaction(result, "Bob", "Alice");
        Transaction tc = findTransaction(result, "Charlie", "Alice");

        assertNotNull(tb);
        assertNotNull(tc);

        // Each owes $15 (30/2)
        assertEquals(15.0, tb.getAmount(), 1e-6);
        assertEquals(15.0, tc.getAmount(), 1e-6);
    }

    @Test
    @DisplayName("Should minimize transactions in complex scenario")
    void testMinimizeTransactionsComplex() {
        /*
         * Scenario:
         * - Alice pays $90 for Bob, Charlie, Diana (each owes $30)
         * - Bob pays $60 for Charlie, Diana (each owes $30)
         * 
         * 
         * Minimum transactions: Charlie and Diana each pay Alice 60
         * Alice pay Bob 30
         */
        Trip trip = new Trip();
        Member alice = new Member(); alice.setNickname("Alice"); trip.getMembers().add(alice);
        Member bob = new Member(); bob.setNickname("Bob"); trip.getMembers().add(bob);
        Member charlie = new Member(); charlie.setNickname("Charlie"); trip.getMembers().add(charlie);
        Member diana = new Member(); diana.setNickname("Diana"); trip.getMembers().add(diana);

        // Alice pays $90 for Bob, Charlie, Diana
        Expense e1 = new Expense(); e1.setPayer(alice); e1.setTotalAmount(BigDecimal.valueOf(90)); trip.getExpenses().add(e1);
        Item i1 = new Item(); i1.setPrice(BigDecimal.valueOf(90)); i1.setQuantity(1); e1.getItems().add(i1);
        Assignation a1 = new Assignation(); a1.setMember(bob); a1.setQuantity(1); i1.getAssignations().add(a1);
        Assignation a2 = new Assignation(); a2.setMember(charlie); a2.setQuantity(1); i1.getAssignations().add(a2);
        Assignation a3 = new Assignation(); a3.setMember(diana); a3.setQuantity(1); i1.getAssignations().add(a3);

        // Bob pays $60 for Charlie, Diana
        Expense e2 = new Expense(); e2.setPayer(bob); e2.setTotalAmount(BigDecimal.valueOf(60)); trip.getExpenses().add(e2);
        Item i2 = new Item(); i2.setPrice(BigDecimal.valueOf(60)); i2.setQuantity(1); e2.getItems().add(i2);
        Assignation a4 = new Assignation(); a4.setMember(charlie); a4.setQuantity(1); i2.getAssignations().add(a4);
        Assignation a5 = new Assignation(); a5.setMember(diana); a5.setQuantity(1); i2.getAssignations().add(a5);

        List<Transaction> result = service.splitBillMinimum(trip);

        // The algorithm should minimize transactions to three
        assertTrue(result.size() == 3, "Should minimize number of transactions");

        Transaction db = findTransaction(result, "Diana", "Bob");
        Transaction ca = findTransaction(result, "Charlie", "Alice");
        Transaction da = findTransaction(result, "Diana", "Alice");

        assertNotNull(db);
        assertNotNull(ca);
        assertNotNull(da);

        // Each owes $15 (30/2)
        assertEquals(30, db.getAmount(), 1e-6);
        assertEquals(60, ca.getAmount(), 1e-6);
        assertEquals(30, da.getAmount(), 1e-6);

    }

}
