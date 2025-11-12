import { Link } from "react-router-dom";
import { UserButton, useUser } from '@clerk/clerk-react';
import "../../styles/Navbar.css";

function Navbar() {
  const { isSignedIn } = useUser();
  
  return (
    <nav className="clean-nav">
      <Link className="logo" to="/">
        Split Share
      </Link>
      <div className="nav-right">
        <Link className="nav-link" to="/dashboard">Dashboard</Link>
        {isSignedIn && (
          <div className="account-section">
            <span className="account-label">Account</span>
            <UserButton afterSignOutUrl="/" />
          </div>
        )}
      </div>
    </nav>
  );
}

export default Navbar;
