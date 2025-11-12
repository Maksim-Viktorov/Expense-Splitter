function CreateTrip(){

    return(
        <div className="create-trip">
            <div className="create-trip-header">
                <h1 className="create-trip-title">Create New Trip</h1>
            </div>

            <div className="form-section">
                <form className="trip-form">
                    <label>Destination
                        <input type="text"/>
                    </label>
                    <label>Home Currency
                        <select name="home-currency">
                            <option value="Euro">Euro (€)</option>
                            <option value="US-Dollar">US Dollar ($)</option>
                            <option value="British-Pound">British Pound (£)</option>
                            <option value="Japanese-Yen">Japaense Yen (¥)</option>
                            <option value="Swiss-Franc">Swiss Franc (CHF)</option>
                        </select>
                    </label>
                    <label>Destination Currency
                        <select name="destination-currency">
                            <option value="Euro">Euro (€)</option>
                            <option value="US-Dollar">US Dollar ($)</option>
                            <option value="British-Pound">British Pound (£)</option>
                            <option value="Japanese-Yen">Japaense Yen (¥)</option>
                            <option value="Swiss-Franc">Swiss Franc (CHF)</option>
                        </select>
                    </label>
                    <label>Add Member
                        <input type="text"/>
                    </label>
                    <label>Message
                        <input type="text"/>
                    </label>
                </form>

                <div className="button-section">
                    <button className="submit">Submit Form</button>
                </div>
            </div>
        </div>
    );
}

export default CreateTrip;