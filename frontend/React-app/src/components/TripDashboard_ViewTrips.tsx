import "../styles/TripDashboard.css";
import { Link, NavLink } from "react-router-dom";
import { useState } from "react";
import { API_BASE } from '../config';

interface Props {
  trips: {
    id: number;
    name: string;
    status: string;
    members: number;
    cost: number;
  }[];
  navigate: (path: string) => void;
}

function TripDashboard_ViewTrips(props: Props) {
  const [deleting, setDeleting] = useState<number | null>(null);
  const [error, setError] = useState<string | null>(null);

  const handleDeleteTrip = async (tripId: number) => {
    if (!window.confirm("Are you sure you want to delete this trip?")) {
      return;
    }

    try {
      setDeleting(tripId);
      setError(null);

      const response = await fetch(`${API_BASE}/api/bill-split/deleteTrip/${tripId}`, {
        method: 'DELETE',
        headers: { 'Content-Type': 'application/json' },
      });

      if (!response.ok) {
        throw new Error('Failed to delete trip');
      }

      // Refresh the page to show updated trips
      window.location.reload();
    } catch (err) {
      console.error('Failed to delete trip:', err);
      setError('Failed to delete trip');
    } finally {
      setDeleting(null);
    }
  };

  return (
    <>
      <div className="trips-section">
        {error && <div style={{color: 'red', padding: '10px'}}>{error}</div>}
        <div className="trips-grid">
          {props.trips.map((item) => (
            <div key={item.id} className="trip-card">
              <div className="trip-header">
                <div className="trip-left">
                  <h3 className="trip-name">{item.name}</h3>
                  <p className="trip-status">{item.status}</p>
                </div>
                <div className="trip-right">
                  <p className="trip-details">{item.members} members</p>
                  <p className="trip-details">€{item.cost.toFixed(2)} total</p>
                </div>
              </div>
              <div style={{ display: 'flex', gap: '10px', justifyContent: 'space-between', alignItems: 'center' }}>
                <NavLink className="view-trip-btn" to={`${item.id}`}>
                  View Details
                </NavLink>
                <button 
                  className="delete-trip-btn" 
                  onClick={() => handleDeleteTrip(item.id)}
                  disabled={deleting === item.id}
                  style={{
                    padding: '6px 12px',
                    backgroundColor: '#dc3545',
                    color: 'white',
                    border: 'none',
                    borderRadius: '4px',
                    cursor: deleting === item.id ? 'not-allowed' : 'pointer',
                    whiteSpace: 'nowrap',
                    fontSize: '0.9em',
                  }}
                >
                  {deleting === item.id ? 'Deleting...' : 'Delete'}
                </button>
              </div>
            </div>
          ))}
          
          <div className="empty-state">
            <div className="empty-content">
              <h3>Start Your Next Trip</h3>
              <p>Create a new trip to begin splitting expenses with friends</p>
              <button className="create-first-trip-btn" onClick={() => props.navigate('/create-trip')}>Create Trip</button>
            </div>
          </div>
        </div>
      </div>
    </>
  );
}

export default TripDashboard_ViewTrips;
