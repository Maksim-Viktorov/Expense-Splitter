import React from "react";
import './Styling/TripCard.css';

interface tripCardContent{
    destination: string;
    moneySpent: number | string;
}

const TripCard: React.FC<tripCardContent> = ({ destination, moneySpent }) => {
  return (
    <div className="trip-card">
      <div className="trip-info">
        <span className="destination">{destination}</span>
        <span className="money-spent">Money Spent: €{moneySpent}</span>
      </div>
      <div className="button-wrap">
        <button className="button">View Details</button>
      </div>
    </div>
  );
};

export default TripCard;