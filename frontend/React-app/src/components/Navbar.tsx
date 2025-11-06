import React from "react";
import { NavLink, Link } from "react-router-dom";

import "./Navbar.css";

function Navbar() {
  return (
    <nav>
      <Link className="title" to="/">
        Website
      </Link>
      <ul className="nav-list">
        <li>
          <NavLink to="/Page1">Placeholder 1</NavLink>
        </li>
        <li>
          <NavLink to="/Page2">Placeholder 2</NavLink>
        </li>
        <li>
          <NavLink to="/Page3">Placeholder 3</NavLink>
        </li>
      </ul>
    </nav>
  );
}

export default Navbar;
