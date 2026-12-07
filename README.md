# Team Project

## Team Information

### Team Members
- Matthew He
- Leo Wu
- Haoran Zhao
- Cola He
- Zefeng Xu

## Project Description
### Domain

## User Stories
- As a student, I want to be able to save my timetable as a pdf onto my computer so that I can share it with others,
check it later or print it onto a paper.
- As a student, I want to track my academic process and know what course I need to take in order to complete my degree
and graduate.
- As a student, I want to be able to drag courses from the course list into the timetable to arrange the courses I want
take in the future, and also have a record of what courses I have taken.
- Each user's course plan is saved to a local SQLite database, so it is still there the next time they log in.
- As a student, when I hover over a course name, I want to see both its prerequisites and the courses for which it
serves as a prerequisite.
- As a user, I want to create an account and login so I can have the progress of my timetable to be saved for checking
and editing purpose in the future.

## User Cases
## Use Case 1
**Name**: Export Timetable as PDF

**Primary Actor**: Student

**Goal**: Save a copy of the timetable as a PDF for sharing, viewing later, or printing.

**Preconditions**: The student has a timetable open in the application.

**Trigger**: The student selects Export as PDF.

**Success Outcome**: A PDF containing the student’s timetable is saved to the selected location on their computer.

**Main Success Scenario**:
1. The student selects Export as PDF from the timetable view.
2. The application prompts the student to choose a file name and save location.
3. The student confirms the file name and location.
4. The application generates a PDF of the current timetable and saves it to the selected location.
5. The application confirms that the PDF was saved successfully.

**Alternative Flows**：
- 3a. The student cancels. The save dialog closes and the student returns to the timetable view. No PDF is saved.
- 4a. The application cannot generate or save the PDF. The application displays an error message. The student can retry the export.
## Use Case 2
**Name**: Track Graduation Progress 

**Primary Actor**: Student 

**Preconditions**: The student can access the course planner. 

**Trigger**: The student starts tracking progress toward a target degree. 

**Success Outcome**: The student sees which requirements for the selected degree and for each selected program are
satisfied by completed courses, expected to be satisfied under the current course plan, or still missing. For missing
requirements, the system shows required courses or eligible course options when that information is available. 

**Main Success Scenario**:
1. The student selects a target degree (e.g., H.B.Sc.) and the programs they are pursuing (Specialist, Major, or Minor).
2. The system retrieves the requirements for the selected degree and programs, along with the student's completed and
planned courses.
3. The system evaluates each requirement using completed courses first, then checks whether adding the planned courses
would satisfy any remaining requirements.
4. The system displays graduation progress for the degree and for each program, showing the status of each requirement
and available course details for missing requirements. 

**Extensions**:
- **3a. The course plan is empty**: The system evaluates requirements using completed courses alone and displays which
requirements are satisfied or still missing.
- **2a. Requirements are unavailable for a selected degree or program**: The system identifies the affected degree or
program and marks its progress as unavailable. It continues evaluating selections whose requirements are available.
## Use Case 3
**Name**: Create Account and Log In

**Primary Actor**: Student

**Goal**: Create an account and log in, so the student's course plan is saved and can be checked and edited again in the future.

**Preconditions**: The application is open and the login screen is shown.

**Trigger**: The student selects "Sign up here" to create an account or enters their username and password and selects Log in.

**Success Outcome**: The student's account is stored in the local SQLite database with a hashed password. The student is logged in and taken to the course plan view, with the course plan saved under their account loaded. Changes to the plan are saved to the database.

**Main Success Scenario**:
1. On the login screen, the student selects "Sign up here".
2. The student enters a username, a password, and the password again, then selects Create account.
3. The application checks that the username is not empty and not taken, that the password is at least 8 characters, and that both passwords match.
4. The application hashes the password (PBKDF2 with a random salt) and saves the new account to the SQLite database.
5. The application returns to the login screen, fills in the username, and shows "Account created. You can log in now."
6. The student enters their password and selects Log in.
7. The application finds the account in the database and checks the password against the stored hash.
8. The application logs the student in and opens the course plan view with their saved course plan loaded from the database.

**Alternative Flows**:
- 1a. The student already has an account. They skip steps 1–5 and log in directly from step 6.
- 3a. The username is empty. The application displays "Please enter a username." and stays on the sign-up screen.
- 3b. The username is already taken. The application displays "That username is already taken." and the student can choose another.
- 3c. The password is shorter than 8 characters. The application displays "Password must be at least 8 characters."
- 3d. The two passwords do not match. The application displays "Passwords don't match."
- 2a / 6a. The student selects the link to switch between the sign-up and login screens at any time.
- 6b. The username is left empty. The application displays "Please enter a username."
- 7a. No account has that username, or the password is wrong. The application displays "Incorrect username or password." and the student can retry.

## Use Case 4
**Name**: Manage Course Plan

**Primary Actor**: Student

**Goal**: Organize future courses by year and term and keep track of completed courses.

**Preconditions**: The student is logged in and the course plan is open.

**Trigger**: The student searches for a course to add to their timetable.

**Success Outcome**: The course appears in the selected year and term, and the updated plan is saved under the student's account.

**Main Success Scenario**:
1. The student searches for a course by course code or title.
2. The application displays matching courses.
3. The student drags a matching course into the desired year and term on the timetable.
4. The application adds the course as Planned and saves the updated course plan.

**Alternative Flows**:
- 2a. No courses match the search. The student can revise the search and try again.
- 3a. The same course is already in the selected year and term. The application rejects the duplicate and the plan stays the same.
- 4a. The student selects a course already on the timetable and chooses Mark Completed or Mark Planned. The application updates the status and saves the change.
- 4b. The student selects a course and chooses Delete Selected Course. The application removes the selected entry and saves the updated plan.

## Use Case 5
**Name**: View Course Prerequisites

**Primary Actor**: Student

**Goal**: Find out what a course requires before adding it to the timetable.

**Preconditions**: The student has course search results.

**Trigger**: The student hovers over a course in the search results.

**Success Outcome**: The student can read the course's listed prerequisites without leaving the course planner.

**Main Success Scenario**:
1. The student finds the course they want to check in the search results.
2. The student hovers over the course result.
3. The application displays the course's prerequisite information in a tooltip.
4. The tooltip also lists the courses that name this course as a prerequisite ("Required for: ..."), up to ten codes followed by a count of the rest. The first hover on a search result shows "Required for: loading…" while the application looks them up.

**Alternative Flows**:
- 2a. The student hovers over a course already on the timetable. The application displays the same prerequisite and "Required for" information after the course's year, session and status.
- 3a. The course has no listed prerequisites. The application displays "No prerequisites listed."
- 4a. No other course lists this course as a prerequisite. The application displays "Not a prerequisite for other courses."
- 4b. The course catalog cannot be reached. The tooltip shows only the information the application already has.
