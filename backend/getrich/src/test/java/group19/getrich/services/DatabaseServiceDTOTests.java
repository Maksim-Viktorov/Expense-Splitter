package group19.getrich.services;

import group19.getrich.models.*;
import group19.getrich.repositories.*;
import group19.getrich.services.DatabaseService;
import group19.getrich.dtos.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.Rollback;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.test.annotation.Commit;


import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.ArrayList;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class DatabaseServiceDTOTests {

    @Autowired private DatabaseService service;

    @Autowired private UserRepository userRepo;
    @Autowired private TripRepository tripRepo;
    @Autowired private MemberRepository memberRepo;
    @Autowired private ExpenseRepository expenseRepo;
    @Autowired private ItemRepository itemRepo;
    @Autowired private AssignationRepository assignRepo;

    // ------------------------------------------------------------------
    // Helpers
    // ------------------------------------------------------------------
    private Long seedUser() {
        User u = new User();
        u.setUsername("tester");
        userRepo.save(u);
        return u.getId();
    }

    private MemberDTO makeMemberDTO(String name) {
        return new MemberDTO(null, name);
    }

    private ItemDTO makeItemDTO(String desc, BigDecimal price, int qty) {
        return new ItemDTO(null, desc, price, qty, List.of());
    }

    private ExpenseDTO makeExpenseDTO(Long payerId, BigDecimal totalAmount, List<ItemDTO> items) {
        return new ExpenseDTO(
                null,
                LocalDateTime.now(),
                totalAmount,
                null,
                false,
                "Test expense",
                payerId,
                items
        );
    }

    // ------------------------------------------------------------------
    // User Tests
    // ------------------------------------------------------------------

    @Test
    void shouldAddUser() {
        service.addUser("alex");
        assertTrue(userRepo.existsByUsername("alex"));
    }

    @Test
    void shouldNotAllowDuplicateUser() {
        service.addUser("alex");
        assertThrows(IllegalArgumentException.class, () -> service.addUser("alex"));
    }

    // ------------------------------------------------------------------
    // Trip Tests
    // ------------------------------------------------------------------

    @Test
    void shouldCreateTripForUser() {
        Long userId = seedUser();

        TripDTO dto = new TripDTO(
                null, "Ski trip", LocalDateTime.now(),
                "USD","EUR", userId,
                List.of(makeMemberDTO("john"), makeMemberDTO("lucas")),
                List.of()
        );

        TripDTO saved = service.createTripForUser(userId, dto);

        assertNotNull(saved.getId());
        assertEquals("Ski trip", saved.getDescription());
        assertEquals(2, saved.getMembers().size());
    }

    @Test
    void shouldGetTripById() {
        Long userId = seedUser();

        TripDTO dto = new TripDTO(
                null,"Tokyo", LocalDateTime.now(),
                "USD","JPY", userId,
                List.of(makeMemberDTO("anna")), List.of()
        );

        TripDTO saved = service.createTripForUser(userId, dto);

        TripDTO found = service.getTripById(saved.getId());

        assertEquals("Tokyo", found.getDescription());
        assertEquals(1, found.getMembers().size());
    }

    @Test
    void shouldUpdateTrip() {
        Long userId = seedUser();

        TripDTO saved = service.createTripForUser(userId,
            new TripDTO(null, "TripA", LocalDateTime.now(), "USD", "USD", userId, List.of(), List.of())
        );

        TripDTO updated = new TripDTO(
                saved.getId(),
                "New Name",
                LocalDateTime.now(),
                "USD",
                "EUR",
                userId,
                saved.getMembers(),
                List.of()
        );

        TripDTO result = service.updateTrip(updated);

        assertEquals("New Name", result.getDescription());
        assertEquals("EUR", result.getLocationCurrency());
    }

    @Test
    void shouldDeleteTrip() {
        Long userId = seedUser();

        TripDTO saved = service.createTripForUser(userId,
                new TripDTO(null, "X", LocalDateTime.now(), "USD", "EUR", userId, List.of(), List.of())
        );

        Long id = saved.getId();
        service.deleteTrip(id);
        assertFalse(tripRepo.findById(id).isPresent());
    }

    // ------------------------------------------------------------------
    // Member Tests
    // ------------------------------------------------------------------

    @Test
    void shouldAddMemberToTrip() {
        Long userId = seedUser();
        TripDTO trip = service.createTripForUser(userId,
                new TripDTO(null, "TestTrip", LocalDateTime.now(), "USD", "EUR", userId, List.of(), List.of())
        );

        MemberDTO saved = service.addMemberToTrip(trip.getId(), makeMemberDTO("alex"));
        assertNotNull(saved.getId());
        assertEquals("alex", saved.getNickname());
    }

    @Test
    void shouldRemoveMemberFromTrip() {
        Long userId = seedUser();
        TripDTO trip = service.createTripForUser(userId,
                new TripDTO(null, "A", LocalDateTime.now(), "USD", "EUR", userId, List.of(), List.of())
        );

        MemberDTO m = service.addMemberToTrip(trip.getId(), makeMemberDTO("john"));

        service.removeMemberFromTrip(trip.getId(), m.getId());

        assertFalse(memberRepo.findById(m.getId()).isPresent());
    }

    @Test
    void shouldGetMembersForTrip() {
        Long userId = seedUser();
        TripDTO t = service.createTripForUser(userId,
                new TripDTO(null, "A", LocalDateTime.now(), "USD", "EUR", userId,
                        List.of(makeMemberDTO("john"), makeMemberDTO("tom")),
                        List.of())
        );

        List<MemberDTO> result = service.getMembersForTrip(t.getId());

        assertEquals(2, result.size());
        assertTrue(result.stream().anyMatch(m -> m.getNickname().equals("john")));
    }

    // ------------------------------------------------------------------
    // Expense Tests
    // ------------------------------------------------------------------

    @Test
    void shouldCreateExpenseAndItems() {
        Long userId = seedUser();

        TripDTO trip = service.createTripForUser(userId,
                new TripDTO(null, "Demo", LocalDateTime.now(), "USD", "EUR", userId,
                        List.of(makeMemberDTO("anna")), List.of())
        );

        Long payerId = trip.getMembers().get(0).getId();

        ItemDTO i1 = makeItemDTO("Beer", new BigDecimal("4.50"), 2);
        ItemDTO i2 = makeItemDTO("Pizza", new BigDecimal("12.00"), 1);

        ExpenseDTO expense = makeExpenseDTO(payerId, new BigDecimal("21.00"), List.of(i1, i2));

        ExpenseDTO saved = service.createExpense(trip.getId(), expense);

        assertNotNull(saved.getId());
        assertEquals(2, saved.getItems().size());
        assertEquals(payerId, saved.getPayerId());
    }

    // ------------------------------------------------------------------
    // Assignation Tests
    // ------------------------------------------------------------------

    @Test
    void shouldCreateAssignations() {
        Long userId = seedUser();

        TripDTO trip = service.createTripForUser(userId,
                new TripDTO(null,"Test",LocalDateTime.now(),"USD","EUR",userId,
                        List.of(makeMemberDTO("m1"), makeMemberDTO("m2")), List.of())
        );

        Long memberId = trip.getMembers().get(0).getId();

        ItemDTO item = makeItemDTO("Cola", new BigDecimal("2.00"), 1);
        ExpenseDTO expense = makeExpenseDTO(memberId, new BigDecimal("2.00"), List.of(item));
        ExpenseDTO savedExp = service.createExpense(trip.getId(), expense);

        ItemDTO savedItem = savedExp.getItems().get(0);

        AssignationDTO a = new AssignationDTO(null, memberId, savedItem.getId(), 1);

        ArrayList<AssignationDTO> assignations = new ArrayList<>();
        assignations.add(a);
        AssignationDTO saved = service.addAssignations(savedExp.getId(), assignations).get(0);

        assertNotNull(saved.getId());
        assertEquals(memberId, saved.getMemberId());
        assertEquals(savedItem.getId(), saved.getItemId());
    }

    // ------------------------------------------------------------------
    // Cascade Tests
    // ------------------------------------------------------------------

    @Test
    void deletingItemShouldDeleteAssignations() {
        Long userId = seedUser();

        TripDTO trip = service.createTripForUser(userId,
                new TripDTO(null,"CascadeA",LocalDateTime.now(),"USD","EUR",userId,
                        List.of(makeMemberDTO("m1")), List.of())
        );

        Long payerId = trip.getMembers().get(0).getId();
        ItemDTO item = makeItemDTO("Water", new BigDecimal("1.00"), 1);
        ExpenseDTO exp = makeExpenseDTO(payerId, new BigDecimal("1.00"), List.of(item));
        ExpenseDTO savedExp = service.createExpense(trip.getId(), exp);

        ItemDTO savedItem = savedExp .getItems().get(0);
        Long itemId = savedItem.getId();

        AssignationDTO a = new AssignationDTO(null, payerId, itemId, 1);
        ArrayList<AssignationDTO> assignations = new ArrayList<>();
        assignations.add(a);
        AssignationDTO savedAssign = service.addAssignations(savedExp.getId(), assignations).get(0);

        Long assignId = savedAssign.getId();

        service.deleteItem(itemId);

        assertFalse(itemRepo.findById(itemId).isPresent());
        assertFalse(assignRepo.findById(assignId).isPresent());
    }

    @Test
    void deletingMemberShouldDeleteAssignations() {
        Long userId = seedUser();

        TripDTO trip = service.createTripForUser(userId,
                new TripDTO(null,"CascadeB",LocalDateTime.now(),"USD","EUR",userId,
                        List.of(makeMemberDTO("m1")), List.of())
        );

        Long memberId = trip.getMembers().get(0).getId();
        ItemDTO item = makeItemDTO("Juice", new BigDecimal("3.00"), 1);
        ExpenseDTO exp = makeExpenseDTO(memberId, new BigDecimal("3.00"), List.of(item));
        ExpenseDTO savedExp = service.createExpense(trip.getId(), exp);

        ItemDTO savedItem = savedExp.getItems().get(0);

        AssignationDTO a = new AssignationDTO(null, memberId, savedItem.getId() , 1);
        ArrayList<AssignationDTO> assignations = new ArrayList<>();
        assignations.add(a);
        AssignationDTO savedAssign = service.addAssignations(savedExp.getId(), assignations).get(0);

        Long assignId = savedAssign.getId();

        service.removeMemberFromTrip(trip.getId(), memberId);

        assertFalse(memberRepo.findById(memberId).isPresent());
        assertFalse(assignRepo.findById(assignId).isPresent());
    }
/*
   @Test
   void updateAndDeleteItem() {
      service.addUser("u1");
      Long userId = userRepo.findByUsername("u1").get().getId();

      TripDTO trip = service.createTripForUser(userId, new TripDTO());
      MemberDTO m = service.addMemberToTrip(trip.getId(), new MemberDTO(null, "A"));

      ExpenseDTO ex = new ExpenseDTO(null, LocalDateTime.now(), BigDecimal.TEN, null, true, "Exp", m.getId(), null);
      ExpenseDTO sEx = service.createExpense(trip.getId(), ex);

      // CORRECTED constructor call
      ItemDTO item = new ItemDTO(null, "Burger", BigDecimal.valueOf(10), 1, null);
      ItemDTO sIt = service.addItemToExpense(sEx.getId(), item);

      // update — also corrected
      ItemDTO up = new ItemDTO(null, "Pizza", BigDecimal.valueOf(20), 5, null);
      ItemDTO sUp = service.updateItem(sIt.getId(), up);

      assertEquals("Pizza", sUp.getDescription());
      assertEquals(BigDecimal.valueOf(20), sUp.getPrice());
      assertEquals(5, sUp.getQuantity());

      service.deleteItem(sIt.getId());

      assertTrue(service.getItemsForExpense(sEx.getId()).isEmpty());
   }


 @Test
void updateAndDeleteAssignation() {

    // 1) create user
    service.addUser("maxTestUser");
    Long userId = userRepo.findByUsername("maxTestUser").get().getId();

    // 2) create trip
    TripDTO trip = new TripDTO();
    trip = service.createTripForUser(userId, trip);

    // 3) add two members
    MemberDTO m1 = new MemberDTO(null, "Max");
    m1 = service.addMemberToTrip(trip.getId(), m1);

    MemberDTO m2 = new MemberDTO(null, "John");
    m2 = service.addMemberToTrip(trip.getId(), m2);

    // 4) create expense
    ExpenseDTO expense = new ExpenseDTO(
            null,
            LocalDateTime.now(),
            BigDecimal.valueOf(200),
            null,
            true,
            "Hotel",
            m1.getId(),
            new ArrayList<>()
    );
    expense = service.createExpense(trip.getId(), expense);

    // 5) create items
    ItemDTO item1 = new ItemDTO(null, "Room", BigDecimal.valueOf(200), 1, new ArrayList<>());
    item1 = service.addItemToExpense(expense.getId(), item1);

    ItemDTO item2 = new ItemDTO(null, "Breakfast", BigDecimal.valueOf(20), 2, new ArrayList<>());
    item2 = service.addItemToExpense(expense.getId(), item2);

    // 6) one assignation
    AssignationDTO a = new AssignationDTO(null, m2.getId(), item1.getId(), 1);
    a = service.addAssignations(expense.getId(), List.of(a)).get(0);

    // --- UPDATE ASSIGNATION ---
    a.setQuantity(3);
    a = service.updateAssignation(a);
    assertEquals(3, a.getQuantity());

    // --- DELETE ASSIGNATION ---
    service.deleteAssignation(a.getId());
    List<AssignationDTO> remaining =
            service.getAssignationsForExpense(expense.getId());
    assertTrue(remaining.isEmpty());
}

*/
}
