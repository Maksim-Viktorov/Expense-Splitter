import './TripDashboard.css';
import { useNavigate } from 'react-router-dom';

function TripDashboard() {
  const navigate = useNavigate();
  
  return (
    <div className="trip-dashboard">
      <div className="dashboard-header">
        <h1 className="dashboard-title">Your Trips</h1>
        <p className="dashboard-subtitle">Manage your group expenses and settlements</p>
        <button className="create-trip-btn">Create New Trip</button>
      </div>
      
      <div className="trips-section">
        <div className="trips-grid">
          <div className="trip-card">
            <div className="trip-header">
              <div className="trip-left">
                <h3 className="trip-name">Paris Adventure</h3>
                <p className="trip-status">Active</p>
              </div>
              <div className="trip-right">
                <p className="trip-details">5 members</p>
                <p className="trip-details">€1,250 total</p>
              </div>
            </div>
            <button className="view-trip-btn">View Details</button>
          </div>
          
          <div className="trip-card">
            <div className="trip-header">
              <div className="trip-left">
                <h3 className="trip-name">Tokyo Trip</h3>
                <p className="trip-status completed">Completed</p>
              </div>
              <div className="trip-right">
                <p className="trip-details">3 members</p>
                <p className="trip-details">€2,100 total</p>
              </div>
            </div>
            <button className="view-trip-btn">View Details</button>
          </div>
          
          <div className="trip-card">
            <div className="trip-header">
              <div className="trip-left">
                <h3 className="trip-name">Bali Getaway</h3>
                <p className="trip-status">Active</p>
              </div>
              <div className="trip-right">
                <p className="trip-details">4 members</p>
                <p className="trip-details">€850 total</p>
              </div>
            </div>
            <button className="view-trip-btn">View Details</button>
          </div>
          
          <div className="empty-state">
            <div className="empty-content">
              <h3>Start Your Next Trip</h3>
              <p>Create a new trip to begin splitting expenses with friends</p>
              <button className="create-first-trip-btn">Create Trip</button>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
}

export default TripDashboard;