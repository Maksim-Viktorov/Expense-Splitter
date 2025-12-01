import "../styles/TripDashboard.css";
import TripDashboard_Home from "../components/TripDashboard_Home";
import Navbar from "../components/ui/Navbar";
import ViewTrip from "./ViewTrip";

import { Route, Routes, useLocation } from "react-router-dom";
import { useUser } from "@clerk/clerk-react";
import { useState, useEffect } from "react";


const convertTripDTOToDisplay = (tripDTO: any) => {
  let totalCost = 0;
  for (const expense of tripDTO.expenses || []) {
    totalCost += expense.totalAmount || 0;
  }
  
  return {
    id: tripDTO.id,
    name: tripDTO.description,
    status: "Active", 
    members: tripDTO.members?.length || 0,
    cost: totalCost,
  };
};

function TripDashboard() {
  const { user } = useUser();
  const [trips, setTrips] = useState<any[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  // Fetch trips for the logged-in user
  useEffect(() => {
    const fetchTrips = async () => {
      if (!user?.id) return;

      try {
        setLoading(true);
        // First, get the database user ID by their Clerk ID
        const userResponse = await fetch('http://localhost:8080/api/bill-split/users', {
          method: 'POST',
          headers: { 'Content-Type': 'application/json' },
          body: JSON.stringify({ username: user.id }),
        });
        const dbUser = await userResponse.json();

        //fetch user trips
        const tripsResponse = await fetch(
          `http://localhost:8080/api/bill-split/users/${dbUser.id}/trips`,
          { method: 'GET' }
        );
        const tripsData = await tripsResponse.json();
        const convertedTrips = tripsData.map((tripDTO: any) => convertTripDTOToDisplay(tripDTO));
        setTrips(convertedTrips || []);
        setError(null);
      } catch (err) {
        console.error('Failed to fetch trips:', err);
        setError('Failed to load trips');
        setTrips([]);
      } finally {
        setLoading(false);
      }
    };

    fetchTrips();
  }, [user?.id]);

  if (loading) {
    return <div className="loading">Loading trips...</div>;
  }

  if (error) {
    return <div className="error">{error}</div>;
  }

  return (
    <>
      <Routes>
        <Route index element={<TripDashboard_Home trips={trips} />} />
        <Route path=":tripId" element={<ViewTrip />} />
        <Route path="*" element={<p>Route not found</p>} />
      </Routes>
    </>
  );
}

export default TripDashboard;
