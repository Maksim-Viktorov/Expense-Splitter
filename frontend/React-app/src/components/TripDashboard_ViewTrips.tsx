import "../styles/TripDashboard.css";
import { Link, NavLink } from "react-router-dom";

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
  return (
    <>
      <div className="trips-section">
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
                  <p className="trip-details">€{item.cost} total</p>
                </div>
              </div>
              <NavLink className="view-trip-btn" to={`${item.id}`}>
                View Details
              </NavLink>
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
