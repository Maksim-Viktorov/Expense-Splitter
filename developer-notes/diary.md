## Chuan Zhao
* CORS and Vite Proxy issue when deploying to Coder
* Date: 2025-12-03 
* Context: While the app's frontend was able to fetch from backend locally, it failed to do so when on Coder. It seems that Coder has proxy issues and CORS blocks frontend-backend connection.
* Options considered: Use Vite's proxy options to meet Coder's standard / Hardcode CORS allowed fields.
* Action taken: Use Vite's proxy options. Researched online for related information. Consulted GPT-5 for pros and cons. Spent half an hour to migrate frontend api call links from hardcoded values to proxy values.
* Evidence: console log :Access to fetch at 'https://8080--main--splitt-share--chzhao.coder.scss.tcd.ie/api/bill-split/users' from origin 'https://5173--main--splitt-share--chzhao.coder.scss.tcd.ie' has been blocked by CORS policy: Response to preflight request doesn't pass access control check: Redirect is not allowed for a preflight request.
* Outcome: The App was finally able to run on Coder, with complete frontend-backend communication.
* Reflection: The migration was painful due to that all api links in frontend were hardcoded, so I had to change all of them (around 30 links). Also, some backend endpoints were not strutured nicely. Some endpoints did not start with /api, causing troubles for Vite proxy to pick up those links. For my next project, I will use Vite proxy from the very beginning and have all my backend endpoints structured.
* Next steps: Continue to configure environmental issues that fails the app while on Coder.
## Mairead O'Dwyer

## Oliver Mitchell
*NavLink Issue 
*Date: 2025-11-14
*Context: While Implementing a second NavLink into TripDashboard file to go to more pages, pages failed to upload correctly. After some research, problem was found in previous NavLink using more than one function, disrupting the second NavLink.
*Options considered: Put all file paths into the first NavLink. Make it so the first NavLink only calls one function at a time.
*Action taken: Made a new function that contains the multiple functions, and make the first NavLink call this new function.
*Outcome: The second NavLink worked without disrupting the first.
*Next Steps: To create the page to view trips


## Alfred Folashade

## Maksim Viktorov

## Siddhi Srivastav
* React Component State Management Issue
* Date: 2025-11-15
* Context: While implementing the expense splitting interface, I encountered issues with state not updating properly when users added or removed expense items. The component would render with stale data, causing the total calculations to be incorrect.
* Options considered: Use useEffect with dependency array / Implement useReducer for complex state / Refactor to use React Query for state management.
* Action taken: Implemented useReducer to handle complex state updates and researched React state management best practices. Spent 2 hours refactoring the component to use reducer pattern instead of multiple useState hooks.
* Evidence: Console showed state updates happening but UI not reflecting changes. Users reported incorrect totals when adding multiple expenses quickly.
* Outcome: The expense interface now properly updates in real-time, with accurate calculations and smooth user interactions.
* Reflection: Managing multiple related state variables with useState was causing race conditions. The reducer pattern provided better control over state transitions and made the component logic more predictable. In future, I'll use useReducer from the start for components with complex state interactions.
* Next steps: Apply similar state management patterns to other complex components in the application.


