//Components
import ListGroups from "./components/ListGroups";
import Navbar from "./components/Navbar";
import Settings_Nav from "./components/Settings_Nav";

//Pages
import Trips from "./components/Pages/MainPages/Trips";
import Expenses from "./components/Pages/MainPages/Expenses";
import Owed from "./components/Pages/MainPages/Owed";
import Login from "./components/Pages/SubPages/Login";
import Sign_up from "./components/Pages/SubPages/Sign_up";
import Log_out from "./components/Pages/SubPages/Log_out";
import Home from "./components/Pages/MainPages/Home";

//Imports
import React from "react";
import { useState } from "react";

import { Route, Routes } from "react-router-dom";

function App() {
  /*let items = ["New York", "London", "Paris", "Dublin"];
  const handleSelectItem = (item: string) => {
    console.log(item);
  };*/

  return (
    <>
      <Navbar />
      <Routes>
        <Route path="/" element={<Home />} />
        <Route path="/Trips" element={<Trips />} />
        <Route path="/Expenses" element={<Expenses />} />
        <Route path="/Owed" element={<Owed />} />
        <Route path="/Login" element={<Login />} />
        <Route path="/Sign_up" element={<Sign_up />} />
        <Route path="/Log_out" element={<Log_out />} />
      </Routes>

      <Settings_Nav />
    </>
  );
  /*    <ListGroup
        items={items}
        heading="Cities"
        onSelectItem={handleSelectItem}
      />*/
}

export default App;
