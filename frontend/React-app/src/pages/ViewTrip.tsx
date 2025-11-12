import { useNavigate, useParams } from 'react-router-dom';
import "../styles/ViewTrip.css";

interface Props {
  trip: {
    id: number;
    name: string;
    status: string;
    members: number;
    cost: number;
  };
}

function ViewTrip() {
  const navigate = useNavigate();
  const { tripId } = useParams();
  
  // Mock trip data
  const trip = {
    id: parseInt(tripId || '1'),
    name: "Paris Adventure",
    status: "Active",
    members: 4,
    cost: 605.50
  };
  // Mock data for expenses and member balances
  const expenses = [
    { id: 1, description: "Dinner at Le Bistro", amount: 120.50, paidBy: "John", date: "2024-03-15" },
    { id: 2, description: "Hotel Booking", amount: 450.00, paidBy: "Sarah", date: "2024-03-14" },
    { id: 3, description: "Taxi to Airport", amount: 35.00, paidBy: "Mike", date: "2024-03-16" },
  ];

  const memberBalances = [
    { name: "John", balance: -85.50, status: "owes" },
    { name: "Sarah", balance: 248.33, status: "owed" },
    { name: "Mike", balance: -45.17, status: "owes" },
    { name: "Lisa", balance: -117.66, status: "owes" },
  ];

  return (
    <div className="view-trip">
      <div className="trip-header">
        <div className="trip-info">
          <h1 className="trip-title">{trip.name}</h1>
          <p className="trip-meta">{trip.members} members • €{trip.cost} total spent • {trip.status}</p>
        </div>
        <button className="add-expense-btn" onClick={() => navigate(`/trip/${tripId}/new-expense`)}>Add New Expense</button>
      </div>

      <div className="expense-summary">
        <h2 className="section-title">Trip Expense Summary</h2>
        <div className="balance-grid">
          {memberBalances.map((member, index) => (
            <div key={index} className={`balance-card ${member.status}`}>
              <div className="member-name">{member.name}</div>
              <div className="balance-amount">
                {member.status === 'owed' ? '+' : ''}€{Math.abs(member.balance).toFixed(2)}
              </div>
              <div className="balance-status">
                {member.status === 'owed' ? 'is owed' : 'owes'}
              </div>
            </div>
          ))}
        </div>
      </div>

      <div className="expenses-section">
        <h2 className="section-title">Past Expenses</h2>
        <div className="expenses-list">
          {expenses.map((expense) => (
            <div key={expense.id} className="expense-card">
              <div className="expense-info">
                <h3 className="expense-name">{expense.description}</h3>
                <p className="expense-details">Paid by {expense.paidBy} • €{expense.amount.toFixed(2)}</p>
                <p className="expense-date">{expense.date}</p>
              </div>
              <div className="expense-actions">
                <button className="edit-expense-btn">Edit</button>
              </div>
            </div>
          ))}
          
          <div className="empty-state">
            <div className="empty-content">
              <h3>Add Your First Expense</h3>
              <p>Start tracking expenses for this trip</p>
              <button className="add-first-expense-btn" onClick={() => navigate(`/trip/${tripId}/new-expense`)}>Add Expense</button>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
}

export default ViewTrip;