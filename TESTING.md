This document explains how we test the password manager and why. For each technique the course asks for, we chose a unit or a set of inputs where it makes sense, wrote the cases down, and marked which ones are already automated.

|                     |                                                                                                                                                                                                      |
| ------------------- | ---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| Approach            | Test-driven development: write a failing test, write just enough code to pass it, then tidy up.                                                                                                      |
| Framework           | JUnit 5, with no mocking library. Where a test needs a stand-in for another class, we write a small subclass inside the test class.                                                                  |
| Running Everything  | `mvn test`                                                                                                                                                                                           |
| Run one class       | `mvn -Dtest=AuthViewTest test`                                                                                                                                                                       |
| Views               | Each view receives its input (Scanner) and output (PrintStream) when it is created. A test types a script such as "alpha123\n", then checks what the presenter was asked to do and what was printed. |
| Presenter and Model | These tests use the real classes and a real file, database_test.bin, in the working directory. Some tests use @Order because later tests rely on data created by earlier ones.                       |
| Naming              | `method_condition_expectedResult` for the view tests, testMethodName for the model and presenter tests.                                                                                              |


## Path Testing

###  Control Flow Graph
![Control Flow Graph](PDFs/images/path_testing_cfg.png)
### Edges:
```
1->2, 2->3, 2->10, 3->4, 4->5, 4->6, 5->9
6->7
6->8
8->9
9->2
7->Exit
10->Exit
```

### Test Paths
```
PT1 => 1 -> 2-> 3-> 4-> 6-> 7
PT2 => 1 -> 2-> 3 -> 4-> 5-> 9-> 2-> 3-> 10 (There is a loop)
PT3 => 1-> 2-> 3-> 4-> 6-> 8-> 9-> 2-> 3-> 10 (There is a loop)
PT4 => 1-> 2-> 3-> 4-> 6-> 8-> 9-> 2-> 3-> 4-> 6-> 7 (There is a loop)
PT5 => 1-> 2-> 3 -> 4-> 5-> 9-> 2-> 3-> 4-> 6-> 7 (There is a loop)
```

## Specified Path Coverage

```
P1 = [1,2,3,4,6,7] => For Successful login
P2 = [1,2,3,4,5,9,2] => Empty password entered
P3 = [1,2,3,4,6,8,9,2] => Invalid password entered
P4 = [1,2,10] => Exceeded maximum attempts
```

```
TR = {[1,2,3,4,6,7], [1,2,3,4,5,9,2], [1,2,3,4,6,8,9,2], [1,2,10]}
```
CPC is not feasible as the graph contains a loop 9 -> 2


## Data Flow Testing
![Data Flow Testing Diagram](PDFs/images/data_flow_testing.png)
### For Variable, `attempt`

Nodes where attempt is defined: `1, 9`
Nodes where attempt is used: `2, 8, 9`
DU pair: `(1, 2), (1, 8), (1, 9), (9, 2), (9, 8), (9, 9)`

**Def-clear paths**:
```
1 -> 2
1 -> 2 -> 3 -> 4-> 6 -> 8
1 -> 2 -> 3 -> 4 -> 6 -> 8 -> 9
9 -> 2
9-> 2-> 3-> 4 -> 6 -> 8
9-> 2-> 3-> 4 -> 6 -> 8 -> 9
```

**All-Defs Coverage (ADC)**:
```
1 -> 2,
9 -> 2
```

**All-Uses Coverage (AUC)**:
```
(1, 2), (1, 8), (1, 9), (9, 2), (9, 8), (9, 9)
```

### All DU Paths Coverage

```
1 -> 2

1 -> 2 -> 3 -> 4 -> 6 -> 8

1 -> 2 -> 3 -> 4 -> 6 -> 8 -> 9

9 -> 2

9 -> 2 -> 3 -> 4 -> 6 -> 8

9 -> 2 -> 3 -> 4 -> 6 -> 8 -> 9
```

### For Variable, `key`
Nodes where key is defined: `3`
Nodes where key is used: `4, 6`
DU pair: `(3, 4), (3, 6)`

**Def-clear paths**:
```
3 -> 4, 3 -> 4 -> 6
```

**All-Defs Coverage (ADC)**:
```
3 -> 4
```

**All-Uses Coverage (AUC)**:
```
(3, 4), (3, 6)
```

