import { useNavigate, useParams } from 'react-router-dom';
import { useState, useEffect } from 'react';
import "../styles/ViewTrip.css";

interface Assignation {
  id: number;
  memberId: number;
  itemId: number;
  quantity: number;
}

interface Item {
  id: number;
  description: string;
  price: number;
  quantity: number;
  assignations: Assignation[];
}

interface Expense {
  id: number;
  description: string;
  totalAmount: number;
  dateTime: string;
  payerId?: number;
  items?: Item[];
}

interface Member {
  id: number;
  nickname: string;
}

interface Trip {
  id: number;
  description: string;
  members: Member[];
  expenses: any[];
  homeCurrency: string;
  locationCurrency: string;
}

const getCurrencySymbol = (currencyCode: string): string => {
  const symbols: {[key: string]: string} = {
    'EUR': '€',
    'USD': '$',
    'GBP': '£',
    'JPY': '¥',
    'CHF': 'CHF',
  };
  return symbols[currencyCode] || currencyCode;
};

function ViewTrip() {
  const navigate = useNavigate();
  const { tripId } = useParams();
  
  const [trip, setTrip] = useState<Trip | null>(null);
  const [expenses, setExpenses] = useState<Expense[]>([]);
  const [memberBalances, setMemberBalances] = useState<{[key: string]: number}>({});
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [deleting, setDeleting] = useState<number | null>(null);

  // Helper function to get member nickname by ID
  const getMemberNickname = (memberId: number): string => {
    const member = trip?.members.find(m => m.id === memberId);
    return member?.nickname || 'Unknown';
  };

  // Helper to get unique payee names from expense items
  const getPayeeNames = (expense: Expense): string => {
    if (!expense.items || expense.items.length === 0) return '';
    
    const memberIds = new Set<number>();
    expense.items.forEach(item => {
      item.assignations?.forEach(assignation => {
        memberIds.add(assignation.memberId);
      });
    });
    
    return Array.from(memberIds).map(id => getMemberNickname(id)).join(', ');
  };

  const handleDeleteExpense = async (expenseId: number) => {
    if (!window.confirm('Are you sure you want to delete this expense?')) {
      return;
    }

    try {
      setDeleting(expenseId);
      const response = await fetch(`http://localhost:8080/api/bill-split/deleteExpense/${expenseId}`, {
        method: 'DELETE',
      });

      if (!response.ok) {
        throw new Error('Failed to delete expense');
      }

      // Remove from local state
      setExpenses(prev => prev.filter(e => e.id !== expenseId));
      
      // Refresh balances
      const balancesResponse = await fetch(`http://localhost:8080/api/bill-split/${tripId}/getNet`);
      const balancesData = await balancesResponse.json();
      setMemberBalances(balancesData);
    } catch (err) {
      console.error('Failed to delete expense:', err);
      setError('Failed to delete expense');
    } finally {
      setDeleting(null);
    }
  };

  useEffect(() => {
    const fetchTripData = async () => {
      if (!tripId) return;

      try {
        setLoading(true);

        // Fetch trip details
        const tripResponse = await fetch(`http://localhost:8080/api/bill-split/${tripId}`);
        const tripData = await tripResponse.json();
        setTrip(tripData);

        // Fetch expenses
        const expensesResponse = await fetch(`http://localhost:8080/api/bill-split/${tripId}/expenses`);
        const expensesData = await expensesResponse.json();
        setExpenses(expensesData);

        // Fetch member balances
        const balancesResponse = await fetch(`http://localhost:8080/api/bill-split/${tripId}/getNet`);
        const balancesData = await balancesResponse.json();
        setMemberBalances(balancesData);
      } catch (err) {
        console.error('Failed to fetch trip data:', err);
        setError('Failed to load trip data');
      } finally {
        setLoading(false);
      }
    };

    fetchTripData();
  }, [tripId]);

  return (
    <div className="view-trip">
      {loading && <div style={{padding: '20px', textAlign: 'center'}}>Loading trip data...</div>}
      {error && <div style={{padding: '20px', color: 'red'}}>{error}</div>}

      {!loading && trip && (
        <>
          <div className="trip-header">
            <div className="trip-info">
              <h1 className="trip-title">{trip.description}</h1>
              <p className="trip-meta">{trip.members.length} members • {trip.homeCurrency} • {expenses.length} expenses</p>
            </div>
            <div className="header-buttons">
              <button className="add-expense-btn" onClick={() => navigate(`/trip/${tripId}/new-expense`)}>Add New Expense</button>
              <button className="settle-btn" onClick={() => navigate(`/trip/${tripId}/settle`)}>Settle Up</button>
            </div>
          </div>

          <div className="expense-summary">
            <h2 className="section-title">Trip Expense Summary</h2>
            <div className="balance-grid">
              {Object.entries(memberBalances).map(([name, balance]) => (
                <div key={name} className={`balance-card ${balance > 0 ? 'owed' : 'owes'}`}>
                  <div className="member-name">{name}</div>
                  <div className="balance-amount">
                    {balance > 0 ? '+' : ''}{getCurrencySymbol(trip.homeCurrency)}{Math.abs(balance).toFixed(2)}
                  </div>
                  <div className="balance-status">
                    {balance > 0 ? 'is owed' : 'owes'}
                  </div>
                </div>
              ))}
            </div>
          </div>

          <div className="expenses-section">
            <h2 className="section-title">Past Expenses</h2>
            <div className="expenses-list">
              {expenses.length > 0 ? (
                expenses.map((expense) => {
                  const payeeNames = getPayeeNames(expense);
                  return (
                    <div key={expense.id} className="expense-card">
                      <div className="expense-info">
                        <h3 className="expense-name">{expense.description}</h3>
                        <p className="expense-details">{getCurrencySymbol(trip.homeCurrency)}{expense.totalAmount.toFixed(2)}</p>
                        <p className="expense-date">{new Date(expense.dateTime).toLocaleDateString()}</p>
                        {expense.payerId && (
                          <p className="expense-payer">
                            <strong>Payer:</strong> {getMemberNickname(expense.payerId)}
                          </p>
                        )}
                        {payeeNames && (
                          <p className="expense-payees">
                            <strong>Payees:</strong> {payeeNames}
                          </p>
                        )}
                      </div>
                      <div className="expense-actions">
                        <button 
                          className="edit-expense-btn"
                          onClick={() => navigate(`/trip/${tripId}/new-expense?expenseId=${expense.id}`)}
                        >
                          Edit
                        </button>
                        <button 
                          className="delete-expense-btn"
                          onClick={() => handleDeleteExpense(expense.id)}
                          disabled={deleting === expense.id}
                        >
                          {deleting === expense.id ? 'Deleting...' : 'Delete'}
                        </button>
                      </div>
                    </div>
                  );
                })
              ) : (
                <div className="empty-state">
                  <div className="empty-content">
                    <h3>Add Your First Expense</h3>
                    <p>Start tracking expenses for this trip</p>
                    <button className="add-first-expense-btn" onClick={() => navigate(`/trip/${tripId}/new-expense`)}>Add Expense</button>
                  </div>
                </div>
              )}
            </div>
          </div>
        </>
      )}
    </div>
  );
}

export default ViewTrip;