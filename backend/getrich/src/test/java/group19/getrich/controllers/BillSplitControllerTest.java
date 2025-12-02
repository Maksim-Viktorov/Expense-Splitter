package group19.getrich.controllers;

import com.fasterxml.jackson.databind.ObjectMapper;
import group19.getrich.dtos.ExpenseDTO;
import group19.getrich.dtos.MemberDTO;
import group19.getrich.dtos.TripDTO;
import group19.getrich.dtos.ItemDTO;
import group19.getrich.dtos.AssignationDTO;
import group19.getrich.mappers.*;
import group19.getrich.models.*;
import group19.getrich.repositories.*;
import group19.getrich.services.BillSplitService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(BillSplitController.class)
public class BillSplitControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private BillSplitService billSplitService;

    @MockBean
    private TripRepository tripRepository;

    @MockBean
    private ExpenseRepository expenseRepository;

    @MockBean
    private MemberRepository memberRepository;

    @MockBean
    private UserRepository userRepository;

    @MockBean
    private ItemRepository itemRepository;

    @MockBean
    private TripMapper tripMapper;

    @MockBean
    private MemberMapper memberMapper;

    @MockBean
    private ExpenseMapper expenseMapper;

    @MockBean
    private ItemMapper itemMapper;

    @MockBean
    private AssignationMapper assignationMapper;

    private User testUser;
    private Trip testTrip;
    private Member testMember;

    @BeforeEach
    void setUp() {      // create user and a trip
        testUser = new User();
        testUser.setId(1L);
        testUser.setUsername("test");
        testTrip = new Trip();
        testTrip.setId(1L);
        testTrip.setUser(testUser);
        testTrip.setDescription("Test Trip");
        testTrip.setHomeCurrency("USD");
        testTrip.setLocationCurrency("EUR");

        testMember = new Member();
        testMember.setId(1L);
        testMember.setNickname("Alice");    //a trip needs at least one member
    }

    @Test
    @DisplayName("Should create new user")
    void testCreateUser() throws Exception {
        User savedUser = new User();
        savedUser.setId(1234L);
        savedUser.setUsername("newuser");
        when(userRepository.save(any(User.class))).thenReturn(savedUser);

        mockMvc.perform(post("/api/bill-split/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\": \"newuser\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1234))
                .andExpect(jsonPath("$.username").value("newuser"));
    }

    @Test
    @DisplayName("Should return existing user if username exists")
    void testCreateUserExisting() throws Exception {
        when(userRepository.existsByUsername("existing")).thenReturn(true);
        when(userRepository.findByUsername("existing")).thenReturn(Optional.of(testUser));

        mockMvc.perform(post("/api/bill-split/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\": \"existing\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    @DisplayName("Should return 400 for missing username")
    void testCreateUserMissingUsername() throws Exception {
        mockMvc.perform(post("/api/bill-split/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Should return 400 for blank username")
    void testCreateUserBlankUsername() throws Exception {
        mockMvc.perform(post("/api/bill-split/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\": \"   \"}"))
                .andExpect(status().isBadRequest());
    }


    @Test
    @DisplayName("Should get trips for user")
    void testGetTripsForUser() throws Exception {
        testUser.setTrips(List.of(testTrip));
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));

        TripDTO tripDTO = new TripDTO(1L, "Test Trip", null, "USD", "EUR", 1L, List.of(), List.of());
        when(tripMapper.toDTO(any(Trip.class))).thenReturn(tripDTO);

        mockMvc.perform(get("/api/bill-split/users/1/trips"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].description").value("Test Trip"));
    }

    @Test
    @DisplayName("Should return 400 for non-existent user when getting trips")
    void testGetTripsForUserNotFound() throws Exception {
        when(userRepository.findById(999L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/bill-split/users/999/trips"))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Should get trip by ID")
    void testGetTripById() throws Exception {
        when(tripRepository.findById(1L)).thenReturn(Optional.of(testTrip));

        TripDTO tripDTO = new TripDTO(1L, "Test Trip", null, "USD", "EUR", 1L, List.of(), List.of());
        when(tripMapper.toDTO(testTrip)).thenReturn(tripDTO);
        mockMvc.perform(get("/api/bill-split/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.description").value("Test Trip"));
    }

    @Test
    @DisplayName("Should return 400 for non-existent trip")
    void testGetTripByIdNotFound() throws Exception {
        when(tripRepository.findById(999L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/bill-split/999"))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Should add trip for user")
    void testAddTripForUser() throws Exception {
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(tripMapper.toEntity(any(TripDTO.class))).thenReturn(testTrip);
        when(tripRepository.save(any(Trip.class))).thenReturn(testTrip);

        TripDTO tripDTO = new TripDTO(1L, "New Trip", null, "USD", "EUR", 1L, List.of(), List.of());
        when(tripMapper.toDTO(any(Trip.class))).thenReturn(tripDTO);

        mockMvc.perform(post("/api/bill-split/users/1/trips")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(tripDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    @DisplayName("Should return 400 when adding trip for non-existent user")
    void testAddTripForUserNotFound() throws Exception {
        when(userRepository.findById(999L)).thenReturn(Optional.empty());
        when(tripMapper.toEntity(any(TripDTO.class))).thenReturn(testTrip);

        TripDTO tripDTO = new TripDTO(null, "New Trip", null, "USD", "EUR", null, List.of(), List.of());

        mockMvc.perform(post("/api/bill-split/users/999/trips")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(tripDTO)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Should get members for trip")
    void testGetMembersForTrip() throws Exception {
        testTrip.getMembers().add(testMember);
        when(tripRepository.findById(1L)).thenReturn(Optional.of(testTrip));

        MemberDTO memberDTO = new MemberDTO(1L, "Alice");
        when(memberMapper.toDTO(any(Member.class))).thenReturn(memberDTO);

        mockMvc.perform(get("/api/bill-split/1/members"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].nickname").value("Alice"));
    }

    @Test
    @DisplayName("Should add member to trip")
    void testAddMemberToTrip() throws Exception {
        when(tripRepository.findById(1L)).thenReturn(Optional.of(testTrip));
        when(memberMapper.toEntity(any(MemberDTO.class))).thenReturn(testMember);
        when(memberRepository.save(any(Member.class))).thenReturn(testMember);

        MemberDTO memberDTO = new MemberDTO(1L, "Alice");
        when(memberMapper.toDTO(any(Member.class))).thenReturn(memberDTO);

        mockMvc.perform(post("/api/bill-split/trips/1/members")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nickname\": \"Alice\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nickname").value("Alice"));
    }

    @Test
    @DisplayName("Should return 400 when adding member to non-existent trip")
    void testAddMemberToTripNotFound() throws Exception {
        when(tripRepository.findById(999L)).thenReturn(Optional.empty());

        mockMvc.perform(post("/api/bill-split/trips/999/members")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nickname\": \"Alice\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Should get expenses for trip")
    void testGetExpensesForTrip() throws Exception {
        Expense expense = new Expense();
        expense.setId(1L);
        expense.setTotalAmount(BigDecimal.valueOf(100));
        expense.setDescription("Dinner");
        testTrip.getExpenses().add(expense);

        when(tripRepository.findById(1L)).thenReturn(Optional.of(testTrip));

        ExpenseDTO expenseDTO = new ExpenseDTO(1L, null, BigDecimal.valueOf(100), null, false, "Dinner", 1L, List.of());
        when(expenseMapper.toDTO(any(Expense.class))).thenReturn(expenseDTO);

        mockMvc.perform(get("/api/bill-split/1/expenses"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].description").value("Dinner"));
    }

    @Test
    @DisplayName("Should return 400 when getting expenses for non-existent trip")
    void testGetExpensesForTripNotFound() throws Exception {
        when(tripRepository.findById(999L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/bill-split/999/expenses"))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Should get minimum transactions for trip")
    void testSplitBillMinimum() throws Exception {
        when(tripRepository.findById(1L)).thenReturn(Optional.of(testTrip));

        List<Transaction> transactions = List.of(
                new Transaction("Bob", "Alice", 25.0),
                new Transaction("Charlie", "Alice", 15.0)
        );
        when(billSplitService.splitBillMinimum(any(Trip.class))).thenReturn(transactions);

        mockMvc.perform(get("/api/bill-split/1/minimum"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].fromAccount").value("Bob"))
                .andExpect(jsonPath("$[0].toAccount").value("Alice"))
                .andExpect(jsonPath("$[0].amount").value(25.0));
    }

    @Test
    @DisplayName("Should get one-to-one transactions for trip")
    void testSplitBillOneToOne() throws Exception {
        when(tripRepository.findById(1L)).thenReturn(Optional.of(testTrip));

        List<Transaction> transactions = List.of(
                new Transaction("Bob", "Alice", 20.0),
                new Transaction("Charlie", "Alice", 20.0)
        );
        when(billSplitService.splitBillOneToOne(any(Trip.class))).thenReturn(transactions);

        mockMvc.perform(get("/api/bill-split/1/one-to-one"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].amount").value(20.0));
    }

    @Test
    @DisplayName("Should get net balances for trip")
    void testGetNetBalances() throws Exception {
        Member alice = new Member();
        alice.setNickname("Alice");
        Member bob = new Member();
        bob.setNickname("Bob");

        Map<Member, BigDecimal> balances = new HashMap<>();
        balances.put(alice, BigDecimal.valueOf(30.0));
        balances.put(bob, BigDecimal.valueOf(-30.0));

        when(tripRepository.findById(1L)).thenReturn(Optional.of(testTrip));
        when(billSplitService.getNetBalance(any(Trip.class))).thenReturn(balances);

        mockMvc.perform(get("/api/bill-split/1/getNet"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.Alice").value(30.0))
                .andExpect(jsonPath("$.Bob").value(-30.0));
    }

    @Test
    @DisplayName("Should delete trip")
    void testDeleteTrip() throws Exception {
        when(tripRepository.findById(1L)).thenReturn(Optional.of(testTrip));
        doNothing().when(tripRepository).deleteById(1L);

        mockMvc.perform(delete("/api/bill-split/deleteTrip/1"))
                .andExpect(status().isOk());

        verify(tripRepository).deleteById(1L);
    }

    @Test
    @DisplayName("Should return 400 when deleting non-existent trip")
    void testDeleteTripNotFound() throws Exception {
        when(tripRepository.findById(999L)).thenReturn(Optional.empty());

        mockMvc.perform(delete("/api/bill-split/deleteTrip/999"))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Should delete expense")
    void testDeleteExpense() throws Exception {
        Expense expense = new Expense();
        expense.setId(1L);
        when(expenseRepository.findById(1L)).thenReturn(Optional.of(expense));
        doNothing().when(expenseRepository).deleteById(1L);

        mockMvc.perform(delete("/api/bill-split/deleteExpense/1"))
                .andExpect(status().isOk());

        verify(expenseRepository).deleteById(1L);
    }

    @Test
    @DisplayName("Should return 400 when deleting non-existent expense")
    void testDeleteExpenseNotFound() throws Exception {
        when(expenseRepository.findById(999L)).thenReturn(Optional.empty());

        mockMvc.perform(delete("/api/bill-split/deleteExpense/999"))
                .andExpect(status().isBadRequest());
    }

    //edge

    @Test
    @DisplayName("Should return empty list when trip has no expenses")
    void testGetExpensesEmptyTrip() throws Exception {
        when(tripRepository.findById(1L)).thenReturn(Optional.of(testTrip));

        mockMvc.perform(get("/api/bill-split/1/expenses"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$").isEmpty());
    }

    @Test
    @DisplayName("Should return empty transactions when no expenses")
    void testSplitBillMinimumNoExpenses() throws Exception {
        when(tripRepository.findById(1L)).thenReturn(Optional.of(testTrip));
        when(billSplitService.splitBillMinimum(any(Trip.class))).thenReturn(List.of());

        mockMvc.perform(get("/api/bill-split/1/minimum"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$").isEmpty());
    }

    @Test
    @DisplayName("Should add expense to trip successfully")
    void testAddExpenseToTrip() throws Exception {
        when(tripRepository.findById(1L)).thenReturn(Optional.of(testTrip));
        when(memberRepository.findById(1L)).thenReturn(Optional.of(testMember));

        Expense savedExpense = new Expense();
        savedExpense.setId(1L);
        savedExpense.setDescription("something");
        savedExpense.setTotalAmount(BigDecimal.valueOf(100));
        savedExpense.setPayer(testMember);

        when(expenseMapper.toEntity(any(ExpenseDTO.class))).thenReturn(savedExpense);
        when(itemMapper.toEntity(any(ItemDTO.class))).thenAnswer(inv -> {
            Item item = new Item();
            item.setId(1L);
            item.setDescription("something for test");
            item.setPrice(BigDecimal.valueOf(100));
            return item;
        });
        when(assignationMapper.toEntity(any(AssignationDTO.class))).thenAnswer(inv -> {
            Assignation a = new Assignation();
            a.setId(1L);
            a.setQuantity(1);   //normally this should always be 1
            return a;
        });
        when(expenseRepository.save(any(Expense.class))).thenReturn(savedExpense);

        ExpenseDTO expenseDTO = new ExpenseDTO(1L, LocalDateTime.of(2025, 12, 1, 10, 15, 30), BigDecimal.valueOf(100), null, false, "something for test", 1L, List.of());
        when(expenseMapper.toDTO(any(Expense.class))).thenReturn(expenseDTO);

        // Create request with items and assignations
        String requestBody = """
            {
                "description": "something",
                "totalAmount": 100,
                "payerId": 1,
                "items": [
                    {
                        "name": "something for test",
                        "price": 100,
                        "assignations": [
                            {"memberId": 1, "quantity": 1}
                        ]
                    }
                ]
            }
            """;

        mockMvc.perform(post("/api/bill-split/1/expenses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isOk());

        verify(expenseRepository).save(any(Expense.class));
    }

    @Test
    @DisplayName("Should return 400 when adding expense to non-existent trip")
    void testAddExpenseToTripNotFound() throws Exception {
        when(tripRepository.findById(123L)).thenReturn(Optional.empty());

        String requestBody = """
            {
                "description": "Dinner",
                "totalAmount": 100,
                "items": []
            }
            """;

        mockMvc.perform(post("/api/bill-split/123/expenses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Should return 400 when payer not found")
    void testAddExpenseToTripPayerNotFound() throws Exception {
        when(tripRepository.findById(1L)).thenReturn(Optional.of(testTrip));
        when(memberRepository.findById(999L)).thenReturn(Optional.empty());

        Expense expense = new Expense();
        when(expenseMapper.toEntity(any(ExpenseDTO.class))).thenReturn(expense);
        //the payerId only works if it is 1
        String requestBody = """
            {
                "description": "Dinner",
                "totalAmount": 100,
                "payerId": 999, 
                "items": []
            }
            """;

        mockMvc.perform(post("/api/bill-split/1/expenses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Should return 400 when assignation member not found")
    void testAddExpenseToTripAssignationMemberNotFound() throws Exception {
        when(tripRepository.findById(1L)).thenReturn(Optional.of(testTrip));
        when(memberRepository.findById(1L)).thenReturn(Optional.of(testMember));
        when(memberRepository.findById(999L)).thenReturn(Optional.empty()); //not found

        Expense expense = new Expense();
        expense.setDescription("something");
        when(expenseMapper.toEntity(any(ExpenseDTO.class))).thenReturn(expense);
        when(itemMapper.toEntity(any(ItemDTO.class))).thenAnswer(inv -> {
            Item item = new Item();
            item.setDescription("something for test");
            return item;
        });
        when(assignationMapper.toEntity(any(AssignationDTO.class))).thenAnswer(inv -> {     //assignation exist, but member not found. ideally this shall never happen (pray)
            Assignation a = new Assignation();
            a.setQuantity(1);
            return a;
        });

        String requestBody = """
            {
                "description": "something",
                "totalAmount": 100,
                "payerId": 1,
                "items": [
                    {
                        "name": "something for test",
                        "price": 100,
                        "assignations": [
                            {"memberId": 999, "quantity": 1}
                        ]
                    }
                ]
            }
            """;

        mockMvc.perform(post("/api/bill-split/1/expenses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest());
    }
}
