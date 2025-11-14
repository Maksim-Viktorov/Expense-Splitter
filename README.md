# csu33012-2526-project19

# Project Proposal

[BillSettlement]

## Group Members

* Chuan Zhao
* Mairead O'Dwyer
* Oliver Mitchell
* Alfred Folashade 
* Maksim Viktorov
* Siddhi Srivastav
  
## Main Idea:
Our project is a Bill Settlement App designed to help travelers split expenses efficiently during trips. Users create trip groups with home currency, location currency, and member nicknames. When adding expenses, users upload receipt photos which are parsed by Gemini AI into item blocks. Members drag items they purchased into their personal "pot" for processing. The app supports both "Dutch" (equal split) and "Individual Contribution" expense splitting, automatically calculating who owes whom at trip's end.

## User Stories:

* As a traveler, I want to create a new trip with home currency, location currency, and member nicknames, so that I can manage group expenses.
* As a group member, I want to upload receipt photos when adding expenses, so that items can be automatically parsed.
* As a user, I want to drag receipt items into my personal pot, so that I only pay for what I purchased.
* As a group member, I want to choose between "Dutch" or "Individual Contribution" splitting, so that expenses are divided appropriately.
* As a user, I want to specify who paid for each expense, so that the settlement algorithm can calculate final balances.
* As a traveler, I want automatic currency conversion to home currency, so that final settlements are in familiar terms.

## Navigation Structure:

* Sign Up/Login - User authentication via Clerk
* Home Page - Display user's trips
  * Create New Trip - Set home currency, location currency, member nicknames
* Trip View - Show trip details and expenses incurred by each member thus far
  * Add New Expense - Choose Dutch/Individual splitting
* Receipt Processing - Upload photo, Gemini parses items
* Item Allocation - Drag items to personal pots
* Settlement View - Final calculations of who owes whom

```mermaid
graph TD
    Login[Login] --> HomePage[Home Page]
    HomePage --> CreateTrip[Create New Trip]
    HomePage --> TripView[Trip View]
    TripView --> AddExpense[Add New Expense]
    AddExpense --> SplitChoice[Choose Dutch/Individual]
    SplitChoice -->|Dutch| WhoPaid[Enter Amount & Who Paid]
    SplitChoice -->|Individual| ReceiptUpload[Upload Receipt Photo]
    ReceiptUpload --> ItemAllocation[Drag Items to Pots]
    WhoPaid --> TripView
    ItemAllocation --> TripView
    TripView --> Settlement[Settlement View]
```

## Backends

* Database
    * Type: MariaDB
    * Purpose: Store user data, trips, members, and expense entries
    * Tables: 
        * Account: Id, Email, Password, Home Currency
        * Trips: Account Id, Trip name, Location Currency, Home Currency
        * Members: Trip Id, Nickname
        * Entries: Trip Id, Account Id, Amount, Currency, Type, Description, Receipt Data

* External Services/APIs
    * Currency Exchange API – Real-time currency conversion rates
    * Clerk.com – User authentication and management
    * Gemini AI API – Receipt parsing and item extraction

* Core Algorithm
    * Settlement calculation system to determine who owes whom based on expenses and payments

## Installation

1. Clone the repository locally, as Coder has some problems with docker.

2. * Start the backend by navigating to backend folder. Start the database using Docker first and then run the application.
   * Note that for MVP, the secrets for currency exchange API and Gemini is hidden. For now the related endpoints are unreachable.

3. * Start the frontend by navigating to: cd frontend/React-app.
   * Then install the dependencies : npm install.
   * Then run the frontend by npm run dev. You should be able to see frontend page on http://localhost:5173/