import React, { useState, useEffect } from 'react';
import { useNavigate, useParams, useSearchParams } from 'react-router-dom';
import '../styles/NewExpense.css';

interface Member {
  id: number;
  nickname: string;
}


const NewExpense: React.FC = () => {
  const navigate = useNavigate();
  const { tripId } = useParams();
  const [searchParams] = useSearchParams();
  const expenseId = searchParams.get('expenseId');
  const isEditMode = !!expenseId;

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
  const [tripMembers, setTripMembers] = useState<Member[]>([]);
  const [selectedMembers, setSelectedMembers] = useState<{[key: number]: boolean}>({});
  const [homeCurrency, setHomeCurrency] = useState('EUR');
  const [selectedCurrency, setSelectedCurrency] = useState('');
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [saving, setSaving] = useState(false);

  // Fetch trip data and members on mount
  useEffect(() => {
    const fetchTripData = async () => {
      if (!tripId) return;
      
      try {
        setLoading(true);
        
        // Fetch trip details
        const tripResponse = await fetch(`http://localhost:8080/api/bill-split/${tripId}`);
        const trip = await tripResponse.json();
        setHomeCurrency(trip.homeCurrency || 'EUR');
        setSelectedCurrency(trip.locationCurrency || 'EUR'); // Default to destination currency
        
        // Fetch members
        const membersResponse = await fetch(`http://localhost:8080/api/bill-split/${tripId}/members`);
        const members = await membersResponse.json();
        setTripMembers(members);
        
        // If editing, fetch the expense details
        if (isEditMode && expenseId) {
          try {
            const expensesResponse = await fetch(`http://localhost:8080/api/bill-split/${tripId}/expenses`);
            const expenses = await expensesResponse.json();
            const expense = expenses.find((e: any) => e.id === parseInt(expenseId));
            
            if (expense) {
              setExpenseName(expense.description);
              setTotalBill(expense.totalAmount.toString());
              if (expense.payer?.id) {
                setWhoPaid(expense.payer.id.toString());
              }
              
              const selectedMemberIds: {[key: number]: boolean} = {};
              if (expense.items && expense.items.length > 0) {
                expense.items.forEach((item: any) => {
                  item.assignations?.forEach((assignation: any) => {
                    if (assignation.member) {
                      selectedMemberIds[assignation.member.id] = true;
                    }
                  });
                });
              }
              setSelectedMembers(selectedMemberIds);
            }
          } catch (err) {
            console.warn('Could not fetch expense for editing:', err);
          }
        } else {
          const initialSelected: {[key: number]: boolean} = {};
          members.forEach((m: Member) => {
            initialSelected[m.id] = true;
          });
          setSelectedMembers(initialSelected);
        }
      } catch (err) {
        console.error('Failed to fetch trip data:', err);
        setError('Failed to load trip data');
      } finally {
        setLoading(false);
      }
    };
    
    fetchTripData();
  }, [tripId, isEditMode, expenseId]);
  const [parseReceipt, setParseReceipt] = useState<File | null>(null);
  const [receiptItems, setReceiptItems] = useState<ReceiptItem[]>([]);
  const [itemAssignments, setItemAssignments] = useState<Record<string, number | null>>({});
  const [isParsing, setIsParsing] = useState(false);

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

      // Set total bill from parsed receipt
      if (result.total) {
        setTotalBill(result.total.toString());
      }

      // Set currency if detected
      if (result.currency) {
        setSelectedCurrency(result.currency);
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

  // Auto-scroll when dragging near screen edges
  const handleDrag = (e: React.DragEvent<HTMLDivElement>) => {
    const scrollThreshold = 100; // pixels from edge to start scrolling
    const scrollSpeed = 15;
    
    if (e.clientY > window.innerHeight - scrollThreshold) {
      // Near bottom - scroll down
      window.scrollBy(0, scrollSpeed);
    } else if (e.clientY < scrollThreshold) {
      // Near top - scroll up
      window.scrollBy(0, -scrollSpeed);
    }
  };

  const handleDragStart = (e: React.DragEvent<HTMLDivElement>, itemId: string) => {
    e.dataTransfer.setData("text", itemId);
  }

  const handleOnDrop = (e: React.DragEvent<HTMLDivElement>, memberId: number) => {
    e.preventDefault();
    const itemId = e.dataTransfer.getData("text");
    setItemAssignments((prev) => ({
      ...prev,
      [itemId]: memberId,
    }));
  };



  const toggleMemberSelection = (memberId: number) => {
    setSelectedMembers(prev => ({
      ...prev,
      [memberId]: !prev[memberId],
    }));
  };

  const handleSave = async () => {
    if (!tripId || !expenseName || !whoPaid || !totalBill) {
      setError('Please fill in all required fields');
      return;
    }

    // Validate based on split type
    if (splitType === 'dutch') {
      const selectedMemberIds = Object.keys(selectedMembers).filter(id => selectedMembers[parseInt(id)]);
      if (selectedMemberIds.length === 0) {
        setError('Please select at least one member to split with');
        return;
      }
    } else if (splitType === 'individual') {
      const assignedItems = Object.values(itemAssignments).filter(id => id !== null);
      if (assignedItems.length === 0) {
        setError('Please assign at least one item to a member');
        return;
      }
    }

    try {
      setSaving(true);
      setError('');

      let finalAmount = parseFloat(totalBill);
      let conversionRate = 1;

      // Convert to home currency if different currency selected
      if (selectedCurrency !== homeCurrency) {
        try {
          const rateResponse = await fetch(
            `http://localhost:8080/api/exchange-rate/${selectedCurrency}/${homeCurrency}`
          );
          if (rateResponse.ok) {
            conversionRate = await rateResponse.json();
            finalAmount = parseFloat(totalBill) * conversionRate;
          } else {
            throw new Error('Failed to get exchange rate');
          }
        } catch (convErr) {
          console.error('Currency conversion error:', convErr);
          setError('Failed to convert currency. Please try again.');
          setSaving(false);
          return;
        }
      }

      let expensePayload;

      if (splitType === 'individual' && receiptItems.length > 0) {
        // Individual split based on parsed receipt items
        const items = receiptItems
          .filter(item => itemAssignments[item.id] !== null && itemAssignments[item.id] !== undefined)
          .map(item => {
            const price = (item.line_total || item.unit_price || 0) * conversionRate;
            const memberId = itemAssignments[item.id]!;
            return {
              price: price,
              quantity: 1,
              assignations: [{
                memberId: memberId,
                quantity: 1,
              }],
            };
          });

        expensePayload = {
          payerId: parseInt(whoPaid),
          totalAmount: finalAmount,
          description: expenseName,
          dateTime: new Date().toISOString(),
          receiptUrl: receipt ? `receipt-${Date.now()}` : null,
          equalSplit: false,
          items: items,
        };
      } else {
        // Dutch (equal) split
        const selectedMemberIds = Object.keys(selectedMembers).filter(id => selectedMembers[parseInt(id)]);
        const itemsPerPerson = finalAmount / selectedMemberIds.length;

        expensePayload = {
          payerId: parseInt(whoPaid),
          totalAmount: finalAmount,
          description: expenseName,
          dateTime: new Date().toISOString(),
          receiptUrl: receipt ? `receipt-${Date.now()}` : null,
          equalSplit: true,
          items: [
            {
              price: itemsPerPerson,
              quantity: selectedMemberIds.length,
              assignations: selectedMemberIds.map(memberId => ({
                memberId: parseInt(memberId),
                quantity: 1,
              })),
            },
          ],
        };
      }

      const response = await fetch(
        isEditMode && expenseId 
          ? `http://localhost:8080/api/bill-split/expenses/${expenseId}`
          : `http://localhost:8080/api/bill-split/${tripId}/expenses`,
        {
          method: 'POST',
          headers: { 'Content-Type': 'application/json' },
          body: JSON.stringify(expensePayload),
        }
      );

      if (!response.ok) {
        throw new Error('Failed to save expense');
      }

      navigate(`/trip/${tripId}`);
    } catch (err) {
      console.error('Failed to save expense:', err);
      setError('Failed to save expense. Please try again.');
    } finally {
      setSaving(false);
    }
  };

  return (
    <div className="new-expense">
      <div className="new-expense-header">
        <h1 className="new-expense-title">{isEditMode ? 'Edit Expense' : 'Add New Expense'}</h1>
      </div>

      {loading && <div style={{padding: '20px', textAlign: 'center'}}>Loading trip data...</div>}
      {error && <div style={{padding: '20px', color: 'red'}}>{error}</div>}

      {!loading && (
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
                <span>Dutch (Equal Split)</span>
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

          <div className="total-bill">
            <h4>Total Bill</h4>
            <div className="total-bill-row">
              <select 
                className="currency-select"
                value={selectedCurrency}
                onChange={(e) => setSelectedCurrency(e.target.value)}
              >
                <option value="EUR">EUR</option>
                <option value="USD">USD</option>
                <option value="GBP">GBP</option>
                <option value="JPY">JPY</option>
                <option value="CHF">CHF</option>
              </select>
              <div className="currency-input">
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
            {selectedCurrency !== homeCurrency && (
              <p className="conversion-note">
                Will be converted to {homeCurrency} on save
              </p>
            )}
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
                <option key={member.id} value={member.id}>
                  {member.nickname}
                </option>
              ))}
            </select>
          </div>

          {splitType === 'dutch' && (
            <>
              <div className="members-split">
                <h4>Split between:</h4>
                <div className="members-grid">
                  {tripMembers.map((member) => (
                    <label 
                      key={member.id} 
                      className={`member-checkbox ${selectedMembers[member.id] ? 'selected' : ''}`}
                    >
                      <input
                        type="checkbox"
                        checked={selectedMembers[member.id] || false}
                        onChange={() => toggleMemberSelection(member.id)}
                      />
                      <span>{member.nickname}</span>
                    </label>
                  ))}
                </div>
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

          {splitType === 'individual' && (
            <div className="receipt-parse">
              <h4>Upload Receipt to Parse</h4>
              <div className="file-upload">
                <input
                  type="file"
                  id="parse-receipt"
                  accept="image/*"
                  onChange={(e) => {
                    if (e.target.files && e.target.files[0]) {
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
                onClick={handleParseClick}
                disabled={!parseReceipt || isParsing}
              >
                {isParsing ? 'Parsing...' : 'Parse Receipt'}
              </button>

              {isParsing && (
                <div className="receipt-loading">
                  <div className="receipt-spinner" />
                  <span>Parsing receipt...</span>
                </div>
              )}

              {!isParsing && receiptItems.length > 0 && (
                <div className="items-container">
                  <h4>Drag items to assign to members</h4>
                  <div className="item-list">
                    {receiptItems.map((item) => (
                      <div
                        className="item"
                        key={item.id}
                        draggable
                        onDragStart={(e) => handleDragStart(e, item.id)}
                        onDrag={handleDrag}
                      >
                        <span>{item.name}</span>
                        <span>
                          {item.line_total !== null ? item.line_total : 0} {selectedCurrency}
                        </span>
                      </div>
                    ))}
                  </div>
                  <div className="drop-zones">
                    {tripMembers.map((member) => (
                      <div
                        className="member-zone"
                        key={member.id}
                        onDragOver={(e) => e.preventDefault()}
                        onDrop={(e) => handleOnDrop(e, member.id)}
                      >
                        <h5>{member.nickname}</h5>
                        {receiptItems
                          .filter((item) => itemAssignments[item.id] === member.id)
                          .map((item) => (
                            <div key={item.id} className="member-item">
                              <span>{item.name}</span>
                              <span>
                                {item.line_total ?? 0} {selectedCurrency}
                              </span>
                            </div>
                          ))}
                        <div className="member-total">
                          Total:&nbsp;
                          {receiptItems
                            .filter((item) => itemAssignments[item.id] === member.id)
                            .reduce((sum, item) => sum + (item.line_total ?? 0), 0)
                            .toFixed(2)}
                          &nbsp;{selectedCurrency}
                        </div>
                      </div>
                    ))}
                  </div>
                </div>
              )}
            </div>
          )}

          <button 
            className="save-button" 
            onClick={handleSave}
            disabled={saving}
          >
            {saving ? 'Saving...' : 'Save Expense'}
          </button>
        </div>
      )}
    </div>
  );
};

export default NewExpense;