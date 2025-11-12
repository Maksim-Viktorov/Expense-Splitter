import "../styles/ViewTrip.css";

import { Link, NavLink } from "react-router-dom";

interface Props {
  trip: {
    id: number;
    name: string;
    status: string;
    members: number;
    cost: number;
  };
}

function ViewTrip(props: Props) {
  return (
    <>
      <div className="ViewTrip-Basic">
        <h1 className="ViewTrip-Title">{props.trip.name}</h1>
        <div className="ViewTrip-Expense">
          <NavLink className="ViewTrip-btn" to="AddExpense">
            {" "}
            Add Expense{" "}
          </NavLink>
          <NavLink className="ViewTrip-btn" to="Edit Expense">
            {" "}
            Edit Expense{" "}
          </NavLink>
        </div>
        <div className="ViewTrip-Breakdown">
          <h2 className="ViewTrip-BreakdownTitle">Cost Breakdown</h2>
          <div className="ViewTrip-BreakdownInfo">
            <p className="ViewTrip-InfoText">Person 1: Value</p>
            <p className="ViewTrip-InfoText">Person 2: Value</p>
          </div>
          <div className="ViewTrip-BreakdownInfo">
            <p className="ViewTrip-InfoText">Person 3: Value</p>
            <p className="ViewTrip-InfoText">Person 4: Value</p>
          </div>
          <div className="ViewTrip-BreakdownInfo">
            <p className="ViewTrip-InfoText">Person 5: Value</p>
            <p className="ViewTrip-InfoText">Person 6: Value</p>
          </div>
        </div>
      </div>
    </>
  );
}

export default ViewTrip;