**All DU Paths Coverage**:
```
3 -> 4,
3 -> 4 -> 6
```

## Integration Testing

### createNewLogin()
![createNewLogin DU Diagram](PDFs/images/createNewLogin%20DU-diagram.png)
**DU Pairs**
```
(createNewLogin, username, 1)
(presenter.createNewTextLogin, username, 4)

(createNewLogin, username, 1)
(presenter.createNewTOTPLogin, username, 9)

(createNewLogin, website, 1)
(presenter.createNewTextLogin, website, 4)

(createNewLogin, website, 1)
(presenter.createNewTOTPLogin, website, 9)

(createNewLogin, password, 7)
(presenter.createNewTextLogin, password, 9)

(createNewLogin, secretKey, 2)
(presenter.createNewTOTPLogin, secretKey, 4)

(createNewLogin, recoveryKeys, 2)
(presenter.createNewTOTPLogin, recoveryKeys, 4)

(presenter.createNewTextLogin, entry, 5)
(createNewLogin, entry, 12)

(presenter.createNewTextLogin, entry, 6)
(createNewLogin, entry, 12)
```

**DU Paths**
```
(username, {1, 2, 3, 4})
(username, {1, 7, 8, 9})
(website, {1, 2, 3, 4})
(website, {1, 7, 8, 9})
(secretKey, {2, 3, 4})
(recovery_keys, {2, 3, 4})
(password, {7, 8, 9})
(entry, {5, 3, 12})
(entry, {6, 3, 12})
(entry, {10, 8, 12})
(entry, {11, 8, 12})
```

**Test Paths**
```
{1, 2, 3, 4, 5, 3, 12}
{1, 2, 3, 4, 6, 3, 12}
{1, 7, 8, 9, 10, 8, 12}
{1, 7, 8, 9, 11, 8, 12}
```

**Test Cases**
```
1. (input: type=1, username="my_username", website="website.domain.ca", password="myG00dPa$$word")

2. (input: type=1, username="my_username", website="website.domain.ca", password="mybadpassword")

3. (input: type=2, username="my_username", website="website.domain.ca", secretKey="NV4UOMBQMRIGCJBEO5XXEZA=", recovery_keys={"recovery-key-1"})

4. (input: type=2, username="my_username", website="website.domain.ca", secretKey="not a secret key", recovery_keys={"recovery-key-1"})
```

![createNewLogin Testing Screenshot](PDFs/images/integration_createNewLogin.png)
### showLoginEntry()
![showLoginEntry DU Diagram](PDFs/images/showLoginEntry%20DU-diagram.png)
**DU Pairs**
```
(databaseInitialized, return_i, 3)
(getLogin, return_i, 4)

(getLogin, login, 5)
(showLoginEntry, login, 8)

(getLogin, login, 6)
(showLoginEntry, login, 8)

(getLogin, login, 7)
(showLoginEntry, login, 8)
```

**DU Paths**
```
(return_i, {3, 2, 4})
(login, {5, 1, 8})
(login, {6, 1, 8})
(login, {7, 1, 8})
```

**Test Paths**
```
{1, 2, 3, 2, 4, 5, 1, 8}
{1, 2, 3, 2, 4, 6, 1, 8}
{1, 2, 3, 2, 4, 7, 1, 8}
```

**Test Cases**
```
1. (inputs: entry_id=-5)
2. (inputs: entry_id=1) # precondition that a TextLogin exists with entry id 1
3. (inputs: entry_id=2) # precondition that a TOTPLogin exists with entry id 2
```

![showLoginEntry Testing Screenshot](PDFs/images/integration_showLoginEntry.png)
### editExistingLogin()
![editExistingLogin DU Diagram](PDFs/images/editExistingLogin%20DU-diagram.png)
**DU Pairs**
```
(presenter.getLogin, login, 2)
(editExistingLogin, login, 6)

(presenter.getLogin, login, 3)
(editExistingLogin, login, 6)

(presenter.getLogin, login, 4)
(editExistingLogin, login, 6)

(editExistingLogin, changes, 5)
(presenter.editExistingLogin, changes, 22)

(editExistingLogin, changes, 8)
(presenter.editExistingLogin, changes, 22)

(editExistingLogin, changes, 12)
(presenter.editExistingLogin, changes, 22)

(editExistingLogin, changes, 13)
(presenter.editExistingLogin, changes, 22)

(editExistingLogin, changes, 14)
(presenter.editExistingLogin, changes, 22)

(editExistingLogin, changes, 17)
(presenter.editExistingLogin, changes, 22)

(presenter.editExistingLogin, edited, 20)
(editExistingLogin, edited, 27)

(presenter.editExistingLogin, edited, 21)
(editExistingLogin, edited, 27)

(saveToDatabase, edited, 25)
(editExistingLogin, edited, 27)

(saveToDatabase, edited, 26)
(editExistingLogin, edited, 27)
```

