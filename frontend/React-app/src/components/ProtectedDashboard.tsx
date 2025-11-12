import TripDashboard from "../pages/TripDashboard";

import { SignedIn, SignedOut, RedirectToSignIn } from "@clerk/clerk-react";
import { Route, Routes, useLocation } from "react-router-dom";

function ProtectedDashboard() {
  return (
    <>
      <SignedIn>
        <TripDashboard />
      </SignedIn>
      <SignedOut>
        <RedirectToSignIn />
      </SignedOut>
    </>
  );
}

export default ProtectedDashboard;
