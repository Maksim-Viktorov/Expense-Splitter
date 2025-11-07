import React from "react";

import "./Styling/Settings_Nav.css";

function Settings_Nav() {
  return (
    <>
      <div className="btn-group dropup settings-nav">
        <button
          className="btn btn-secondary dropdown-toggle"
          type="button"
          data-bs-toggle="dropdown"
          aria-expanded="false"
        >
          Settings
        </button>
        <ul className="dropdown-menu">
          <li>
            <a className="dropdown-item" href="/Login">
              Login
            </a>
          </li>
          <li>
            <a className="dropdown-item" href="/Sign_up">
              Sign up
            </a>
          </li>
          <li>
            <a className="dropdown-item" href="/Log_out">
              Log out
            </a>
          </li>
        </ul>
      </div>
    </>
  );
}

export default Settings_Nav;
