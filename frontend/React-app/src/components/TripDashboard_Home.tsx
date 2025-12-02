import "../styles/TripDashboard.css";
import TripDashboard_ViewTrips from "../components/TripDashboard_ViewTrips";
import { useNavigate } from "react-router-dom";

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
  const navigate = useNavigate();

  return (
    <>
      <div className="trip-dashboard">
        <div className="dashboard-header">
          <h1 className="dashboard-title">Your Trips</h1>
          <p className="dashboard-subtitle">
            Manage your group expenses and settlements
          </p>
          <button
            data-testid="create-new-trip-btn"
            className="create-trip-btn"
            onClick={() => navigate("/create-trip")}
          >
            Create New Trip
          </button>
        </div>

        <TripDashboard_ViewTrips trips={props.trips} navigate={navigate} />
      </div>
    </>
  );
}

export default TripDashboard_Home;
