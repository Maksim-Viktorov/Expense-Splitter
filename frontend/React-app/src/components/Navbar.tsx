import React from "react";
import { NavLink, Link } from "react-router-dom";

import "./Styling/Navbar.css";

function Navbar() {
  return (
    <nav>
      <Link className="title" to="/">
        Website
      </Link>
      <ul className="nav-list">
        <li>
          <NavLink to="/Trips">Trips</NavLink>
        </li>
        <li>
          <NavLink to="/Expenses">Expenses</NavLink>
        </li>
        <li>
          <NavLink to="/Owed">Owed</NavLink>
        </li>
      </ul>
    </nav>
  );
}

export default Navbar;
