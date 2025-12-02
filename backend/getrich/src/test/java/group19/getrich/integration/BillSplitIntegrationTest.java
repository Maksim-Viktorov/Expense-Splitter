package group19.getrich.integration;

import com.fasterxml.jackson.databind.ObjectMapper;
import group19.getrich.models.*;
import group19.getrich.repositories.*;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class BillSplitIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private TripRepository tripRepository;

    @Autowired
    private MemberRepository memberRepository;

    @Autowired
    private ExpenseRepository expenseRepository;

    @Autowired
    private ItemRepository itemRepository;

    @BeforeEach
    void setUp() {
        itemRepository.deleteAll();
        expenseRepository.deleteAll();
        memberRepository.deleteAll();
        tripRepository.deleteAll();
        userRepository.deleteAll();
    }

    @Test
    @DisplayName("Integration: Create new user")
    void testCreateUser() throws Exception {
        MvcResult result = mockMvc.perform(post("/api/bill-split/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\": \"testUser\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("testUser"))
                .andExpect(jsonPath("$.id").exists())
                .andReturn();

        // Verify user exists in database
        assertThat(userRepository.findByUsername("testUser")).isPresent();
    }

    @Test
    @DisplayName("Integration: Get existing user by username")
    void testCreateUserExisting() throws Exception {
        // First create the user
        mockMvc.perform(post("/api/bill-split/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\": \"existinguser\"}"))
                .andExpect(status().isOk());

        // Try to create the same user - should return existing
        mockMvc.perform(post("/api/bill-split/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\": \"existinguser\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("existinguser"));

        // Verify only one user exists
        assertThat(userRepository.count()).isEqualTo(1);
    }

    @Test
    @DisplayName("Integration: Reject blank username")
    void testCreateUserBlankUsername() throws Exception {
        mockMvc.perform(post("/api/bill-split/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\": \"  \"}"))
                .andExpect(status().isBadRequest());

        assertThat(userRepository.count()).isEqualTo(0);
    }

    // ==================== Trip Tests ====================

    @Test
    @DisplayName("Integration: Create trip for user")
    void testCreateTrip() throws Exception {
        // Create user first
        MvcResult userResult = mockMvc.perform(post("/api/bill-split/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\": \"tripowner\"}"))
                .andExpect(status().isOk())
                .andReturn();

        Long userId = objectMapper.readTree(userResult.getResponse().getContentAsString())
                .get("id").asLong();

        // Create trip
        String tripJson = """
            {
                "description": "Beach Vacation",
                "homeCurrency": "USD",
                "locationCurrency": "EUR"
            }
            """;

        mockMvc.perform(post("/api/bill-split/users/" + userId + "/trips")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(tripJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.description").value("Beach Vacation"))
                .andExpect(jsonPath("$.homeCurrency").value("USD"))
                .andExpect(jsonPath("$.locationCurrency").value("EUR"));

        // Verify trip in database
        assertThat(tripRepository.count()).isEqualTo(1);
    }

    @Test
    @DisplayName("Integration: Get trips for user")
    void testGetTripsForUser() throws Exception {
        // Create user and trip
        MvcResult userResult = mockMvc.perform(post("/api/bill-split/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\": \"multitrip\"}"))
                .andExpect(status().isOk())
                .andReturn();

        Long userId = objectMapper.readTree(userResult.getResponse().getContentAsString())
                .get("id").asLong();

        // Create two trips
        mockMvc.perform(post("/api/bill-split/users/" + userId + "/trips")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"description\": \"Trip 1\", \"homeCurrency\": \"USD\", \"locationCurrency\": \"EUR\"}"))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/bill-split/users/" + userId + "/trips")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"description\": \"Trip 2\", \"homeCurrency\": \"GBP\", \"locationCurrency\": \"JPY\"}"))
                .andExpect(status().isOk());

        // Get all trips
        mockMvc.perform(get("/api/bill-split/users/" + userId + "/trips"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    @DisplayName("Integration: Get trip by ID")
    void testGetTripById() throws Exception {
        // Setup: Create user and trip
        MvcResult userResult = mockMvc.perform(post("/api/bill-split/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\": \"gettripuser\"}"))
                .andExpect(status().isOk())
                .andReturn();

        Long userId = objectMapper.readTree(userResult.getResponse().getContentAsString())
                .get("id").asLong();

        MvcResult tripResult = mockMvc.perform(post("/api/bill-split/users/" + userId + "/trips")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"description\": \"Solo Trip\", \"homeCurrency\": \"USD\", \"locationCurrency\": \"MXN\"}"))
                .andExpect(status().isOk())
                .andReturn();

        Long tripId = objectMapper.readTree(tripResult.getResponse().getContentAsString())
                .get("id").asLong();

        // Get trip by ID
        mockMvc.perform(get("/api/bill-split/" + tripId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.description").value("Solo Trip"));
    }

    // ==================== Member Tests ====================

    @Test
    @DisplayName("Integration: Add member to trip")
    void testAddMemberToTrip() throws Exception {
        // Setup: Create user and trip
        Long tripId = createUserAndTrip("memberowner", "Member Trip");

        // Add member
        mockMvc.perform(post("/api/bill-split/trips/" + tripId + "/members")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nickname\": \"Alice\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nickname").value("Alice"));

        // Verify in database
        assertThat(memberRepository.count()).isEqualTo(1);
    }

    @Test
    @DisplayName("Integration: Get members for trip")
    void testGetMembersForTrip() throws Exception {
        Long tripId = createUserAndTrip("getmembers", "Group Trip");

        // Add multiple members
        mockMvc.perform(post("/api/bill-split/trips/" + tripId + "/members")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nickname\": \"Alice\"}"))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/bill-split/trips/" + tripId + "/members")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nickname\": \"Bob\"}"))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/bill-split/trips/" + tripId + "/members")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nickname\": \"Charlie\"}"))
                .andExpect(status().isOk());

        // Get members
        mockMvc.perform(get("/api/bill-split/" + tripId + "/members"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(3));
    }

    // ==================== Expense Tests ====================

    @Test
    @DisplayName("Integration: Add expense to trip")
    void testAddExpenseToTrip() throws Exception {
        Long tripId = createUserAndTrip("expenseowner", "Expense Trip");

        // Add a member first (payer)
        MvcResult memberResult = mockMvc.perform(post("/api/bill-split/trips/" + tripId + "/members")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nickname\": \"Alice\"}"))
                .andExpect(status().isOk())
                .andReturn();

        Long payerId = objectMapper.readTree(memberResult.getResponse().getContentAsString())
                .get("id").asLong();

        // Add expense with item and assignation
        String expenseJson = String.format("""
            {
                "description": "Dinner",
                "totalAmount": 100.00,
                "payerId": %d,
                "equalSplit": false,
                "items": [
                    {
                        "description": "Pizza",
                        "price": 100.00,
                        "quantity": 1,
                        "assignations": [
                            {"memberId": %d, "quantity": 1}
                        ]
                    }
                ]
            }
            """, payerId, payerId);

        mockMvc.perform(post("/api/bill-split/" + tripId + "/expenses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(expenseJson))
                .andExpect(status().isOk());

        // Verify expense in database
        assertThat(expenseRepository.count()).isEqualTo(1);
        assertThat(itemRepository.count()).isEqualTo(1);
    }

    @Test
    @DisplayName("Integration: Get expenses for trip")
    void testGetExpensesForTrip() throws Exception {
        Long tripId = createUserAndTrip("getexpenses", "Expense List Trip");

        // Add member
        MvcResult memberResult = mockMvc.perform(post("/api/bill-split/trips/" + tripId + "/members")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nickname\": \"Bob\"}"))
                .andExpect(status().isOk())
                .andReturn();

        Long memberId = objectMapper.readTree(memberResult.getResponse().getContentAsString())
                .get("id").asLong();

        // Add expense
        String expenseJson = String.format("""
            {
                "description": "Lunch",
                "totalAmount": 50.00,
                "payerId": %d,
                "equalSplit": true,
                "items": []
            }
            """, memberId);

        mockMvc.perform(post("/api/bill-split/" + tripId + "/expenses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(expenseJson))
                .andExpect(status().isOk());

        // Get expenses
        mockMvc.perform(get("/api/bill-split/" + tripId + "/expenses"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].description").value("Lunch"));
    }

    // ==================== Bill Split Tests ====================

    @Test
    @DisplayName("Integration: Calculate minimum transactions")
    void testSplitBillMinimum() throws Exception {
        Long tripId = createTripWithExpenses();

        mockMvc.perform(get("/api/bill-split/" + tripId + "/minimum"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }

    @Test
    @DisplayName("Integration: Calculate one-to-one transactions")
    void testSplitBillOneToOne() throws Exception {
        Long tripId = createTripWithExpenses();

        mockMvc.perform(get("/api/bill-split/" + tripId + "/one-to-one"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }

    @Test
    @DisplayName("Integration: Get net balances")
    void testGetNetBalances() throws Exception {
        Long tripId = createTripWithExpenses();

        mockMvc.perform(get("/api/bill-split/" + tripId + "/getNet"))
                .andExpect(status().isOk());
    }

    // ==================== Delete Tests ====================

    @Test
    @DisplayName("Integration: Delete trip")
    void testDeleteTrip() throws Exception {
        Long tripId = createUserAndTrip("deleteowner", "Delete Me Trip");

        assertThat(tripRepository.count()).isEqualTo(1);

        mockMvc.perform(delete("/api/bill-split/deleteTrip/" + tripId))
                .andExpect(status().isOk());

        assertThat(tripRepository.count()).isEqualTo(0);
    }

    @Test
    @DisplayName("Integration: Delete expense")
    void testDeleteExpense() throws Exception {
        Long tripId = createUserAndTrip("deleteexpense", "Expense Delete Trip");

        // Add member
        MvcResult memberResult = mockMvc.perform(post("/api/bill-split/trips/" + tripId + "/members")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nickname\": \"Charlie\"}"))
                .andExpect(status().isOk())
                .andReturn();

        Long memberId = objectMapper.readTree(memberResult.getResponse().getContentAsString())
                .get("id").asLong();

        // Add expense
        String expenseJson = String.format("""
            {
                "description": "Coffee",
                "totalAmount": 10.00,
                "payerId": %d,
                "equalSplit": true,
                "items": []
            }
            """, memberId);

        MvcResult expenseResult = mockMvc.perform(post("/api/bill-split/" + tripId + "/expenses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(expenseJson))
                .andExpect(status().isOk())
                .andReturn();

        Long expenseId = objectMapper.readTree(expenseResult.getResponse().getContentAsString())
                .get("id").asLong();

        assertThat(expenseRepository.count()).isEqualTo(1);

        // Delete expense
        mockMvc.perform(delete("/api/bill-split/deleteExpense/" + expenseId))
                .andExpect(status().isOk());

        assertThat(expenseRepository.count()).isEqualTo(0);
    }

    // ==================== Error Handling Tests ====================

    @Test
    @DisplayName("Integration: Return 400 for non-existent trip")
    void testGetNonExistentTrip() throws Exception {
        mockMvc.perform(get("/api/bill-split/99999"))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Integration: Return 400 for non-existent user trips")
    void testGetTripsForNonExistentUser() throws Exception {
        mockMvc.perform(get("/api/bill-split/users/99999/trips"))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Integration: Return 400 when adding expense with invalid payer")
    void testAddExpenseInvalidPayer() throws Exception {
        Long tripId = createUserAndTrip("invalidpayer", "Invalid Payer Trip");

        String expenseJson = """
            {
                "description": "Invalid",
                "totalAmount": 100.00,
                "payerId": 99999,
                "equalSplit": true,
                "items": []
            }
            """;

        mockMvc.perform(post("/api/bill-split/" + tripId + "/expenses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(expenseJson))
                .andExpect(status().isBadRequest());
    }

    // ==================== Full Flow Tests ====================

    @Test
    @DisplayName("Integration: Complete bill split workflow")
    void testCompleteBillSplitWorkflow() throws Exception {
        // 1. Create user
        MvcResult userResult = mockMvc.perform(post("/api/bill-split/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\": \"workflowuser\"}"))
                .andExpect(status().isOk())
                .andReturn();
        Long userId = objectMapper.readTree(userResult.getResponse().getContentAsString()).get("id").asLong();

        // 2. Create trip
        MvcResult tripResult = mockMvc.perform(post("/api/bill-split/users/" + userId + "/trips")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"description\": \"Weekend Getaway\", \"homeCurrency\": \"USD\", \"locationCurrency\": \"CAD\"}"))
                .andExpect(status().isOk())
                .andReturn();
        Long tripId = objectMapper.readTree(tripResult.getResponse().getContentAsString()).get("id").asLong();

        // 3. Add members
        MvcResult aliceResult = mockMvc.perform(post("/api/bill-split/trips/" + tripId + "/members")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nickname\": \"Alice\"}"))
                .andExpect(status().isOk())
                .andReturn();
        Long aliceId = objectMapper.readTree(aliceResult.getResponse().getContentAsString()).get("id").asLong();

        MvcResult bobResult = mockMvc.perform(post("/api/bill-split/trips/" + tripId + "/members")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nickname\": \"Bob\"}"))
                .andExpect(status().isOk())
                .andReturn();
        Long bobId = objectMapper.readTree(bobResult.getResponse().getContentAsString()).get("id").asLong();

        // 4. Add expense (Alice pays for both)
        String expenseJson = String.format("""
            {
                "description": "Hotel",
                "totalAmount": 200.00,
                "payerId": %d,
                "equalSplit": false,
                "items": [
                    {
                        "description": "Room",
                        "price": 200.00,
                        "quantity": 1,
                        "assignations": [
                            {"memberId": %d, "quantity": 1},
                            {"memberId": %d, "quantity": 1}
                        ]
                    }
                ]
            }
            """, aliceId, aliceId, bobId);

        mockMvc.perform(post("/api/bill-split/" + tripId + "/expenses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(expenseJson))
                .andExpect(status().isOk());

        // 5. Get transactions
        mockMvc.perform(get("/api/bill-split/" + tripId + "/minimum"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());

        // 6. Get net balances
        mockMvc.perform(get("/api/bill-split/" + tripId + "/getNet"))
                .andExpect(status().isOk());

        // Verify database state
        assertThat(userRepository.count()).isEqualTo(1);
        assertThat(tripRepository.count()).isEqualTo(1);
        assertThat(memberRepository.count()).isEqualTo(2);
        assertThat(expenseRepository.count()).isEqualTo(1);
    }

    // ==================== Helper Methods ====================

    private Long createUserAndTrip(String username, String tripDescription) throws Exception {
        MvcResult userResult = mockMvc.perform(post("/api/bill-split/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\": \"" + username + "\"}"))
                .andExpect(status().isOk())
                .andReturn();

        Long userId = objectMapper.readTree(userResult.getResponse().getContentAsString())
                .get("id").asLong();

        MvcResult tripResult = mockMvc.perform(post("/api/bill-split/users/" + userId + "/trips")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"description\": \"" + tripDescription + "\", \"homeCurrency\": \"USD\", \"locationCurrency\": \"EUR\"}"))
                .andExpect(status().isOk())
                .andReturn();

        return objectMapper.readTree(tripResult.getResponse().getContentAsString())
                .get("id").asLong();
    }

    private Long createTripWithExpenses() throws Exception {
        Long tripId = createUserAndTrip("splituser", "Split Test Trip");

        // Add two members
        MvcResult aliceResult = mockMvc.perform(post("/api/bill-split/trips/" + tripId + "/members")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nickname\": \"Alice\"}"))
                .andExpect(status().isOk())
                .andReturn();
        Long aliceId = objectMapper.readTree(aliceResult.getResponse().getContentAsString()).get("id").asLong();

        MvcResult bobResult = mockMvc.perform(post("/api/bill-split/trips/" + tripId + "/members")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nickname\": \"Bob\"}"))
                .andExpect(status().isOk())
                .andReturn();
        Long bobId = objectMapper.readTree(bobResult.getResponse().getContentAsString()).get("id").asLong();

        // Add expense
        String expenseJson = String.format("""
            {
                "description": "Shared Meal",
                "totalAmount": 60.00,
                "payerId": %d,
                "equalSplit": false,
                "items": [
                    {
                        "description": "Food",
                        "price": 60.00,
                        "quantity": 1,
                        "assignations": [
                            {"memberId": %d, "quantity": 1},
                            {"memberId": %d, "quantity": 1}
                        ]
                    }
                ]
            }
            """, aliceId, aliceId, bobId);

        mockMvc.perform(post("/api/bill-split/" + tripId + "/expenses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(expenseJson))
                .andExpect(status().isOk());

        return tripId;
    }
}
