import Navbar from "./components/ui/Navbar";
import Home from "./pages/Home";
import TripDashboard from "./pages/TripDashboard";
import { SignedIn, SignedOut, RedirectToSignIn } from '@clerk/clerk-react';
import { Route, Routes, useLocation } from "react-router-dom";

function App() {
  const location = useLocation();
  const isHomePage = location.pathname === '/';

  return (
    <>
      {!isHomePage && <Navbar />}
      <Routes>
        <Route path="/" element={<Home />} />
        <Route path="/dashboard" element={
          <>
            <SignedIn>
              <TripDashboard />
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