package group19.getrich.services;

import group19.getrich.models.*;
import group19.getrich.repositories.*;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import group19.getrich.dtos.*;
import group19.getrich.mappers.TripMapper;
import group19.getrich.mappers.MemberMapper;
import group19.getrich.mappers.ExpenseMapper;
import group19.getrich.mappers.ItemMapper;
import group19.getrich.mappers.AssignationMapper;
import java.util.Optional;
import java.time.LocalDateTime;
import java.util.ArrayList;

@Service
@Transactional
@RequiredArgsConstructor
public class DatabaseService {

    private final UserRepository userRepo;
    private final TripRepository tripRepo;
    private final MemberRepository memberRepo;
    private final ExpenseRepository expenseRepo;
    private final ItemRepository itemRepo;
    private final AssignationRepository assignRepo;

    private final MemberMapper memberMapper;
    private final TripMapper tripMapper;
    private final ExpenseMapper expenseMapper;
    private final ItemMapper itemMapper;
    private final AssignationMapper assignationMapper;

    @Transactional
    public void addUser(String username) {
        if (userRepo.existsByUsername(username)) {
            throw new IllegalArgumentException("Username already exists");
        }
        User user = new User();
        user.setUsername(username);
        userRepo.saveAndFlush(user);
    }

    /**
     * Creates trip for user. Accepts TripDTO (full graph allowed for creation; members inside will be created).
     * Expects TripDTO.members to contain MemberDTOs (or empty).
     */
    @Transactional
    public TripDTO createTripForUser(Long userId, TripDTO tripDto) {
        User user = userRepo.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + userId));

        Trip trip = tripMapper.toEntity(tripDto);
        trip.setUser(user);

        List<Member> members = trip.getMembers() == null ? List.of() : new ArrayList<>(trip.getMembers());
        trip.getMembers().clear();

        Trip savedTrip = tripRepo.save(trip);

        for (Member m : members) {
            m.setTrip(savedTrip);
            Member saved = memberRepo.save(m);
            savedTrip.getMembers().add(saved);
        }

        savedTrip = tripRepo.save(savedTrip);
        return tripMapper.toDTO(savedTrip);
    }

    @Transactional(readOnly = true)
    public TripDTO getTripById(Long id) {
        Trip trip = tripRepo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Trip not found: " + id));
        return tripMapper.toDTO(trip);
    }

    @Transactional(readOnly = true)
    public List<TripDTO> getTripsForUser(Long userId) {
        List<Trip> trips = tripRepo.findByUserId(userId);
        return trips.stream().map(tripMapper::toDTO).toList();
    }

    @Transactional(readOnly = true)
    public List<MemberDTO> getMembersForTrip(Long tripId) {
        Trip trip = tripRepo.findById(tripId).orElseThrow(() -> new IllegalArgumentException("Trip not found: " + tripId));
        return trip.getMembers().stream().map(memberMapper::toDTO).toList();
    }

    @Transactional
    public TripDTO updateTrip(TripDTO updatedDto) {
        Trip existing = tripRepo.findById(updatedDto.getId()).orElseThrow(() -> new IllegalArgumentException("Trip not found: " + updatedDto.getId()));

        existing.setDateTime(updatedDto.getDateTime());
        existing.setHomeCurrency(updatedDto.getHomeCurrency());
        existing.setLocationCurrency(updatedDto.getLocationCurrency());
        existing.setDescription(updatedDto.getDescription());

        Trip saved = tripRepo.save(existing);
        return tripMapper.toDTO(saved);
    }

    @Transactional
    public void deleteTrip(Long id) {
        Trip trip = tripRepo.findById(id).orElseThrow(() -> new IllegalArgumentException("Trip not found: " + id));
        tripRepo.delete(trip);
    }

    /**
     * Create expense on trip with a payer (member). Uses ExpenseDTO (items are ItemDTO).
     * Returns full ExpenseDTO (includes ItemDTOs & AssignationDTOs if any).
     */
    @Transactional
    public ExpenseDTO createExpense(Long tripId, ExpenseDTO dto) {
        Trip trip = tripRepo.findById(tripId).orElseThrow(() -> new IllegalArgumentException("Trip not found: " + tripId));
        Member payer = memberRepo.findById(dto.getPayerId()).orElseThrow(() -> new IllegalArgumentException("Payer not found: " + dto.getPayerId()));

        Expense expense = expenseMapper.toEntity(dto);
        expense.setTrip(trip);
        expense.setPayer(payer);

        expense = expenseRepo.save(expense);

        return expenseMapper.toDTO(expense);
    }

    @Transactional
    public List<AssignationDTO> addAssignations(Long expenseId, List<AssignationDTO> inputs) {
        Expense expense = expenseRepo.findById(expenseId).orElseThrow(() -> new IllegalArgumentException("Expense not found: " + expenseId));
        List<AssignationDTO> created = new ArrayList<>();

        for (AssignationDTO input : inputs) {
            Member member = memberRepo
                .findById(input.getMemberId())
                .orElseThrow(() -> new RuntimeException("Member not found"));

            Item item = itemRepo
                .findById(input.getItemId())
                .orElseThrow(() -> new RuntimeException("Item not found"));

            Assignation a = new Assignation();
            a.setMember(member);
            a.setItem(item);
            a.setQuantity(input.getQuantity());

            item.getAssignations().add(a);
            member.getAssignations().add(a);

            a = assignRepo.save(a);
            created.add(assignationMapper.toDTO(a));
        }

        return created;
    }

    @Transactional(readOnly = true)
    public ExpenseDTO getExpense(Long id) {
        Expense expense = expenseRepo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Expense not found: " + id));
        return expenseMapper.toDTO(expense);
    }

    @Transactional(readOnly = true)
    public List<ExpenseDTO> getExpensesForTrip(Long tripId) {
        List<Expense> expenses = expenseRepo.findByTripId(tripId);
        return expenses.stream().map(expenseMapper::toDTO).toList();
    }

    @Transactional
    public ExpenseDTO updateExpense(Long id, ExpenseDTO input) {
        Expense expense = expenseRepo.findById(id).orElseThrow(() -> new IllegalArgumentException("Expense not found: " + id));
        expense.setDateTime(input.getDateTime());
        expense.setTotalAmount(input.getTotalAmount());
        expense.setReceiptUrl(input.getReceiptUrl());
        expense.setEqualSplit(input.getEqualSplit());
        expense.setDescription(input.getDescription());
        expense = expenseRepo.save(expense);

        // NOTE: This implementation does NOT replace items. If you want to sync items with input.items,
        // you should add logic to create / update / delete items accordingly.
        return expenseMapper.toDTO(expense);
    }

    @Transactional
    public void deleteExpense(Long id) {
        Expense expense = expenseRepo.findById(id).orElseThrow(() -> new IllegalArgumentException("Expense not found: " + id));
        expenseRepo.delete(expense);
    }

    @Transactional(readOnly = true)
    public List<ItemDTO> getItemsForExpense(Long expenseId) {
        Expense expense = expenseRepo.findById(expenseId).orElseThrow(() -> new IllegalArgumentException("Expense not found"));
        return expense.getItems().stream().map(itemMapper::toDTO).toList();
    }

    @Transactional
    public ItemDTO addItemToExpense(Long expenseId, ItemDTO dto) {
        Expense expense = expenseRepo.findById(expenseId)
                .orElseThrow(() -> new IllegalArgumentException("Expense not found"));

        Item item = new Item();
        item.setExpense(expense);
        item.setDescription(dto.getDescription());
        item.setPrice(dto.getPrice());
        item.setQuantity(dto.getQuantity());

        expense.getItems().add(item);
        item = itemRepo.save(item);

        return itemMapper.toDTO(item);
    }

    @Transactional
    public ItemDTO updateItem(Long itemId, ItemDTO dto) {
        Item item = itemRepo.findById(itemId).orElseThrow(() -> new IllegalArgumentException("Item not found"));
        item.setDescription(dto.getDescription());
        item.setPrice(dto.getPrice());
        item.setQuantity(dto.getQuantity());
        item = itemRepo.save(item);
        return itemMapper.toDTO(item);
    }

    @Transactional
    public void deleteItem(Long itemId) {
        Item item = itemRepo.findById(itemId).orElseThrow(() -> new IllegalArgumentException("Item not found"));
        itemRepo.delete(item);
    }

    @Transactional(readOnly = true)
    public List<AssignationDTO> getAssignationsForExpense(Long expenseId) {
        List<Assignation> assigns = assignRepo.findByItemExpenseId(expenseId);
        return assigns.stream().map(assignationMapper::toDTO).toList();
    }

    @Transactional(readOnly = true)
    public List<AssignationDTO> getAssignationsForMember(Long expenseId, String nickname) {
        Expense expense = expenseRepo.findById(expenseId)
                .orElseThrow(() -> new IllegalArgumentException("Expense not found"));

        Member member = memberRepo
                .findByTripIdAndNickname(expense.getTrip().getId(), nickname)
                .orElseThrow(() -> new IllegalArgumentException("Member not found"));

        List<Assignation> assigns = assignRepo.findByItemExpenseIdAndMemberId(expenseId, member.getId());
        return assigns.stream().map(assignationMapper::toDTO).toList();
    }

    @Transactional
    public AssignationDTO updateAssignation(AssignationDTO dto) {
        Assignation assign = assignRepo.findById(dto.getId()).orElseThrow(() -> new IllegalArgumentException("Assignation not found"));

        assign.setQuantity(dto.getQuantity());

        if (dto.getMemberId() != null) {
            Member newMember = memberRepo
                    .findById(dto.getMemberId())
                    .orElseThrow(() -> new RuntimeException("Member not found"));
            assign.setMember(newMember);
        }

        if (dto.getItemId() != null) {
            Item newItem = itemRepo
                    .findById(dto.getItemId())
                    .orElseThrow(() -> new RuntimeException("Item not found"));
            assign.setItem(newItem);
        }

        assign = assignRepo.save(assign);
        return assignationMapper.toDTO(assign);
    }

    @Transactional
    public void deleteAssignation(Long assignationId) {
        assignRepo.deleteById(assignationId);
    }

    @Transactional
    public MemberDTO addMemberToTrip(Long tripId, MemberDTO memberDto) {
        Trip trip = tripRepo.findById(tripId)
                .orElseThrow(() -> new IllegalArgumentException("Trip not found"));

        Member member = memberMapper.toEntity(memberDto);
        member.setTrip(trip);
        Member saved = memberRepo.save(member);

        trip.getMembers().add(saved);
        tripRepo.save(trip);

        return memberMapper.toDTO(saved);
    }

    @Transactional
    public void removeMemberFromTrip(Long tripId, Long memberId) {
        Member member = memberRepo.findById(memberId)
                .orElseThrow(() -> new IllegalArgumentException("Member not found"));

        if (!member.getTrip().getId().equals(tripId)) {
            throw new RuntimeException("Member does not belong to this trip");
        }

        memberRepo.delete(member); // cascade assignations
    }
}
