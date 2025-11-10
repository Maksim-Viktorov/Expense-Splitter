import './TripDashboard.css';
import TripCard from '../../TripCard';
import { useNavigate } from 'react-router-dom';

function TripDashboard() {
  const nav = useNavigate();
  const scrollToSection = (sectionId: string) => {
   document.getElementById(sectionId)?.scrollIntoView({ behavior: "smooth" });
};
  return (
    <div className="trip-dashboard">
      <div className="title-container">
        <h1 className="title-heading">
          Trips
        </h1>
      </div>
      <div className="trips-container">
        <TripCard destination="Bali" moneySpent="120"/>
        <TripCard destination="Paris" moneySpent="500"/>
        <TripCard destination="Dublin" moneySpent="40"/>
        <TripCard destination="New York" moneySpent="205"/>
      </div>
    </div>
  );
}

export default TripDashboard;