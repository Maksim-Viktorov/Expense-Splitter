import { useNavigate, useParams } from 'react-router-dom';
import { useState, useEffect } from 'react';
import "../styles/SettleTrip.css";
import { API_BASE } from '../config';

interface Transaction {
  fromAccount: string;
  toAccount: string;
  amount: number;
}

interface Trip {
  id: number;
  description: string;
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

function SettleTrip() {
  const navigate = useNavigate();
  const { tripId } = useParams();
  
  const [trip, setTrip] = useState<Trip | null>(null);
  const [transactions, setTransactions] = useState<Transaction[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [mode, setMode] = useState<'minimum' | 'one-to-one'>('minimum');

  useEffect(() => {
    const fetchSettlementData = async () => {
      if (!tripId) return;

      try {
        setLoading(true);

        // Fetch trip details
        const tripResponse = await fetch(`${API_BASE}/api/bill-split/${tripId}`);
        const tripData = await tripResponse.json();
        setTrip(tripData);

        // Fetch transactions based on mode
        const endpoint = mode === 'minimum' 
          ? `${API_BASE}/api/bill-split/${tripId}/minimum`
          : `${API_BASE}/api/bill-split/${tripId}/one-to-one`;
        
        const transactionsResponse = await fetch(endpoint);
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
  }, [tripId, mode]);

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
        <div className="header-controls">
          <div className="mode-buttons">
            <button 
              className={`mode-btn ${mode === 'minimum' ? 'active' : ''}`}
              onClick={() => setMode('minimum')}
            >
              Minimum Transactions
            </button>
            <button 
              className={`mode-btn ${mode === 'one-to-one' ? 'active' : ''}`}
              onClick={() => setMode('one-to-one')}
            >
              One-to-One
            </button>
          </div>
          <button className="back-btn" onClick={() => navigate(`/trip/${tripId}`)}>
            Back to Trip
          </button>
        </div>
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
                      {getCurrencySymbol(trip?.homeCurrency || 'EUR')}{transaction.amount.toFixed(2)}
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
