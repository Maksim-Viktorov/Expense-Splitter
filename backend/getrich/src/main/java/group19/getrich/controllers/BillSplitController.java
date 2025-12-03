package group19.getrich.controllers;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import group19.getrich.models.*;
import group19.getrich.repositories.ExpenseRepository;
import group19.getrich.repositories.TripRepository;
import group19.getrich.repositories.MemberRepository;
import group19.getrich.repositories.UserRepository;
import group19.getrich.repositories.ItemRepository;
import group19.getrich.services.BillSplitService;
import group19.getrich.mappers.ExpenseMapper;
import group19.getrich.mappers.ItemMapper;
import group19.getrich.mappers.AssignationMapper;
import group19.getrich.dtos.ExpenseDTO;
import group19.getrich.dtos.ItemDTO;
import group19.getrich.dtos.AssignationDTO;
import group19.getrich.mappers.TripMapper;
import group19.getrich.mappers.MemberMapper;
import group19.getrich.dtos.TripDTO;
import group19.getrich.dtos.MemberDTO;

@RestController
@RequestMapping("/api/bill-split")
public class BillSplitController {

    private final BillSplitService billSplitService;
    private final TripRepository tripRepository;
    private final ExpenseRepository expenseRepository;
    private final MemberRepository memberRepository;
    private final UserRepository userRepository;
    private final ItemRepository itemRepository;
    private final TripMapper tripMapper;
    private final MemberMapper memberMapper;
    private final ExpenseMapper expenseMapper;
    private final ItemMapper itemMapper;
    private final AssignationMapper assignationMapper;

    public BillSplitController(BillSplitService billSplitService,
                               TripRepository tripRepository,
                               ExpenseRepository expenseRepository,
                               MemberRepository memberRepository,
                               UserRepository userRepository,
                               ItemRepository itemRepository,
                               ExpenseMapper expenseMapper,
                               ItemMapper itemMapper,
                               AssignationMapper assignationMapper,
                               TripMapper tripMapper,
                               MemberMapper memberMapper) {
        this.billSplitService = billSplitService;
        this.tripRepository = tripRepository;
        this.expenseRepository = expenseRepository;
        this.memberRepository = memberRepository;
        this.userRepository = userRepository;
        this.itemRepository = itemRepository;
        this.expenseMapper = expenseMapper;
        this.itemMapper = itemMapper;
        this.assignationMapper = assignationMapper;
        this.tripMapper = tripMapper;
        this.memberMapper = memberMapper;
    }

    // Create a new user (or return existing)
    @PostMapping("/users")
    public ResponseEntity<?> createUser(@RequestBody Map<String, String> body) {
        String username = body.get("username");
        if (username == null || username.isBlank()) {
            return ResponseEntity.badRequest().body("username required");
        }
        
        // First try to find existing user
        Optional<User> existing = userRepository.findByUsername(username);
        if (existing.isPresent()) {
            User user = existing.get();
            return ResponseEntity.ok(Map.of("id", user.getId(), "username", user.getUsername()));
        }
        
        // Try to create new user, handle race condition with duplicate key
        try {
            User u = new User();
            u.setUsername(username);
            User saved = userRepository.save(u);
            return ResponseEntity.ok(Map.of("id", saved.getId(), "username", saved.getUsername()));
        } catch (org.springframework.dao.DataIntegrityViolationException e) {
            // Another request created the user, fetch and return it
            Optional<User> created = userRepository.findByUsername(username);
            if (created.isPresent()) {
                User user = created.get();
                return ResponseEntity.ok(Map.of("id", user.getId(), "username", user.getUsername()));
            }
            return ResponseEntity.internalServerError().body("Failed to create user");
        }
    }

