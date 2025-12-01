import "../styles/CreateTrip.css"
import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { useUser } from '@clerk/clerk-react';

function CreateTrip(){

    const { user } = useUser();
    const [name, setName] = useState("");
    const [names, setNames] = useState([] as string[]);
    const [result, setResult] = useState("");
    const [destination, setDestination] = useState("");
    const [homeCurrency, setHomeCurrency] = useState("");
    const [destinationCurrency, setDestinationCurrency] = useState("");
    const [message, setMessage] = useState("");
    const [error, setError] = useState("");
    const [loading, setLoading] = useState(false);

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

    async function handleSubmit(e: React.FormEvent) {
        e.preventDefault();
        setLoading(true);
        setError("");

        try {
            if (!user?.id) {
                setError("User not authenticated");
                setLoading(false);
                return;
            }

            // Get or create database user with Clerk ID
            const userResponse = await fetch('http://localhost:8080/api/bill-split/users', {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({ username: user.id }),
            });
            const dbUser = await userResponse.json();

            // Create trip
            const tripResponse = await fetch(`http://localhost:8080/api/bill-split/users/${dbUser.id}/trips`, {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({
                    dateTime: new Date().toISOString(),
                    homeCurrency: homeCurrency,
                    locationCurrency: destinationCurrency,
                    description: destination || message,
                    userId: dbUser.id,
                }),
            });
            const trip = await tripResponse.json();

            // Add members to trip
            for (const memberName of names) {
                await fetch(`http://localhost:8080/api/bill-split/trips/${trip.id}/members`, {
                    method: 'POST',
                    headers: { 'Content-Type': 'application/json' },
                    body: JSON.stringify({ nickname: memberName }),
                });
            }

            setResult("✨Trip has been submitted!✨");
            setDestination("");
            setHomeCurrency("");
            setDestinationCurrency("");
            setMessage("");
            setName("");
            setNames([]);

            setTimeout(() => {
                navigate("/dashboard");
            }, 1000);
        } catch (err) {
            console.error('Failed to create trip:', err);
            setError('Failed to create trip. Please try again.');
        } finally {
            setLoading(false);
        }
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
                    <div className="add-member">
                        <h4>Trip Members</h4>
                        <div className="member-input-container">
                            <input 
                                className="member-input" 
                                type="text"
                                placeholder="Enter member name"
                                value={name}
                                onChange={(e) => setName(e.target.value)}
                            />
                            <button 
                                type="button"
                                onClick={AddName}
                                className="add-button"
                            >+ Add
                            </button>
                        </div>
                        
                        <div className="members-display">
                            {names.length === 0 ? (
                                <p className="no-members">No members added yet</p>
                            ): (
                                <div className="member-tags">
                                    {names.map((name) => (
                                        <div key={name} className="member-tag">
                                            <span>{name}</span>
                                            <button className="remove-button" onClick={() => removeName(name)}>
                                                ×
                                            </button>
                                        </div>
                                    ))}
                                </div>
                            )}
                        </div>
                    </div>
                    <label className="message">
                        <h4>Message</h4>
                        <input className="message-input" type="text" value={message} onChange={(e) => setMessage(e.target.value)}/>
                    </label>
                    <div className="button-section">
                    <button className="submit" disabled={loading}>{loading ? "Creating..." : "Submit"}</button>
                </div>
                </form>
                <div className="submit-response">
                    <h4>{result}</h4>
                    {error && <p style={{color: 'red'}}>{error}</p>}
                </div>
            </div>
        </div>
    );
}

export default CreateTrip;