**DU Paths**
```
(login, {2, 1, 6})
(login, {3, 1, 6})
(login, {4, 1, 6})
(changes, {5, 7, 18, 19, 22})
(changes, {8, 18, 19, 22})
(changes, {12, 10, 15, 16, 18, 19, 22})
(changes, {13, 10, 15, 16, 18, 19, 22})
(changes, {14, 10, 15, 16, 18, 19, 22})
(changes, {17, 15, 16, 18, 19, 22})
(edited, {20, 18, 27})
(edited, {21, 18, 27})
(edited, {25, 23, 18, 27}) # not reachable because databaseInitialized was already checked
(edited, {26, 23, 18, 27})
```

**Test Paths**
```
{1, 2, 1, 6, 28}
{1, 3, 1, 6, 28}
{1, 4, 1, 6, 5, 7, 18, 19, 20, 18, 27}
{1, 4, 1, 6, 5, 7, 18, 19, 21, 18, 27}
{1, 4, 1, 6, 5, 7, 18, 19, 22, 23, 24, 26, 23, 18, 27}
{1, 4, 1, 6, 7, 8, 18, 19, 22, 23, 24, 26, 23, 18, 27}
{1, 4, 1, 6, 9, 10, 11, 12, 10, 15, 16, 18, 19, 22, 23, 24, 26, 23, 18, 27}
{1, 4, 1, 6, 9, 10, 11, 13, 10, 15, 16, 18, 19, 22, 23, 24, 26, 23, 18, 27}
{1, 4, 1, 6, 9, 10, 11, 14, 10, 15, 16, 18, 19, 22, 23, 24, 26, 23, 18, 27}
{1, 4, 1, 6, 9, 10, 15, 16, 17, 15, 16, 18, 19, 22, 23, 24, 26, 23, 18, 27}
```

**Test Cases**
```
editExistingLogin(-1)

editExistingLogin(1) {input: username="myNewUsername", password=""} # assumes login entry at index 1 is TEXT login

editExistingLogin(1) {input: username="myNewNewUsername", password="my$newPa55word"} # assumes login entry at index 1 is TEXT login

editExistingLogin(2) {input: username="", recovery_keys={"", ""}} # assumes login entry at index 2 is TOTP login, and has one recovery key already

editExistingLogin(3) {input: username="", recovery_keys={"-", ""}} # assumes login entry at index 3 is TOTP login, and has one recovery key already

editExistingLogin(4) {input: username="", recovery_keys={"my-new-recovery-key", ""}} # assumes login entry at index 4 is TOTP login, and has one recovery key already

editExistingLogin(5) {input: username="", recovery_keys={"my-new-recovery-key", ""}} # assumes login entry at index 4 is TOTP login, and has no recovery keys already
```

![editExistingLogin Testing Screenshot](PDFs/images/integration_editExistingLogin.png)
### deleteLoginEntry()
![deleteLoginEntry DU Diagram](PDFs/images/deleteLoginEntry%20DU-diagram.png)
**DU Pairs**
```
(databaseInitialized, return_i, 3)
(deleteLogin, return_i, 4)

(deleteLogin, deleted, 5)
(deleteLoginEntry, deleted, 9)

(deleteLogin, deleted, 6)
(deleteLoginEntry, deleted, 9)

(deleteLogin, deleted, 8)
(deleteLoginEntry, deleted, 9)
```

**DU Paths**
```
{3, 2, 4}
{5, 1, 9}
{6, 1, 9}
{8, 7, 1, 9}
```

**Test Paths**
```
(1, 2, 3, 2, 4, 5, 1, 9)
(1, 2, 3, 2, 4, 6, 1, 9)
(1, 2, 3, 2, 4, 7, 8, 7, 1, 9)
```

