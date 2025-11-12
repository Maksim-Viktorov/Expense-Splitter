import "../styles/TripDashboard.css";
import TripDashboard_ViewTrips from "../components/TripDashboard_ViewTrips";

interface Props {
  trips: {
    id: number;
    name: string;
    status: string;
    members: number;
    cost: number;
  }[];
}

function TripDashboard_Home(props: Props) {
  return (
    <>
      <div className="trip-dashboard">
        <div className="dashboard-header">
          <h1 className="dashboard-title">Your Trips</h1>
          <p className="dashboard-subtitle">
            Manage your group expenses and settlements
          </p>
          <button className="create-trip-btn">Create New Trip</button>
        </div>

        <TripDashboard_ViewTrips trips={props.trips} />

        <div className="empty-state">
          <div className="empty-content">
            <h3>Start Your Next Trip</h3>
            <p>Create a new trip to begin splitting expenses with friends</p>
            <button className="create-first-trip-btn">Create Trip</button>
          </div>
        </div>
      </div>
    </>
  );
}

export default TripDashboard_Home;
