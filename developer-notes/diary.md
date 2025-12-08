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
* Gemini API Call
* Date: 2025-11-26
* While testing the API call to Gemini, the response would return a JSON yet it was not read properly by the backend structure I wrote as there was extra text in the response.
* Options: Rewrite the backend structure so it would handle the extra text. Change the prompt so the reponse would not return the extra text.
* Action taken: Tested the prompt in Gemini with an image of a receipt to see what extra text was being return with the JSON. There was extra back ticks added around the prompt. Used Gemini to word the prompt so it would return JSON only. Added the new response into the code and tested the API call again.
* Outcome: Reponse returned only JSON now.
* Next steps: change the api-endpoint to return the parsed result.

## Oliver Mitchell
*NavLink Issue
*Date: 2025-11-14
*Context: While Implementing a second NavLink into TripDashboard file to go to more pages, pages failed to upload correctly. After some research, problem was found in previous NavLink using more than one function, disrupting the second NavLink.
*Options considered: Put all file paths into the first NavLink. Make it so the first NavLink only calls one function at a time.
*Action taken: Made a new function that contains the multiple functions, and make the first NavLink call this new function.
*Outcome: The second NavLink worked without disrupting the first.
*Next Steps: To create the page to view trips


## Alfred Folashade
* GitLab CI Job Was Using Shell Executor Instead of Docker Runner
* Date: 2025-11-25
* Context: I was configuring GitLab CI to build the backend using ‘image: eclipse-temurin:21’ and I expected the jobs to run inside Docker containers. However, the pipeline consistently crashed with errors like: docker: command not found. After checking the job logs, discovered the jobs were running using the Shell executor, not Docker, even though our GitLab instance had a Docker runner available.
* Options considered: Continue using the Shell executor, Use the existing GitLab Docker runner by applying the correct tags
* Actions taken: GitLab CI only uses a runner if the CI job provides tags matching that runner’s tags. But my .gitlab-ci.yml had no tags, so GitLab defaulted to the Shell runner. I updated each job in .gitlab-ci.yml to specify the correct ‘docker’ tag .
* Evidence: commit id of commit where error first occured 16acd11d6f49d23e381bb427f33a3ff545f4a71a and commit id of where it was fixed b380f3c6b64a9891898efdee4f3620179a9654d3
* Outcome: Once this tag was added, the next pipeline used the correct runner and built correctly.
* Reflections: This taught me the difference between the shell executor and the docker runner and how if the right tag is not selected it will fall back to the default runner, in the future I will make sure to check the available runners and choose the correct one.
* Next steps: configure gitlab ci for test job

## Maksim Viktorov
* MariaDB Service Implementation
* Date: 2025-11-19
* Context: I was responsible for setting up MariaDB, designing entities, DTOs, and the DataBaseService for accessing and modifying data. Initially, the service logic was too complex and included calculations, which risked performance issues and made testing harder.
* Action taken: I simplified the service logic to focus purely on database operations, moving any calculations or transformations to the controller layer. Wrote tests for all service methods to ensure correctness.
* Outcome: The DataBaseService became easier to maintain and test, and controllers can now handle business logic cleanly.
* Reflection: Keeping service layers focused on data access improves performance, reduces confusion, and makes testing straightforward.
* Next steps: Continue implementing other database entities and ensure consistent testing patterns.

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