**Test Cases**
```
(input: entryId=0) # precondition: database was not initialized
(input: entryId=-1)
(input: entryId=2) #precondition: LoginEntry with index 2 exists
```

![deleteLoginEntry Testing Screenshot](PDFs/images/integration_deleteLoginEntry.png)

## Boundary Value Testing
We can use Robust BVA in this project

No:of:Login attempts: 6n + 1 = 7 attempts `(0, 1, 2, 2, 2, 3, 4) (min-, min, min+, nom, max-, max, max+)`

Password Length: 6n + 1 = 7 attempts `(7, 8, 9, 15, 31, 32, 33)`

| Test Cases | Attempts | Password Length | Result   |
| ---------- | -------- | --------------- | -------- |
| 1          | 0        | 15              | Rejected |
| 2          | 1        | 15              | Accepted |
| 3          | 2        | 15              | Accepted |
| 4          | 2        | 15              | Accepted |
| 5          | 2        | 15              | Accepted |
| 6          | 3        | 15              | Accepted |
| 7          | 4        | 15              | Rejected |
| 8          | 2        | 7               | Rejected |
| 9          | 2        | 8               | Accepted |
| 10         | 2        | 9               | Accepted |
| 11         | 2        | 15              | Accepted |
| 12         | 2        | 31              | Accepted |
| 13         | 2        | 32              | Accepted |
| 14         | 2        | 33              | Rejected |

## Equivalence Class Testing

We will be using Weak Robust ECT for this project

X1 = Number of Login Attempts
X2 = Password Length

Intervals:
- `X1: (-∞,0], [1,3], [4, ∞)`
- `X2: (-∞,7], [8,32], [33, ∞)`

Equivalent Classes: 
- `NV1 = {X1: X1 ≤ 0}`
- `NV2 = {X1: X1 ≥ 4}`
- `NV3 = {X2 : X2 ≤ 7}`
- `NV4 = {X2 : X2 ≥ 33}`
- `V1 = {X1 : 1 ≤ X1 ≤ 3}`
- `V2 = {X2 : 8 ≤ X2 ≤ 32}`


| Case | X1  | X2  | Expected |
| ---- | --- | --- | -------- |
| 0    | 0   | 7   | Invalid  |
| 1    | 0   | 15  | Invalid  |
| 2    | 0   | 33  | Invalid  |
| 3    | 2   | 7   | Invalid  |
| 4    | 2   | 15  | Valid    |
| 5    | 2   | 33  | Invalid  |
| 6    | 4   | 7   | Invalid  |
| 7    | 4   | 15  | Invalid  |
| 8    | 4   | 33  | Invalid  |

## Decision-Table Testing
Adding a login on screen


| Condition Stubs |                                    | R1  | R2  | R3  | R4  | R5  | R6  | R7  | R8  |
| --------------- | ---------------------------------- | --- | --- | --- | --- | --- | --- | --- | --- |
|                 | C1: Type is 1 or 2                 | T   | T   | T   | T   | F   | F   | F   | F   |
|                 | C2: Username and website entered   | T   | T   | F   | F   | T   | T   | F   | F   |
|                 | C3: Password or secret key entered | T   | F   | T   | F   | T   | F   | T   | F   |

| Action Stubs |                                         | R1  | R2  | R3  | R4  | R5  | R6  | R7  | R8  |
| ------------ | --------------------------------------- | --- | --- | --- | --- | --- | --- | --- | --- |
|              | A1: Send login to presenter             | X   |     |     |     |     |     |     |     |
|              | A2: "Cannot be empty"                   |     | X   |     |     |     |     |     |     |
|              | A3: "username and website are required" |     |     | X   | X   |     |     |     |     |
|              | A4: Cancel                              |     |     |     |     | X   | X   | X   | X   |


| Test Case ID | Type valid? | Username and website? | Credentials? | Typed input                    | Expected Output                                                             |
| ------------ | ----------- | --------------------- | ------------ | ------------------------------ | --------------------------------------------------------------------------- |
| DT1          | True        | True                  | True         | 1, alice, example.com, hunter2 | Sent to the presenter: "Login created"                                      |
| DT2          | True        | True                  | False        | 1, alice, example.com, (empty) | "The password cannot be empty"                                              |
| DT3          | True        | False                 | True         | 1, (empty), example.com        | "Username and website are required"                                         |
| DT4          | True        | False                 | False        | 1, (empty), (empty)            | "Username and website are required"                                         |
| DT5 to DT8   | False       | any                   | any          | 0                              | Cancelled. The view stops after the type, so these four rules give one test |


