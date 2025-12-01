import Navbar from "./components/ui/Navbar";
import Home from "./pages/Home";
import TripDashboard from "./pages/TripDashboard";
import CreateTrip from "./pages/CreateTrip";
import NewExpense from "./pages/NewExpense";
import ViewTrip from "./pages/ViewTrip";
import SettleTrip from "./pages/SettleTrip";

import { SignedIn, SignedOut, RedirectToSignIn } from "@clerk/clerk-react";
import { Route, Routes, useLocation } from "react-router-dom";

function App() {
  const location = useLocation();
  const isHomePage = location.pathname === "/";

  return (
    <>
      {!isHomePage && <Navbar />}
      <Routes>
        <Route path="/" element={<Home />} />
        <Route path="/dashboard/*" element={
          <>
            <SignedIn>
              <TripDashboard />
            </SignedIn>
            <SignedOut>
              <RedirectToSignIn />
            </SignedOut>
          </>
        } />
        <Route path="/create-trip" element={
          <>
            <SignedIn>
              <CreateTrip />
            </SignedIn>
            <SignedOut>
              <RedirectToSignIn />
            </SignedOut>
          </>
        } />
        <Route path="/trip/:tripId" element={
          <>
            <SignedIn>
              <ViewTrip />
            </SignedIn>
            <SignedOut>
              <RedirectToSignIn />
            </SignedOut>
          </>
        } />
        <Route path="/trip/:tripId/new-expense" element={
          <>
            <SignedIn>
              <NewExpense />
            </SignedIn>
            <SignedOut>
              <RedirectToSignIn />
            </SignedOut>
          </>
        } />
        <Route path="/trip/:tripId/settle" element={
          <>
            <SignedIn>
              <SettleTrip />
            </SignedIn>
            <SignedOut>
              <RedirectToSignIn />
            </SignedOut>
          </>
        } />
      </Routes>
    </>
  );
}

export default App;
