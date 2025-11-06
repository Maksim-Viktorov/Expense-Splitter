import ListGroups from "./components/ListGroups";
import Alert from "./components/Alert";
import Navbar from "./components/Navbar";

import Page1 from "./components/Pages/Page1";
import Page2 from "./components/Pages/Page2";
import Page3 from "./components/Pages/Page3";
import Home from "./components/Pages/Home";

import React from "react";
import { useState } from "react";

import { Route, Routes } from "react-router-dom";

function App() {
  //<li><hr className="dropdown-divider"></li>
  let items = ["New York", "London", "Paris", "Dublin"];
  const handleSelectItem = (item: string) => {
    console.log(item);
  };

  const [pageIndex, setPageIndex] = useState(-1);

  return (
    <>
      <Navbar />
      <Routes>
        <Route path="/" element={<Home />} />
        <Route path="/Page1" element={<Page1 />} />
        <Route path="/Page2" element={<Page2 />} />
        <Route path="/Page3" element={<Page3 />} />
      </Routes>
    </>
  );
  /*    <ListGroup
        items={items}
        heading="Cities"
        onSelectItem={handleSelectItem}
      />

      <Alert />*/
}

export default App;
