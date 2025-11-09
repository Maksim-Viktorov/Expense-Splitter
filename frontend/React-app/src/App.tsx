//Components
import ListGroups from "./components/ListGroups";
import Navbar from "./components/Navbar";

//Pages
import Trips from "./components/Pages/MainPages/Trips";
import Expenses from "./components/Pages/MainPages/Expenses";
import Owed from "./components/Pages/MainPages/Owed";
import Login from "./components/Pages/SubPages/Login";
import Sign_up from "./components/Pages/SubPages/Sign_up";
import Log_out from "./components/Pages/SubPages/Log_out";
import Home from "./components/Pages/MainPages/Home";
import TripDashboard from "./components/Pages/MainPages/TripDashboard";

//Imports
import React from "react";
import { useState } from "react";

import { Route, Routes, useLocation } from "react-router-dom";

function App() {
  const location = useLocation();
  const isHomePage = location.pathname === '/';

  return (
    <>
      {!isHomePage && <Navbar />}
      <Routes>
        <Route path="/" element={<Home />} />
        <Route path="/dashboard" element={<TripDashboard />} />
        <Route path="/Trips" element={<Trips />} />
        <Route path="/Expenses" element={<Expenses />} />
        <Route path="/Owed" element={<Owed />} />
        <Route path="/Login" element={<Login />} />
        <Route path="/Sign_up" element={<Sign_up />} />
        <Route path="/Log_out" element={<Log_out />} />
      </Routes>


    </>
  );
  /*    <ListGroup
        items={items}
        heading="Cities"
        onSelectItem={handleSelectItem}
      />*/
}

export default App;
