import "../styles/TripDashboard.css";
import TripDashboard_Home from "../components/TripDashboard_Home";
import Navbar from "../components/ui/Navbar";
import ViewTrip from "./ViewTrip";

import { Route, Routes, useLocation } from "react-router-dom";

function TripDashboard() {
  //Dynamic Array placeholder
  let trips = [
    {
      id: 1,
      name: "Paris Adventure",
      status: "Active",
      members: 5,
      cost: 1250,
    },
    { id: 2, name: "Tokyo Trip", status: "Completed", members: 3, cost: 2100 },
    { id: 3, name: "Bali Getaway", status: "Active", members: 4, cost: 800 },
    { id: 4, name: "BING BANG BOOM", status: "Active", members: 100, cost: 1 },
  ];

  return (
    <>
      <Routes>
        <Route index element={<TripDashboard_Home trips={trips} />} />
        {trips.map((item) => (
          <Route
            key={item.id}
            path={`${item.id}`}
            element={<ViewTrip trip={item} />}
          />
        ))}
        <Route path="*" element={<p>Route not found</p>} />
      </Routes>
    </>
  );
}

export default TripDashboard;
