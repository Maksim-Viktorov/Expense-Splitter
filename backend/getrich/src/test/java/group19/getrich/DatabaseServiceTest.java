package group19.getrich;

import group19.getrich.Models.*;
import group19.getrich.Repositories.*;
import group19.getrich.Services.DatabaseService;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.test.annotation.Rollback;
import org.springframework.test.context.ActiveProfiles;


import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@ActiveProfiles("test")
@SpringBootTest
@Transactional  // Rollback after each test (clean database)
public class DatabaseServiceTest {

    @Autowired
    private DatabaseService db;

    @Autowired
    private UserRepository userRepo;

    @Autowired
    private SessionRepository sessionRepo;

    @Autowired
    private SessionMemberRepository memberRepo;

    // ===== BASIC FUNCTIONALITY TESTS =====

    @Test
    void testAddUser() {
        // Act
        db.addUser("alice");

        // Assert
        assertTrue(userRepo.existsByUsername("alice"), "User should exist in database");
        User user = userRepo.findByUsername("alice").orElse(null);
        assertNotNull(user, "User should be retrievable");
        assertEquals("alice", user.getUsername());

        System.out.println("✓ User 'alice' added successfully");
    }

    @Test
    void testNewSession() {
        // Arrange
        db.addUser("alice");

        // Act
        Long id = db.newSession("alice", "USD", "EUR", List.of("alice", "bob"));

        assertNotNull(id, "Session ID should not be null");

        Session session = sessionRepo.findByUserUsername("alice").orElse(null);
        assertNotNull(session, "Session should exist");
        assertEquals(id, session.getId());

        // Verify members were created
        List<SessionMember> members = memberRepo.findAll();
        assertEquals(2, members.stream()
            .filter(m -> m.getSession().getId().equals(id))
            .count(), "Should have 2 members");

        System.out.println("✓ Session created: " + id);
    }

    @Test
    void testAddPayment() {

        // Arrange
        db.addUser("alice");
        Long id = db.newSession("alice", "USD", "EUR", List.of("alice", "bob"));

        // Act
        db.addPayment("alice", "bob", new BigDecimal("50.00"));

        // Assert
        Session session = sessionRepo.findByUserUsername("alice").orElseThrow();
        SessionMember bob = memberRepo.findBySessionAndNickname(session, "bob")
            .orElseThrow();

        assertEquals(new BigDecimal("50.00"), bob.getAmount(),
            "Bob's amount should be 50.00");

        System.out.println("✓ Payment added successfully");
    }

    // ===== EDGE CASE TESTS =====

    @Test
    void testAddDuplicateUser() {
        // Arrange
        db.addUser("alice");

        // Act & Assert
        Exception exception = assertThrows(IllegalArgumentException.class, () -> {
            db.addUser("alice");
        });

        assertEquals("Username already exists", exception.getMessage());
        System.out.println("✓ Duplicate user correctly rejected");
    }

    @Test
    void testNewSessionWithNoNicknames() {
        // Arrange
        db.addUser("alice");

        // Act & Assert
        Exception exception = assertThrows(IllegalArgumentException.class, () -> {
            db.newSession("alice", "USD", "EUR", List.of());
        });

        assertEquals("At least one nickname required", exception.getMessage());
        System.out.println("✓ Empty nickname list correctly rejected");
    }

    @Test
    void testNewSessionWithNonexistentUser() {
        // Act & Assert
        Exception exception = assertThrows(IllegalArgumentException.class, () -> {
            db.newSession("nonexistent", "USD", "EUR", List.of("alice"));
        });

        assertEquals("User not found", exception.getMessage());
        System.out.println("✓ Nonexistent user correctly rejected");
    }

    @Test
    void testAddPaymentWithNegativeAmount() {
        // Arrange
        db.addUser("alice");
        db.newSession("alice", "USD", "EUR", List.of("alice", "bob"));

        // Act & Assert
        Exception exception = assertThrows(IllegalArgumentException.class, () -> {
            db.addPayment("alice", "bob", new BigDecimal("-10.00"));
        });

        assertEquals("Amount must be > 0", exception.getMessage());
        System.out.println("✓ Negative payment correctly rejected");
    }

