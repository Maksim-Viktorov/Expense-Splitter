import type { MouseEvent } from "react";
import { useState } from "react";

import React from "react";
import "./test.css";

interface ListGroupProps {
  items: string[];
  heading: string;

  onSelectItem: (item: string) => void;
}

function ListGroups({ items, heading, onSelectItem }: ListGroupProps) {
  //    [Value        , Updater for program]
  const [selectedIndex, setSelectedIndex] = useState(-1);
  //const[name,setName] = useState('');

  //let selectedIndex = 0;

  const message = items.length == 0 ? <p>No item found</p> : null;

  //Event Handeler
  //const handleClick = (event: MouseEvent) => console.log(event);

  return (
    <>
      <h1>{heading}</h1>
      {message}
      <ul className="list-group">
        {items.map((item, index) => (
          <li
            className={
              selectedIndex == index
                ? "list-group-item active"
                : "list-group-item"
            }
            key={item}
            onClick={() => {
              setSelectedIndex(index);
              onSelectItem(item);
            }}
          >
            {item}
          </li>
        ))}
      </ul>
    </>
  );
}

/*function handleClick(index)
{
    (event: MouseEvent) => console.log(event)
    selectedIndex = index;
}*/

export default ListGroups;