    @GetMapping("/users/{userId}/trips")    //get trips for a user
    public ResponseEntity<?> getTripsForUser(@PathVariable Long userId) {
        Optional<User> userOpt = userRepository.findById(userId);
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            List<Trip> trips = user.getTrips();
            List<TripDTO> tripDTOs = trips.stream()
                .map(trip -> tripMapper.toDTO(trip))
                .collect(Collectors.toList());
            return ResponseEntity.ok(tripDTOs);
        } else {
            return ResponseEntity.badRequest().body("User not found");
        }
    }

    @GetMapping("/{tripId}")        //get  a trip
    public ResponseEntity<?> getTripById(@PathVariable Long tripId) {
        Optional<Trip> tripOpt = tripRepository.findById(tripId);
        if (tripOpt.isPresent()) {
            Trip trip = tripOpt.get();
            TripDTO tripDTO = tripMapper.toDTO(trip);
            return ResponseEntity.ok(tripDTO);
        } else {
            return ResponseEntity.badRequest().body("Trip not found");
        }
    }

    @GetMapping("/{tripId}/members")        //get members for a trip
    public ResponseEntity<?> getMembersForTrip(@PathVariable Long tripId) {
        Optional<Trip> tripOpt = tripRepository.findById(tripId);
        if (tripOpt.isPresent()) {
            Trip trip = tripOpt.get();
            List<Member> members = trip.getMembers();
            List<MemberDTO> memberDTOs = members.stream()
                .map(member -> memberMapper.toDTO(member))
                .collect(Collectors.toList());
            return ResponseEntity.ok(memberDTOs);
        } else {
            return ResponseEntity.badRequest().body("Trip not found");
        }
    }


    // Add an expense to a trip 
    @PostMapping("/{tripId}/expenses")
    public ResponseEntity<?> addExpenseToTrip(
            @PathVariable Long tripId,
            @RequestBody ExpenseDTO expenseDTO) 
    {
        Optional<Trip> tripOpt = tripRepository.findById(tripId);
        if (tripOpt.isEmpty()) {
            return ResponseEntity.badRequest().body("Trip not found");
        }

        Trip trip = tripOpt.get();
        Expense expense = expenseMapper.toEntity(expenseDTO);

        // resolve payer if provided
        if (expenseDTO.getPayerId() != null) {
            var payerOpt = memberRepository.findById(expenseDTO.getPayerId());
            if (payerOpt.isEmpty()) return ResponseEntity.badRequest().body("Payer not found");
            expense.setPayer(payerOpt.get());
        }

        expense.setTrip(trip);

        // Map and set items + resolve assignation member references
        List<Item> items = expenseDTO.getItems().stream()
            .map(itemDTO -> {
                Item item = itemMapper.toEntity(itemDTO);
                item.setExpense(expense);

                List<Assignation> assignations = itemDTO.getAssignations().stream()
                    .map(aDTO -> {
                        Assignation a = assignationMapper.toEntity(aDTO);
                        if (aDTO.getMemberId() != null) {
                            var memberOpt = memberRepository.findById(aDTO.getMemberId());
                            if (memberOpt.isEmpty()) {
                                // signal later by using a null marker; controller will short-circuit before save
                                a.setMember(null);
                            } else {
                                a.setMember(memberOpt.get());
                            }
                        } else {
                            a.setMember(null);
                        }
                        a.setItem(item);
                        return a;
                    })
                    .collect(Collectors.toList());
                item.setAssignations(assignations);

                return item;
            })
            .collect(Collectors.toList());

        // Validate that all assignation members were found
        for (Item it : items) {
            for (Assignation a : it.getAssignations()) {
                if (a.getMember() == null) {
                    return ResponseEntity.badRequest().body("Assignation member not found");
                }
            }
        }

        expense.setItems(items);

        Expense saved = expenseRepository.save(expense);
        ExpenseDTO savedDTO = expenseMapper.toDTO(saved);
        return ResponseEntity.ok(savedDTO);
    }

    @PostMapping("/expenses/{expenseId}")   //weird workaround for PUT not working, currently just delete and add new
    public ResponseEntity<?> updateExpense(
            @PathVariable Long expenseId,
            @RequestBody ExpenseDTO expenseDTO)
    {
        Optional<Expense> expenseOpt = expenseRepository.findById(expenseId);
        if (expenseOpt.isEmpty()) {
            return ResponseEntity.badRequest().body("Expense not found");
        }

        Expense oldExpense = expenseOpt.get();
        Long tripId = oldExpense.getTrip().getId();
        
        // Delete the old expense, cascade will delete items and assignations
        expenseRepository.delete(oldExpense);

        // Create new expense with updated data
        Expense expense = expenseMapper.toEntity(expenseDTO);
        expense.setTrip(tripRepository.findById(tripId).get());
        
        // Resolve payer
        if (expenseDTO.getPayerId() != null) {
            var payerOpt = memberRepository.findById(expenseDTO.getPayerId());
            if (payerOpt.isEmpty()) {
                return ResponseEntity.badRequest().body("Payer not found");
            }
            expense.setPayer(payerOpt.get());
        }

        // Map and set items + resolve assignation member references
        List<Item> items = expenseDTO.getItems().stream()
            .map(itemDTO -> {
                Item item = itemMapper.toEntity(itemDTO);
                item.setExpense(expense);

                List<Assignation> assignations = itemDTO.getAssignations().stream()
                    .map(aDTO -> {
                        Assignation a = assignationMapper.toEntity(aDTO);
                        if (aDTO.getMemberId() != null) {
                            var memberOpt = memberRepository.findById(aDTO.getMemberId());
                            if (memberOpt.isEmpty()) {
                                a.setMember(null);
                            } else {
                                a.setMember(memberOpt.get());
                            }
                        } else {
                            a.setMember(null);
                        }
                        a.setItem(item);
                        return a;
                    })
                    .collect(Collectors.toList());
                item.setAssignations(assignations);
                return item;
            })
            .collect(Collectors.toList());

        // Validate that all assignation members were found
        for (Item it : items) {
            for (Assignation a : it.getAssignations()) {
                if (a.getMember() == null) {
                    return ResponseEntity.badRequest().body("Assignation member not found");
                }
            }
        }

        expense.setItems(items);
        Expense saved = expenseRepository.save(expense);
        ExpenseDTO savedDTO = expenseMapper.toDTO(saved);
        return ResponseEntity.ok(savedDTO);
    }


    // Add a trip for a user
    @PostMapping("/users/{userId}/trips")
    public ResponseEntity<?> addTripForUser(@PathVariable Long userId, @RequestBody TripDTO tripDTO) {
            Optional<User> thisUser = userRepository.findById(userId);
            Trip trip = tripMapper.toEntity(tripDTO);
            if(thisUser.isPresent()){
                trip.setUser(thisUser.get());
                Trip saved = tripRepository.save(trip);
                return ResponseEntity.ok(tripMapper.toDTO(saved));
            } else {
                return ResponseEntity.badRequest().body("User not found");
            }
    }

    // Add a member to a trip
    @PostMapping("/trips/{tripId}/members")
    public ResponseEntity<?> addMemberToTrip(@PathVariable Long tripId, @RequestBody MemberDTO memberDTO) {
        Optional<Trip> tripOpt = tripRepository.findById(tripId);
        if (tripOpt.isPresent()) {
            Trip trip = tripOpt.get();
            Member member = memberMapper.toEntity(memberDTO);

            trip.getMembers().add(member);
            member.setTrip(trip);

            Member saved = memberRepository.save(member);
            MemberDTO savedDTO = memberMapper.toDTO(saved);
            return ResponseEntity.ok(savedDTO);
        } else {
            return ResponseEntity.badRequest().body("Trip not found");
        }
    }

    // Get all expenses for a trip (return DTOs)
    @GetMapping("/{tripId}/expenses")
    public ResponseEntity<?> getExpenses(@PathVariable Long tripId) {
        Optional<Trip> tripOpt = tripRepository.findById(tripId);
        if (tripOpt.isPresent()) {
            Trip trip = tripOpt.get();
            List<Expense> expenses = trip.getExpenses();
            List<ExpenseDTO> expenseDTOs = new ArrayList<>();
            for (Expense expense : expenses) {
                ExpenseDTO expenseDTO = expenseMapper.toDTO(expense);
                expenseDTOs.add(expenseDTO);
            }
            return ResponseEntity.ok(expenseDTOs);
        } else {
            return ResponseEntity.badRequest().body("Trip not found");
        }
    }

    // Get minimized transactions for a trip
    @GetMapping("/{tripId}/minimum")
    public ResponseEntity<?> splitBillMinimum(@PathVariable Long tripId) {
        Optional<Trip> tripOpt = tripRepository.findById(tripId);
        if (tripOpt.isPresent()) {
            Trip trip = tripOpt.get();
            List<Transaction> transactions = billSplitService.splitBillMinimum(trip);
            return ResponseEntity.ok(transactions);
        } else {
            return ResponseEntity.badRequest().body("Trip not found");
        }
    }

    // Get one-to-one transactions for a trip
    @GetMapping("/{tripId}/one-to-one")
    public ResponseEntity<?> splitBillOneToOne(@PathVariable Long tripId) {
        Optional<Trip> tripOpt = tripRepository.findById(tripId);
        if (tripOpt.isPresent()) {
            Trip trip = tripOpt.get();
            List<Transaction> transactions = billSplitService.splitBillOneToOne(trip);
            return ResponseEntity.ok(transactions);
        } else {
            return ResponseEntity.badRequest().body("Trip not found");
        }
    }

    // Get net balances for a trip (map of member nickname -> balance)
    @GetMapping("/{tripId}/getNet")
    public ResponseEntity<?> getNetBalances(@PathVariable Long tripId) {
        Optional<Trip> tripOpt = tripRepository.findById(tripId);
        if (tripOpt.isPresent()) {
            Trip trip = tripOpt.get();
            Map<Member, BigDecimal> netBalances = billSplitService.getNetBalance(trip);
            
            // Convert to nickname -> balance map
            Map<String, Double> nicknameBalances = netBalances.entrySet().stream()
                .collect(Collectors.toMap(
                    e -> e.getKey().getNickname(),
                    e -> e.getValue().doubleValue()
                ));
            
            return ResponseEntity.ok(nicknameBalances);
        } else {
            return ResponseEntity.badRequest().body("Trip not found");
        }
    }

    @DeleteMapping("/deleteTrip/{tripId}")
    public ResponseEntity<?> deleteTrip(@PathVariable Long tripId) {
        try {
            Optional<Trip> tripOpt = tripRepository.findById(tripId);
            if (tripOpt.isPresent()) {            
                tripRepository.deleteById(tripId);
                return ResponseEntity.ok().build();
            } else {
                return ResponseEntity.badRequest().body("Trip not found");
            }
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body("Error deleting trip: " + e.getMessage());
        }
    }

    @DeleteMapping("/deleteExpense/{expenseId}")
    public ResponseEntity<?> deleteExpense(@PathVariable Long expenseId) {
        Optional<Expense> expenseOpt = expenseRepository.findById(expenseId);
        if (expenseOpt.isPresent()) {
            expenseRepository.deleteById(expenseId);
            return ResponseEntity.ok().build();
        } else {
            return ResponseEntity.badRequest().body("Expense not found");
        }
    }
}