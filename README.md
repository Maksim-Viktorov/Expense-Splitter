# README for Project 19 - SplitShare
## Description of Project
SplitShare is a modern bill settlement application designed to simplify expense tracking and splitting among groups during trips and shared activities. The platform provides an intuitive interface where users can create trips, add members, track expenses in multiple currencies, and automatically calculate who owes whom. With features like Dutch splitting (equal division) and individual contribution tracking, SplitShare eliminates the hassle of manual calculations and awkward money conversations. Users can upload receipts, view real-time expense summaries with color-coded balances, and manage multiple trips simultaneously. Built with React, TypeScript, and Clerk authentication, SplitShare offers a secure, responsive, and user-friendly experience for anyone looking to keep their shared finances organized and transparent.

## 1. Build and Run
* Step-by-Step instructions for how to install and run your application with all necessary steps. For instance,
  * Create a new coder workspace based on TEMPLATENAME
  * Clone the repository `https://gitlab.scss.tcd.ie/csu33012-2526-groupNN/projectNN/` into `/home/user/workspaces/projectNN`
  ```bash
   git clone https://gitlab.scss.tcd.ie/csu33012-2526-group19/project19.git
   ```
  * Run the following commands: 
  paste into terminal. 
  u should be in the coder workspace level (outside project19 folder)

   ```bash
   cd project19
   chmod a+x start.sh
   ./start.sh
   ```
  * Wait until it says that the frontend build is successful.

## 2. Videos
* User Perspective, https://media.heanet.ie/page/fe796aa09398486baf92453c01f872bd
* Software Engineer Perspective, https://media.heanet.ie/page/b4745ab6b81348c6a534484e76937b46

## 3. Developer Diary
* [Developer Diary](developer-notes/diary.md)

## 4. Notes on AI Use
* [AI Usage Notes](developer-notes/ai-usage.md)

## 5. Tests
### Backend Tests

**Location:** Backend tests are located in `backend/getrich/src/test/java/group19/getrich/`

**Test Structure:**
- **Unit Tests:**
  - `services/BillSplitServiceTest.java` - Tests bill splitting logic including minimum transactions, one-to-one debts, net balances, and edge cases
  - `services/ExchangeRateServiceTest.java` - Tests exchange rate functionality
  - `services/DatabaseServiceDTOTests.java` - Tests database service DTOs
- **Controller Tests:**
  - `controllers/BillSplitControllerTest.java` - Tests bill split API endpoints
  - `controllers/ExchangeRateControllerTest.java` - Tests exchange rate API endpoints
- **Integration Tests:**
  - `integration/BillSplitIntegrationTest.java` - End-to-end API tests covering the full workflow from user creation to bill splitting
- **Application Tests:**
  - `GetrichApplicationTests.java` - Spring Boot context loading test
**How to Run Tests:**

From the `backend/getrich/` directory: mvn test



## 6. Analytics
* It is NOT required to provide analytical tools. However, you might get some extra points if you have some.

## 7. Other Notes on Project
* Any notes on the project, e.g.,
  * uncommon usernames, users that have committed under two usernames, ...
    * Chuan Zhao committed using: John Zhao, ChuanGitIt, and Chuan Zhao as usernames.
    * Oliver Mitchell commited using: Brigandus as an alternative username.
  * We assume you used Gitlab issues for handling user stories, etc. If you used anything else (e.g., Jira provide a link here). You probably need to make me (botterwg@tcd.ie) member of the project.

## 8. Team
### Active
* Name and emails of all active team members

### Inactive
* Names of all students that were assigned initially to the project, but could not join or did not contribute to the project 
