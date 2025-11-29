package group19.getrich.Services;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

import group19.getrich.Models.Expense;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class TempExpenseService {       // Expense is not in database yet, so we use temporary storage

    private final DatabaseService dbService;

    // Temporary in-memory storage
    private final Map<Long, List<Expense>> expenses = new HashMap<>();
    private long expenseIdCounter = 0;

    public long createSession() {   //create new session
        expenseIdCounter++;
        expenses.put(expenseIdCounter, new ArrayList<>());
        return expenseIdCounter;
    }

    public long createSession(Long custom){ // alternative create session with custom id
        if(expenses.containsKey(custom)){
            throw new IllegalArgumentException("Session ID already exists.");
        }
        expenses.put(custom, new ArrayList<>());
        return custom;
    }

    public boolean sessionExists(Long sessionId) {
        return expenses.containsKey(sessionId);
    }

    // Add expense to a session
    public void addExpense(Long sessionId, Expense expense) {
        expenses.computeIfAbsent(sessionId, k -> new ArrayList<>()).add(expense);
    }

    // Get all expenses for a session
    public List<Expense> getExpenses(Long sessionId) {
        return expenses.getOrDefault(sessionId, new ArrayList<>());
    }
}

