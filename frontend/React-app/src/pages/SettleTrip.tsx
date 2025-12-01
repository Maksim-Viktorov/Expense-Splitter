import { useNavigate, useParams } from 'react-router-dom';
import { useState, useEffect } from 'react';
import "../styles/SettleTrip.css";

interface Transaction {
  fromAccount: string;
  toAccount: string;
  amount: number;
}

interface Trip {
  id: number;
  description: string;
  locationCurrency: string;
}

const getCurrencySymbol = (currencyCode: string): string => {
  const symbols: {[key: string]: string} = {
    'Euro': '€',
    'US-DollarD': '$',
    'British-Pound': '£',
    'Japanese-Yen': '¥',
    'Swiss-Franc': 'CHF',
  };
  return symbols[currencyCode] || currencyCode;
};

function SettleTrip() {
  const navigate = useNavigate();
  const { tripId } = useParams();
  
  const [trip, setTrip] = useState<Trip | null>(null);
  const [transactions, setTransactions] = useState<Transaction[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    const fetchSettlementData = async () => {
      if (!tripId) return;

      try {
        setLoading(true);

        // Fetch trip details
        const tripResponse = await fetch(`http://localhost:8080/api/bill-split/${tripId}`);
        const tripData = await tripResponse.json();
        setTrip(tripData);

        // Fetch minimum transactions
        const transactionsResponse = await fetch(`http://localhost:8080/api/bill-split/${tripId}/minimum`);
        const transactionsData = await transactionsResponse.json();
        setTransactions(transactionsData);
      } catch (err) {
        console.error('Failed to fetch settlement data:', err);
        setError('Failed to load settlement information');
      } finally {
        setLoading(false);
      }
    };

    fetchSettlementData();
  }, [tripId]);

  if (loading) {
    return <div className="settle-trip-loading">Loading settlement information...</div>;
  }

  if (error) {
    return <div className="settle-trip-error">{error}</div>;
  }

  return (
    <div className="settle-trip">
      <div className="settle-header">
        <div>
          <h1 className="settle-title">Settle Up</h1>
          <p className="settle-meta">{trip?.description}</p>
        </div>
        <button className="back-btn" onClick={() => navigate(`/trip/${tripId}`)}>
          Back to Trip
        </button>
      </div>

      <div className="settle-content">
        {transactions.length === 0 ? (
          <div className="empty-state">
            <div className="empty-content">
              <h3>All Settled!</h3>
              <p>Everyone is even. No transactions needed.</p>
            </div>
          </div>
        ) : (
          <div className="transactions-container">
            <h2 className="transactions-title">Required Transactions</h2>
            <p className="transactions-subtitle">Follow these transfers to settle all debts</p>
            
            <div className="transactions-list">
              {transactions.map((transaction, index) => (
                <div key={index} className="transaction-card">
                  <div className="transaction-from">
                    <span className="from-label">From</span>
                    <span className="member-name">{transaction.fromAccount}</span>
                  </div>
                  
                  <div className="transaction-arrow">
                    <svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor">
                      <polyline points="5 12 19 12"></polyline>
                      <polyline points="12 5 19 12 12 19"></polyline>
                    </svg>
                  </div>
                  
                  <div className="transaction-amount">
                    <span className="amount-value">
                      {getCurrencySymbol(trip?.locationCurrency || 'EUR')}{transaction.amount.toFixed(2)}
                    </span>
                  </div>
                  
                  <div className="transaction-arrow">
                    <svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor">
                      <polyline points="5 12 19 12"></polyline>
                      <polyline points="12 5 19 12 12 19"></polyline>
                    </svg>
                  </div>
                  
                  <div className="transaction-to">
                    <span className="to-label">To</span>
                    <span className="member-name">{transaction.toAccount}</span>
                  </div>
                </div>
              ))}
            </div>
          </div>
        )}
      </div>
    </div>
  );
}

export default SettleTrip;
