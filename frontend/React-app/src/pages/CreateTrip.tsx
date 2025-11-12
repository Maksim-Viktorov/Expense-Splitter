import '../styles/CreateTrip.css';
import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';

function CreateTrip(){

    const [name, setName] = useState("");
    const [names, setNames] = useState([] as string[]);
    const [result, setResult] = useState("");
    const [destination, setDestination] = useState("");
    const [homeCurrency, setHomeCurrency] = useState("");
    const [destinationCurrency, setDestinationCurrency] = useState("");
    const [message, setMessage] = useState("");

    const navigate = useNavigate();

    const AddName = (e: React.FormEvent) => {
        e.preventDefault();
        if(name.trim() === "") return;
        if(names.includes(name)) return;
        setNames([...names, name]);
        setName("");
    }

    const removeName = (nameRemoved: string) => {
        setNames((prev) => prev.filter((n) => n !== nameRemoved));
    }

    const removeFinish = (e: React.FormEvent) => {
        setResult("");
    }

    function handleSubmit(e: React.FormEvent) {
        e.preventDefault();
        setResult(
            "✨Trip has been submitted!✨"
        );
        setDestination("");
        setHomeCurrency("");
        setDestinationCurrency("");
        setMessage("");
        setName("");
        setNames([]);

        setTimeout(() => {
            navigate("/dashboard");
        }, 1000);
    }
    
    return(
        <div className="create-trip">
            <div className="create-trip-header">
                <h1 className="create-trip-title">Create New Trip</h1>
            </div>
            <div className="form-section">
                <form className="trip-form" onSubmit={handleSubmit}>
                    <label className="destination">
                        <h4>Destination</h4>
                        <input className="destination-input" type="text" value={destination} onChange={(e) => setDestination(e.target.value)} onClick={(e) => removeFinish(e)}/>
                    </label>
                    <br></br>
                    <label className="home-currency">
                        <h4>Home Currency</h4>
                        <select className="home-currency-menu" value={homeCurrency} onChange={(e) => setHomeCurrency(e.target.value)}>
                            <option value="select">Select</option>
                            <option value="Euro">Euro (€)</option>
                            <option value="US-Dollar">US Dollar ($)</option>
                            <option value="British-Pound">British Pound (£)</option>
                            <option value="Japanese-Yen">Japanese Yen (¥)</option>
                            <option value="Swiss-Franc">Swiss Franc (CHF)</option>
                        </select>
                    </label>
                    <br></br>
                    <label className="destination-currency">
                        <h4>Destination Currency</h4>
                        <select className="destination-currency-menu" value={destinationCurrency} onChange={(e) => setDestinationCurrency(e.target.value)}>
                            <option value="select">Select</option>
                            <option value="Euro">Euro (€)</option>
                            <option value="US-Dollar">US Dollar ($)</option>
                            <option value="British-Pound">British Pound (£)</option>
                            <option value="Japanese-Yen">Japanese Yen (¥)</option>
                            <option value="Swiss-Franc">Swiss Franc (CHF)</option>
                        </select>
                    </label>
                    <br></br>
                    <label className="add-member">
                        <h4>Add Member</h4>
                        <input 
                            className="member-input" 
                            type="text"
                            value={name}
                            onChange={(e) => setName(e.target.value)}
                            onSubmit={handleSubmit}
                        />
                        <button 
                            type="button"
                            onClick={AddName}
                            className="add-button"
                        >Add
                        </button>
                    </label>
                    <br></br>
                    <div className="added-members">
                        <h4>Members: </h4>
                        <div className="members-box">
                            {names.length === 0 ? (
                                <p>No members added</p>
                            ): (
                                <ul className="member-list">
                                    {names.map((name) => (
                                    <li
                                        key={name}
                                    >
                                        {name}
                                        <button className="remove-button" onClick={() => removeName(name)}>
                                            X
                                        </button>
                                    </li>
                                    ))}
                                </ul>
                            )}
                        </div>
                    </div>
                    <label className="message">
                        <h4>Message</h4>
                        <input className="message-input" type="text" value={message} onChange={(e) => setMessage(e.target.value)}/>
                    </label>
                    <div className="button-section">
                    <button className="submit" onSubmit={handleSubmit}>Submit</button>
                </div>
                </form>
                <div className="submit-response">
                    <h4>{result}</h4>
                </div>
            </div>
        </div>
    );
}

export default CreateTrip;