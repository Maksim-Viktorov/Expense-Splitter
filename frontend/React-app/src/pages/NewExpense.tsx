import React, { useState } from 'react';
import { useNavigate, useParams } from 'react-router-dom';
import '../styles/NewExpense.css';


const NewExpense: React.FC = () => {
  const navigate = useNavigate();
  const { tripId } = useParams();

  type ReceiptItem = {
  id: string;
  name: string;
  unit_price: number | null;
  line_total: number | null;
  };
  
  const [expenseName, setExpenseName] = useState('');
  const [splitType, setSplitType] = useState<'dutch' | 'individual'>('dutch');
  const [totalBill, setTotalBill] = useState('');
  const [whoPaid, setWhoPaid] = useState('');
  const [receipt, setReceipt] = useState<File | null>(null);
  const [parseReceipt, setParseReceipt] = useState<File | null>(null);
  const [receiptItems, setReceiptItems] = useState<ReceiptItem[]>([]);
  const [issues, setIssues] = useState<Record<string, string | null>>({});
  const [isParsing, setIsParsing] = useState(false);
  // Mock data - replace with actual trip data
  const tripMembers = ['Alice', 'Bob', 'Charlie', 'Diana'];
  const destinationCurrency = 'EUR';

  const handleReceiptUpload = (e: React.ChangeEvent<HTMLInputElement>) => {
    if (e.target.files && e.target.files[0]) {
      setReceipt(e.target.files[0]);
    }
  };

  const handleParseClick = async () => {
    if (!parseReceipt){
      return;
    }

    const file = parseReceipt;
    const data = new FormData();
    data.append("receipt", file);

    setIsParsing(true);

    try{
      const response = await fetch("http://localhost:8080/api/gemini/parse-receipt", {
        method: "POST",
        body: data,
      });

      type LineItem = {
        name: string;
        unit_price: number | null;
        line_total: number | null;
      };

      type Result = {
        expense_name?: string | null;
        total?: number | null;
        currency?: string | null;
        line_items?: LineItem[];
        items?: LineItem[];
      };

      const result: Result = await response.json();
      console.log("Backend result:", result);

      if (result.expense_name) {
        setExpenseName(result.expense_name);
      }

      const backendItems = (result.line_items ?? result.items ?? []) as LineItem[];

      console.log("Backend items:", backendItems);
      const convertedItems = [];
      for(let i = 0; i < backendItems.length; i++){
        const og = backendItems[i];
        const newItem = {
          id: `item-${i}`,
          name: og.name,
          unit_price: og.unit_price,
          line_total: og.line_total
        };

        convertedItems.push(newItem);
      }

      setReceiptItems(convertedItems);
    } catch (err: any){
    }
    setIsParsing(false);
  };

  const handleDragStart = (e: React.DragEvent<HTMLDivElement>, itemId: string) => {
    e.dataTransfer.setData("text", itemId);
  }

  const handleOnDrop = (e: React.DragEvent<HTMLDivElement>, member: string) => {
    e.preventDefault();
    const itemId = e.dataTransfer.getData("text");
    setIssues((prev) => ({
      ...prev,
      [itemId]: member,
    }));
  };



  const handleSave = () => {
    // Handle save logic here
    console.log({
      expenseName,
      splitType,
      totalBill,
      whoPaid,
      receipt,
      issues
    });
    navigate(`/trip/${tripId}`);
  };

  return (
    <div className="new-expense">
      <div className="new-expense-header">
        <h1 className="new-expense-title">Add New Expense</h1>
      </div>

      <div className="form-section">
        <div className="expense-name">
          <h4>Expense Name</h4>
          <input
            type="text"
            className="expense-name-input"
            value={expenseName}
            onChange={(e) => setExpenseName(e.target.value)}
            placeholder="Enter expense name"
          />
        </div>

        <div className="split-type">
          <h4>Split?</h4>
          <div className="split-options">
            <label className={`split-option ${splitType === 'dutch' ? 'active' : ''}`}>
              <input
                type="radio"
                value="dutch"
                checked={splitType === 'dutch'}
                onChange={(e) => setSplitType(e.target.value as 'dutch')}
              />
              <span>Dutch</span>
            </label>
            <label className={`split-option ${splitType === 'individual' ? 'active' : ''}`}>
              <input
                type="radio"
                value="individual"
                checked={splitType === 'individual'}
                onChange={(e) => setSplitType(e.target.value as 'individual')}
              />
              <span>Individual Contribution</span>
            </label>
          </div>
        </div>

        {splitType === 'dutch' && (
          <>
            <div className="total-bill">
              <h4>Total Bill</h4>
              <div className="currency-input">
                <span className="currency-prefix">{destinationCurrency}</span>
                <input
                  type="number"
                  className="bill-input"
                  value={totalBill}
                  onChange={(e) => setTotalBill(e.target.value)}
                  placeholder="0.00"
                  step="0.01"
                />
              </div>
            </div>

            <div className="who-paid">
              <h4>Who Paid</h4>
              <select
                className="who-paid-select"
                value={whoPaid}
                onChange={(e) => setWhoPaid(e.target.value)}
              >
                <option value="">Select member</option>
                {tripMembers.map((member) => (
                  <option key={member} value={member}>
                    {member}
                  </option>
                ))}
              </select>
            </div>

            <div className="receipt-upload">
              <h4>Receipt (Optional)</h4>
              <div className="file-upload">
                <input
                  type="file"
                  id="receipt"
                  accept="image/*"
                  onChange={handleReceiptUpload}
                  className="file-input"
                />
                <label htmlFor="receipt" className="file-label">
                  {receipt ? receipt.name : 'Upload receipt photo'}
                </label>
              </div>
            </div>
          </>
        )}

        {splitType == 'individual' && (
          <>
          <div className="receipt-parse">
           <h4>Upload Receipt</h4>
           <div className="file-upload">
            <input
              type="file"
              id="parse-receipt"
              accept="image/*"
              onChange={(e) => {
                if (e.target.files && e.target.files[0]){
                  setParseReceipt(e.target.files[0]);
                }
              }}
              className="file-input"
              disabled={isParsing}
            />
            <label htmlFor="parse-receipt" className="file-label">
              {parseReceipt ? parseReceipt.name : 'Upload receipt photo'}
            </label>
           </div>
           <button 
           className="parse-button"
           onClick={() => handleParseClick()}
           disabled={!parseReceipt || isParsing}
           >
            {isParsing ? "Parsing..." : "Parse Receipt"}
           </button>
           {isParsing && (
            <div className="receipt-loading">
              <div className="receipt-spinner"/>
                <span>Parsing receipt...</span>
              </div>
           )}

           {!isParsing && (
           <div className="items-container">
            <h4>Items</h4>
            <div className="item-list">
              {receiptItems.map((item) => (
                <div className="item" key={item.id} draggable onDragStart={(e) => handleDragStart(e, item.id)}>
                  <span>{item.name}</span>
                  <span>
                    {item.line_total !== null ? item.line_total : 0} {destinationCurrency}
                  </span>
                </div>
              ))}
            </div>
            <div className="drop-zones">
              {tripMembers.map((member) => (
                <div className="member-zone" key={member} onDragOver={(e) => e.preventDefault()} onDrop={(e) => handleOnDrop(e, member)}>
                  <h5>{member}</h5>
                  {receiptItems
                    .filter((item) => issues[item.id] === member)
                    .map((item) => (
                      <div key={item.id} className="member-item">  
                      <span>{item.name}</span>
                      <span>
                        {item.line_total ?? 0} {destinationCurrency}
                      </span>
                      </div>
                    ))}
                    <div className="member-total">
                      Total:&nbsp;
                      {receiptItems
                      .filter((item) => issues[item.id] === member)
                      .reduce(
                        (sum, item) => sum + (item.line_total ?? 0),
                        0
                      )}
                      {destinationCurrency}
                    </div>
                </div>
              ))}
            </div>
           </div>
           )}
          </div>
          </>
        )}

        <button className="save-button" onClick={handleSave}>
          Save Expense
        </button>
      </div>
    </div>
  );
};

export default NewExpense;