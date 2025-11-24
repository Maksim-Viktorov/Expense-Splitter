import React, { useState } from 'react';
import { useNavigate, useParams } from 'react-router-dom';
import '../styles/NewExpense.css';

const NewExpense: React.FC = () => {
  const navigate = useNavigate();
  const { tripId } = useParams();
  
  const [expenseName, setExpenseName] = useState('');
  const [splitType, setSplitType] = useState<'dutch' | 'individual'>('dutch');
  const [totalBill, setTotalBill] = useState('');
  const [whoPaid, setWhoPaid] = useState('');
  const [receipt, setReceipt] = useState<File | null>(null);
  const [parseReceipt, setParseReceipt] = useState<File | null>(null);
  


  // Mock data - replace with actual trip data
  const tripMembers = ['Alice', 'Bob', 'Charlie', 'Diana'];
  const destinationCurrency = 'EUR';

  const handleReceiptUpload = (e: React.ChangeEvent<HTMLInputElement>) => {
    if (e.target.files && e.target.files[0]) {
      setReceipt(e.target.files[0]);
    }
  };

  const handleParseReceipt = async (e: React.ChangeEvent<HTMLInputElement>) => {
    if (!e.target.files || !e.target.files[0]){
      return;
    }

    const receipt = e.target.files[0];
    setParseReceipt(receipt);

    const data = new FormData();
    data.append("receipt", receipt);

    try{
      const response = await fetch("/api/gemini/parse-receipt", {
        method: "POST",
        body: data,
      });

      const result = await response.json();
    } catch (err: any){
    }
  };



  const handleSave = () => {
    // Handle save logic here
    console.log({
      expenseName,
      splitType,
      totalBill,
      whoPaid,
      receipt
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
              id="receipt"
              accept="image/*"
              onChange={handleParseReceipt}
              className="file-input"
            />
           </div>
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