## State-Transition Testing
![State Transition Testing Diagram](PDFs/images/state_transition_testing.png)
States: **S1** Start, **S2** 1st attempt **S3** 2nd attempt, **S4** 3rd attempt, **S5** List screen (access), **S6** Exit. Events: start program, wrong password, right password.


| Current State        | Precondition            | Event / Trigger         | Next State     | Transition Name / Action              |
| -------------------- | ----------------------- | ----------------------- | -------------- | ------------------------------------- |
| S1 Start             | program not yet started | program started         | 1st attempt    | Banner shown that password requested  |
| S2 Wait for password | 1st attempt             | right password typed    | S5 List screen | Password OK                           |
| S2 Wait for password | 1st attempt             | wrong or empty password | S3 2nd attempt | Password not OK                       |
| S3 1 wrong attempt   | 2nd attempt,            | right password typed    | S5 List screen | Password OK                           |
| S3 1 wrong attempt   | 2nd attempt             | wrong or empty password | S4 3rd attempt | Password not OK                       |
| S4 2 wrong attempts  | 3rd attempt             | right password typed    | S5 List screen | Password OK                           |
| S4 2 wrong attempts  | 3rd attempt             | wrong or empty password | S6 Exit        | "Too many failed attempts", "Goodbye" |
| S5 List screen       |                         |                         |                |                                       |
| S6 Exit              |                         |                         |                |                                       |

### State Transition Table

|                 | **Start program** | **wrong password** | **right password** |
| --------------- | ----------------- | ------------------ | ------------------ |
| S1) Start       | S2                | -                  | -                  |
| S2) 1st attempt | -                 | S3                 | S5                 |
| S3) 2nd attempt | -                 | S4                 | S5                 |
| S4) 3rd attempt | -                 | S6                 | S5                 |
| S5) List screen | -                 | -                  | -                  |
| S6) Exit        | -                 | -                  | -                  |

| **Test Case ID** | **Transition tested**                       | **Typed input**           | **Expected Output**                                    |
| ---------------- | ------------------------------------------- | ------------------------- | ------------------------------------------------------ |
| 1                | S1 → S2                                     | Initiate the program      | Banner printed once, password prompt appears           |
| 2                | S2 → S5                                     | secret123                 | List screen shown                                      |
| 3                | S2 → S3                                     | wrong                     | 1st attempt and prompt again for wrong password        |
| 4                | S3 → S5                                     | wrong, secret123          | List screen shown                                      |
| 5                | S3 → S4                                     | a, b                      | 2nd attempt and prompt again for wrong password        |
| 6                | S4 → S5                                     | a, b, secret123           | List screen shown                                      |
| 7                | S4 → S6                                     | a, b, c                   | "Too many failed attempts", then "Goodbye"             |
| 8                | Invalid: S2 → S5 without a correct password | (empty), (empty), (empty) | List screen never shown, nothing sent to the presenter |
| 9                | Invalid: anything after S6                  | a, b, c, then secret123   | Still exit, the 4th attempt is not allowed             |
| 10               | S2 → S6 when the input ends                 | no input                  | Exits cleanly, nothing hangs                           |

## Use Case Testing
### To Unlock the database

|                                           | **Steps** | **Description**                                                           |
| ----------------------------------------- | --------- | ------------------------------------------------------------------------- |
| Main Success ScenarioA: ActorS: System | 1         | A: Start the program                                                      |
|                                           | 2         | S: Ask for the master password                                            |
|                                           | 3         | A: Enter the master password                                              |
|                                           | 4         | S: Validate the password                                                  |
|                                           | 5         | S: Show the list of logins                                                |
| **Extensions**                            | 3a.       | Password is emptyS: Display "cannot be empty" and ask again              |
|                                           | 4a.       | Password not validS: Display message and ask for re-try (up to 3 times)  |
|                                           | 4b.       | Password not valid 3 timesS: Display "Too many failed attempts" and exit |

### Add a Text Login