    @Test
    void testAddPaymentToNonexistentNickname() {
        // Arrange
        db.addUser("alice");
        db.newSession("alice", "USD", "EUR", List.of("alice", "bob"));

        // Act & Assert
        Exception exception = assertThrows(IllegalArgumentException.class, () -> {
            db.addPayment("alice", "charlie", new BigDecimal("50.00"));
        });

        assertEquals("Nickname not found", exception.getMessage());
        System.out.println("✓ Nonexistent nickname correctly rejected");
    }

    @Test
    void testNewSessionReplacesOldSession() {
        // Arrange
        db.addUser("alice");
        Long id1 = db.newSession("alice", "USD", "EUR", List.of("alice", "bob"));

        // Act
        Long id2 = db.newSession("alice", "GBP", "JPY", List.of("charlie"));

        // Assert
        assertNotEquals(id1, id2, "New session should have different ID");

        // Old session should be deleted
        assertTrue(sessionRepo.findById(id1).isEmpty(), "Old session should be deleted");

        // New session should exist
        Session newSession = sessionRepo.findByUserUsername("alice").orElseThrow();
        assertEquals(id2, newSession.getId());

        // Only new member should exist
        SessionMember charlie = memberRepo.findBySessionAndNickname(newSession, "charlie")
            .orElseThrow();
        assertNotNull(charlie);

        System.out.println("✓ Old session correctly replaced");
    }

    @Test
    void testMultiplePayments() {
        // Arrange
        db.addUser("alice");
        db.newSession("alice", "USD", "EUR", List.of("alice", "bob"));

        // Act
        db.addPayment("alice", "bob", new BigDecimal("50.00"));
        db.addPayment("alice", "bob", new BigDecimal("30.00"));
        db.addPayment("alice", "bob", new BigDecimal("20.00"));

        // Assert
        Session session = sessionRepo.findByUserUsername("alice").orElseThrow();
        SessionMember bob = memberRepo.findBySessionAndNickname(session, "bob").orElseThrow();

        assertEquals(new BigDecimal("100.00"), bob.getAmount(),
            "Bob's total should be 100.00");

        System.out.println("✓ Multiple payments accumulated correctly");
    }

    @Test
    void testGetSessionMembers() {
        // Arrange
        db.addUser("alice");
        db.newSession("alice", "USD", "EUR", List.of("alice", "bob", "charlie"));
        db.addPayment("alice", "bob", new BigDecimal("50.00"));
        db.addPayment("alice", "charlie", new BigDecimal("30.00"));

        // Act
        List<DatabaseService.NicknameAmount> members = db.getSessionMembers("alice");

        // Assert
        assertEquals(3, members.size(), "Should have 3 session members");

        for (DatabaseService.NicknameAmount na : members) {
            switch (na.nickname) {
                case "alice" -> assertEquals(BigDecimal.ZERO, na.amount, "Alice should have 0.00");
                case "bob" -> assertEquals(new BigDecimal("50.00"), na.amount, "Bob should have 50.00");
                case "charlie" -> assertEquals(new BigDecimal("30.00"), na.amount, "Charlie should have 30.00");
                default -> fail("Unexpected nickname: " + na.nickname);
            }
        }

        System.out.println("✓ Retrieved session members successfully");
    }

    @Test
    void testGeLocationCurrency() {
        // Arrange
        db.addUser("alice");
        db.newSession("alice", "USD", "EUR", List.of("alice", "bob"));

        // Act
        String locCurrency = db.getLocationCurrency("alice");

        // Assert
        assertEquals("EUR", locCurrency, "Location currency should be EUR");

        System.out.println("✓ Retrieved location currency successfully");
    }

    @Test
    void testGetHomeCurrency() {
        // Arrange
        db.addUser("alice");
        db.newSession("alice", "USD", "EUR", List.of("alice", "bob"));

        // Act
        String homeCurrency = db.getHomeCurrency("alice");

        // Assert
        assertEquals("USD", homeCurrency, "Home currency should be USD");

        System.out.println("✓ Retrieved home currency successfully");
    }
}