|                                                              | **Steps** | **Description**                                                                                             |
| ------------------------------------------------------------ | --------- | ----------------------------------------------------------------------------------------------------------- |
| **Main Success Scenario  <br>  <br>A: Actor  <br>S: System** | 1         | A: Choose n (new login)                                                                                     |
|                                                              | 2         | S: Ask for the type of login                                                                                |
|                                                              | 3         | A: Choose 1 (text login)                                                                                    |
|                                                              | 4         | A: Enter username, website and password                                                                     |
|                                                              | 5         | S: Validate the details                                                                                     |
|                                                              | 6         | S: Save the login and display "Login created"                                                               |
| **Extensions**                                               | 3a.       | Type is not 1 or 2  <br>S: Cancel and return to the list                                                    |
|                                                              | 4a.       | Username or website empty  <br>S: Display "Username and website are required"                               |
|                                                              | 4b.       | Password empty  <br>S: Display "The password cannot be empty"                                               |
|                                                              | 5a.       | Details not valid (weak password, bad website or bad username)  <br>S: Display "Could not create the login" |

### Add a TOTP Login

|                                           | **Steps** | **Description**                                                        |
| ----------------------------------------- | --------- | ---------------------------------------------------------------------- |
| Main Success ScenarioA: ActorS: System | 1         | A: Choose n (new login)                                                |
|                                           | 2         | S: Ask for the type of login                                           |
|                                           | 3         | A: Choose 2 (TOTP login)                                               |
|                                           | 4         | A: Enter username, website, secret key and recovery keys               |
|                                           | 5         | S: Validate the details                                                |
|                                           | 6         | S: Save the login and display the current one-time code                |
| **Extensions**                            | 4a.       | Secret key empty<br>S: Display "The secret key cannot be empty"        |
|                                           | 5a.       | Secret key not valid Base32<br>S: Display "Could not create the login" |

### View a Login

|                                                              | **Steps** | **Description**                                           |
| ------------------------------------------------------------ | --------- | --------------------------------------------------------- |
| **Main Success Scenario  <br>  <br>A: Actor  <br>S: System** | 1         | A: Enter the ID of a login                                |
|                                                              | 2         | S: Find the login                                         |
|                                                              | 3         | S: Ask whether to reveal secrets                          |
|                                                              | 4         | A: Answer y or n                                          |
|                                                              | 5         | S: Display the login (secrets shown or hidden)            |
| **Extensions**                                               | 2a.       | ID does not exist  <br>S: Display "No login with that ID" |
|                                                              | 4a.       | Answer is n  <br>S: Display the secrets as ********       |

### Edit a Login

|                                                              | **Steps** | **Description**                                                  |
| ------------------------------------------------------------ | --------- | ---------------------------------------------------------------- |
| **Main Success Scenario  <br>  <br>A: Actor  <br>S: System** | 1         | A: Enter the ID of a login                                       |
|                                                              | 2         | S: Show the login                                                |
|                                                              | 3         | A: Choose e (edit)                                               |
|                                                              | 4         | A: Enter a new username and leave the other fields empty         |
|                                                              | 5         | S: Validate and apply the change                                 |
|                                                              | 6         | S: Display "Login updated"                                       |
| **Extensions**                                               | 2a.       | ID does not exist  <br>S: Display "No login with that ID"        |
|                                                              | 4a.       | Every field left empty  <br>S: Make no change                    |
|                                                              | 5a.       | New value not valid  <br>S: Display "Could not update the login" |


### Delete a Login

|                                                              | **Steps** | **Description**                                                      |
| ------------------------------------------------------------ | --------- | -------------------------------------------------------------------- |
| **Main Success Scenario  <br>  <br>A: Actor  <br>S: System** | 1         | A: Enter the ID of a login                                           |
|                                                              | 2         | S: Show the login                                                    |
|                                                              | 3         | A: Choose d (delete)                                                 |
|                                                              | 4         | S: Ask the user to type yes                                          |
|                                                              | 5         | A: Type yes                                                          |
|                                                              | 6         | S: Delete the login and display "Login deleted"                      |
| **Extensions**                                               | 2a.       | ID does not exist  <br>S: Display "No login with that ID"            |
|                                                              | 5a.       | Answer is not yes  <br>S: Display "Cancelled", nothing is deleted    |
|                                                              | 6a.       | Presenter cannot delete  <br>S: Display "Could not delete the login" |