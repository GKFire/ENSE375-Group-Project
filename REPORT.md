# Personal Password Manager
*ENSE 375 - Fall 2026*
## Team Members
 - Poojitha Dayalan
 - Korbin Wyssen
 - Adai Yisah

## Table of contents
- [1. Introduction](#1-introduction)
- [2. Design Problem](#2-design-problem)
    - [2.1 Problem Definition](#21-problem-definition)
    - [2.2 Design Requirements](#22-design-requirements)
        - [2.2.1 Functions](#221-functions)
        - [2.2.2 Objectives](#222-objectives)
        - [2.2.3 Constraints](#223-constraints)
- [3. Solution](#3-solution)
    - [3.1 Solution 1](#31-solution-1)
    - [3.2 Solution 2](#32-solution-2)
    - [3.3 Final Solution](#33-final-solution)
        - [3.3.1 Components](#331-components)
        - [3.3.2 Environmental, Societal, Safety, and Economic Considerations](#332-environmental-societal-safety-and-economic-considerations)
        - [3.3.3 Test Cases and Results](#334-test-cases-and-results)
        - [3.3.4 Limitations](#334-limitations)
- [4. Team work](#4-team-work)
    - [4.1 Meeting 1](#41-meeting-1)
    - [4.2 Meeting 2](#42-meeting-2)
    - [4.3 Meeting 3](#43-meeting-3)
    - [4.4 Meeting 4](#44-meeting-4)
    - [4.5 Meeting 5](#45-meeting-5)
    - [4.6 Way of Working](#46-way-of-working)
    - [4.7 Conflict Resolution](#47-conflict-resolution)
- [5. Project Management](#5-project-management)
- [6. Conclusion and Future Work](#6-conclusion-and-future-work)
- [7. References](#7-references)
- [8. Appendix](#8-appendix)
---

## 1. Introduction

This project aims to relieve the pain experienced by users having to create and manage multiple accounts' passwords by offering a program the user can use to securely store their various passwords for these accounts that online services require. The program not just gives the user with a way to keep track of both the user's password to a website, but also allows the user to setup 2FA for their account through the use of a Time-based One-Time Password (TOTP), as well as keeping a record of the account's recovery keys in the event the user has difficulties logging into their 2FA secured account.

## 2. Design Problem

### 2.1 Problem Definition

In this age of online services and web applications, many websites require that users create a personal account so that they can access the features and services the application offers. Majority of applications require a user's account to be secured with a text-based password, and some method of two-factor-authentication, to ensure that only the authorized user who created the account can log into the account. 
 
This creates a strain on the user to memorize different passwords for each account and be able to recall what password was used for which account. Many users opt to either use the same password for multiple accounts or utilize dictionary to both meet general password length requirements and make the password rememberable. 
 
These both create security issues for the user, as if the user's password hash is leaked due a site's security being compromised, and is cracked, it could be used to gain access to a user's other account on another site. Furthermore, dictionary-based passwords are easy for an infiltrator to brute-force and crack. 

### 2.2 Design Requirements

#### 2.2.1 Functions
1. **Store Passwords**: The solution must be able to store user login information for various websites in the form of login entries.
2. **Store Text-based Passwords**: A text-based login entry must be able to store a password.
3. **Store TOTP-based Keys**: A TOTP-based login entry must be able to store a TOTP security key.
4. **Store Recovery Keys**: A TOTP-based login entry must be able to store associated account recovery keys.
5. **Base32 decoding**: The solution must have base32 decoding abilities for security keys.
6. **Generate one-time password**: The solution must be able to generate correct one-time passwords from the security key of a given login entry.
7. **HOTP specification**: The solution must use the HMAC-one-time-password specification to generate correct one-time passwords.
8. **One-time password validity**: The solution should inform the user how long the generated one-time password is valid for.
9. **List login entries**: The solution should have the ability to list all login entries to the user.
10. **Filter login entries**: The user should have the ability to search or filter through the list of login entries
11. **Create login entry**: The user must be able to create a new login entry.
12. **Modify login entry**: The user must be able to modify an existing login entry.
13. **Delete login entry**: The user must be able to delete an existing login entry.
14. **Create database file**: The solution must be able to create a new database file in the instance an existing database file could not be found.
15. **Read database file**: The solution must be able to read the database file.
16. **Write database file**: The solution must be able to write to the database file.
17. **Encrypt data**: The solution must have the ability to encrypt a user’s login entries before writing to the database file.
18. **Decrypt data**: The solution must have the ability to successfully decrypt a user’s login entries back to the original data after reading the database file.
19. **Prompt for password**: The solution must be able to prompt the user for a primary key to decrypt the database file.


#### 2.2.2 Objectives
1. Develop a functional local desktop password manager that provides centralized management of account credentials.
2. Provide secure local storage for usernames, password, time-based one-time password (TOTP) information, and recovery keys.
3. Reduce the user's dependence on memorizing multiple account passwords by providing controlled access to stored credentials.
4. Protect stored credentials from unauthorized access through authentications and encryptions.
5. Provide the core credential-management functions required to add, retrieve, search, modify, and delete stored account information.
6. Develop the application using an iterative engineering design process in which alternative designs, algorithms, modules, and feature additions can be evaluated before the final design is selected.
7. Produce a design that is modular, testable, and suitable for systematic validation using the testing required by ENSE 375.


#### 2.2.3 Constraints
**Economic Factors**: 
Constraint: As students, we have limited budgets and cannot rely on paid cloud services, API or any other hosting infrastructure. Most of the security tools are expensive to use, and it is financially out of our reach, still the system requires strong security. 

Solution: Using free and open-source cryptographic libraries and storing all the data locally on the user’s device. Using free developer tools like GitHub, JUnit and VS code. Verify before using any library which is free for development and safe to use. 
- Finance and budget limitations 
- Use free and open-source tools and libraries 
- Only use the user’s local system resources (storage and computational power); Do not use cloud services to off-load resource requirements 
- Only use the Java Programming Language for implementation of solution logic 

**Regulatory Compliance (Security and Standards)**:
Constraint: This application handles sensitive information, and there are many major issues like password leaks, weak passwords, and accidental data release. Security failures will lead to serious safety and credibility issues. 

Solution: Users will have to enter a master password before accessing other stored credentials. All sensitive information, like passwords, should be protected from external users. Security requirements will be verified through appropriate integration and validation testing. 
- Use academia/course approved tools (git, GitHub, VSCode, Eclipse IDE) 
- Use JUnit for requirements implementation testing 
- Use the test-driven development methodology for implementation 

**Reliability**:
Constraint: The password manager application might crash while saving the passwords and make the system unavailable for a while. Users might lose access to their accounts while incorrectly modifying stored credentials.

Solution: Password managers will use storage to enter and manage more data, and it reduces the possibility of corruption and data loss. Adding, Modifying, retrieving and deleting credentials must be tested through Integration and unit testing methods.
- The database file is reliant on the condition of the physical storage medium it's stored on.
- Cannot automatically create external backups of the database file.
- The solution must rely on the user's ability to remember the primary password to unlock the database file.
- The solution must rely on the user's initiative to ensure login entries are kept up to date.

**Ethics**:
Constraint: Password manager manages private and sensitive information. There are many risks in the real world. We have an ethical responsibility to avoid revealing, misusing, or collecting other user’s info.

Solution: The development team should focus on Confidentiality, Privacy and responsible for handling user’s information.
- By the sensitive nature of login details and passwords, the solution must encrypt data in the database file to uphold security expectations from the user.

**Architectural**:
We are using MVC architecture for this project. It follows the principle of “Separation of concerns”. It organizes the code in an efficient way by separating it into different parts based on its purpose rather than mixing all the responsibilities.
- Model: This part of code deals with the data of the application
- View: This part of code deals with the UI of the application 
- Controller: This part of code deals with the functionality of the application

**Testing Constraints**: 
Testing requirements create several testing constraints while building the project. The following testing techniques must be used in this project. 
- **Test Driven Development**: Testing must be considered while developing the project rather than waiting for the project to be completed. 
- **JUnit Testing**: JUnit testing needs to be done for most of the unit test cases. 
- **Integration Testing**: The whole application needs not to be tested as a single unit. A subset of units must be selected. 
- **Path Testing**: Based on the possible execution path, at least one function should be tested. 
- **Data flow Testing**: At least one function should be tested on how the data is defined, modified, and used in the project. 
- **Boundary Value Testing**: Input values at important boundaries should be tested. 
- **Equivalence class testing**: Input values will be separated into valid and invalid classes, and it needs to be tested. 
- **Decision tables testing**: Decision tables testing will be created to test the functionality that depends on many conditions. 
- **State transition testing**: The testing will be performed in the application based on different states and transitions. 
- **Use case testing**: This testing will be performed based on the user’s perspective.

## 3 Solution

### 3.1 Solution 1

![Solution 1 Class Diagram](PDFs/Diagrams/ENSE%20375%20-%20Solution%201%20Class%20Diagram.png)

Our first solution was designed with the MVP (Model-View-Presenter) architecture. Initially, we have a single LoginView class that handles all user interactions including the main menu, creating and deleting entries, listing entries, and prompting input. A ProgrammingController was placed between the View and the model. It unlocks the database, derives the primary key, created and edited logins, and generates TOTP (Time-Based One-Time Generator). In the model, it has a DatabaseManager for file storage, Primary key is used for encryption and decryption. There are also other abstract classes called LoginEntry with TextLogin and TOTPLogin as subclasses. HMACUtil for TOTP Calculation.  

We did not select the design due to this testability. ProgramController has too many responsibilities including handling databases access, TOTP generation and entry management and authentication. LoginView combines all the mainview, login entries and all kinds of user inputs cannot be tested alone. Testing any of them needs to be set up the other and it would be large and the testing is dependent on the other. The controller and the view depend on each other, and we couldn’t test the controller logic as there is no real interface.

### 3.2 Solution 2

![Solution 2 Class Diagram](PDFs/Diagrams/ENSE%20375%20-%20Solution%202%20Class%20Diagram.png)

Our solution 2 is the improved solution of Solution 1. It was also designed based on the MVP architecture. Here the View is split into four classes: ProgramView, AuthView, ListView, EntryView. Each of them handles every part of the user flow which includes Initiating the application, authenticating it, Listing and Editing the entries. Each of them refers to the ProgramPresenter, which includes initializing the database, editing, saving and reading login data, create and edit logins and requesting and generating TOTPs. HMACUtil was moved from the TOTPLogin class to the Presenter class to put additional responsibility on the ProgramPresenter for translating data structures between the model and the view, and to reduce having unencrypted data stored in memory for extended periods of time. Only the ProgramPresenter communicates with the DatabaseManager, HMACUtil, PrimaryKey and LoginEntry classes.

This design can be easily tested for various reasons, such as all the Views can be tested with a mock presenter. Each view is small, so it can be checked alone to confirm whether it calls the right presenter method. All the components must be tested independently. Primary Key can be checked by encrypting and decrypting the known strings. HMACUtil function can be tested and verified by known TOTP test vectors. Presenter logic can be tested without any UI. The presenter never handles any input or output directly and can be tested by function calling methods. The user input is also isolated and it is easy to test. All these properties let us test each component by itself before even implementing them, So, it seems to be a better and improved version of Solution 1.

### 3.3 Final Solution
![Solution 3 Class Diagram](PDFs/Diagrams/ENSE%20375%20-%20Solution%203%20Final%20Class%20Diagram.png)

Our solution 3 is the improved version of solution 1 and solution 2. This design focuses on the improved modularity, testability and seperation of concerns. This solution has the four-view architecture, and each view is connected to the ProgramPresenter with a constructor and some dependent subviews which makes unit testing easier. HMACUtil was used for pure cryptographic operations such as HMAC_SHA_1, HOTP_SHA_1, ConvertStringKey and so on. Meanwhile, the timing-relating functionality was moved into the presenter also the login classes gained additional constructors accepting created and lastModified timestamps as long values with the use of formatted date getters which eliminates the use of abstract methods. Overall, this solution is easily testable, and the creation methods are much easier for us to use. It is better as it rejects bad input. This design checks the username, website, and password checked before even saving it where design 1 has no checks in it. The storage is much simpler in this design as there is no JSON dependency, and the key is checked or verified before the file is read. This design makes the responsibility even clearer and DatabaseManager now owns the keychecking, reading and writing and the views no longer have control with this. So, this design is comparartively better than the other 2 solution designs.
#### 3.3.1 Components
![Components Diagram](PDFs/images/components_diagram.png)

The Main component starts the program, and the components like ProgramView, AuthView, ListView and EntryView shows the login screen, password list screen and login screen. ProgramPresenter deals with the Logic, Validation, saving password and TOTP codes. PrimaryKey derives, encrypts and decrypts the code. DatabaseManager reads and writes the encrypted file. Components like LoginEntry, TextLogin and TOTP login deal with the login data. HMACUtil deals with one-time passwords.

#### 3.3.2 Environmental, Societal, Safety, and Economic Considerations

**Environmental**: It runs on the user's computer, so we don't have to deal with servers or network traffic. So, the environmental cost is almost zero at this point.

**Societal**: Since the application makes unique passwords and 2FA codes easy, it is also free of cost and the user's data will always stay within their device.

**Safety**: The file is encrypted, secrets are kept within the device, also allows 3 login attempts and validates the inputs and prompts the user before deleting any passwords and if it fails to save any password, it will notify us.

**Economic**: Since we used the free tools like JUnit, Maven and VS code, there are no license or hosting costs.

#### 3.3.3 Test Cases and Results
We wrote around 50 JUnit test cases for all the three components (Model, View and Presenter) using:
- Path Testing
- Data Flow Testing
- BVT
- ECT
- Decision Tables
- State Transition table testing
- Use case Testing and Integration Testing.
We have all the test cases written in the Testing.md File. We ran everything with mvn test.

#### 3.3.4 Limitations
• If the user forgets the master password, it cannot be recovered
• The encryption is just basic: The key comes from the password only and there is no other random salt
• It is a console app, so there is no search, no backup or auto-lock
• Some of the tests designed are not automated yet.

## 4. Team Work

### 4.1 Meeting 1

Time: Thurs. Sept. 10th 2026, 12:45-12:55pm
Agenda: Delegate work, have work completed by Wednesday

| **Team Member**      | **Previous Task** | **Completion State** | **Next Task**                      |
| -------------------- | ----------------- | -------------------- | ---------------------------------- |
| **Korbin Wyssen**    | N/A               | N/A                  | Work on project business case docx |
| **Poojitha Dayalan** | N/A               | N/A                  | Assist on project business case    |

### 4.2 Meeting 2

Time: Thurs. Sept. 17th 2026, 12:45-12:55pm
Agenda: Review current task progress. Delegate tasks for next part

| **Team Member**      | **Previous Task**                  | **Completion State** | **Next Task**             |
| -------------------- | ---------------------------------- | -------------------- | ------------------------- |
| **Korbin Wyssen**    | Work on project business case docx | 100.00%              | Section 2.2.1 Functions   |
| **Poojitha Dayalan** | Assist on project business case    | 100.00%              | Section 2.2.3 Constraints |

### 4.3 Meeting 3

Time: Wed. Sept. 23rd 2026 10:00am-10:30am
Agenda: Update on task progress, finalized section 2.2 and sub-sections

| **Team Member**      | **Previous Task**         | **Completion State** | **Next Task**                                   |
| -------------------- | ------------------------- | -------------------- | ----------------------------------------------- |
| **Korbin Wyssen**    | Section 2.2.1 Functions   | 100.00%              | Models and Presenter Implementation and Testing |
| **Poojitha Dayalan** | Section 2.2.3 Constraints | 100.00%              | Views Implementation and Testing                |

### 4.4 Meeting 4

Agenda: Update on task progress, finalize implementation and integration between components

| **Team Member**      | **Previous Task**                               | **Completion State** | **Next Task**                                          |
| -------------------- | ----------------------------------------------- | -------------------- | ------------------------------------------------------ |
| **Korbin Wyssen**    | Models and Presenter Implementation and Testing | 85.00%               | Finish Implementation and Testing. Revise integrations |
| **Poojitha Dayalan** | Views Implementation and Testing                | 100.00%              | Testing documentation and Report                       |

### 4.5 Meeting 5

Agenda: Update on task progress, finalize project report

| **Team Member**      | **Previous Task**                                      | **Completion State** | **Next Task**                                             |
| -------------------- | ------------------------------------------------------ | -------------------- | --------------------------------------------------------- |
| **Korbin Wyssen**    | Finish Implementation and Testing. Revise integrations | 100.00%              | Presentation. Assist on Testing documentation and Report. |
| **Poojitha Dayalan** | Testing documentation and Report                       | 100.00%              | N/A                                                       |
Every member also takes part in reviews so that no part of the code is understood by only one person.

### 4.6 Way of working
• Weekly team discussion in discord, plus the weekly progress meeting with the instructor.
• Git workflow: small, frequent commits; feature branches merged by pull request after at least one teammate reviews it.
• TDD discipline: the failing test is committed before or together with the code that makes it pass.
• Communication channel: Discord and email

### 4.7 Conflict resolution
1. Discuss the disagreement directly and focus on the design or requirement, not the person.
2. If still unresolved, compare the options using the evaluation criteria.
3. If still unresolved, ask the instructor or lab instructor to advise.


## 5. Project Management
![Project Gantt Chart](PDFs/Diagrams/Online%20Gantt%2020261123.png)

| **Deliverable**                                       | **Report section**   | **Due**                      | **Weight** | **Status** |
| ----------------------------------------------------- | -------------------- | ---------------------------- | ---------- | ---------- |
| Problem Definition                                    | 2.1                  | Sept 17 (week 3)             | 10.00%     | Completed  |
| Design Constraints and Requirements                   | 2.2                  | Sept 24 (week 4)             | 10.00%     | Completed  |
| Iterative design (Solutions 1 and 2)                  | 3.1 to 3.2           | Oct 08 (week 6)              | 10.00%     | Completed  |
| Final design (Solution 3), implementation and testing | 3.3                  | Dec 03 (week 13)             | 60.00%     | Completed  |
| Teamwork and communication                            | 4 to 5               | Updated with every component | 10.00%     |            |
| Final submission                                      | All, plus TESTING.md | 2026-12-07 23:59             |            |            |

| **Task**                         | **Owner**                        |
| -------------------------------- | -------------------------------- |
| Business Case Definition         | Poojitha Dayalan & Korbin Wyssen |
| Problem Definition               | Korbin Wyssen                    |
| Requirement Elicitation          | Poojitha Dayalan                 |
| Class diagram and design review  | Korbin Wyssen                    |
| View layer and view unit tests   | Poojitha Dayalan                 |
| Presenter, encryption, TOTP      | Korbin Wyssen                    |
| Model and database               | Korbin Wyssen                    |
| Integration and validation tests | Poojitha Dayalan & Korbin Wyssen |
| REPORT.md and TESTING.md         | Poojitha Dayalan & Korbin Wyssen |

| **Risk**                                   | **Likelihood** | **Impact** | **Mitigation**                                                        |
| ------------------------------------------ | -------------- | ---------- | --------------------------------------------------------------------- |
| A teammate is unavailable near a deadline  | Medium         | High       | Shared code ownership, pull-request reviews, early internal deadlines |
| Encryption or TOTP is harder than expected | Medium         | High       | Build and test HMACUtil against the RFC test vectors first            |
| Tests become too tightly tied to the code  | Medium         | Medium     | Test behavior through the public methods only                         |
| Merge conflicts                            | Medium         | Low        | Small branches, frequent merges                                       |

## 6. Conclusion and Future Work

Over the span of 4 months, we have worked together to deliver a secure solution that we believe meets both our standards and our expectations. Our solution fulfills majority of the functional requirements we set out for the solution to support (only login filtering was not implemented), meets the objectives, and satisfies the constraints defined.​


Potential Future Work:
- Implementation of Login Filtering​
- Graphical User Interface​
- Importing and Exporting of Login Information for transferring between password managers​
- Auto-backup of database​
- Copy-to-clipboard​
- QR code support (extension of GUI feature)​

## 7. References


## 8. Appendix

HTOP: An HMAC-Based One-Time Password Algorithm. [https://www.rfc-editor.org/info/rfc4226/](https://www.rfc-editor.org/info/rfc4226/)


TOTP: Time-Based One-Time Password Algorithm. [https://www.rfc-editor.org/info/rfc6238/](https://www.rfc-editor.org/info/rfc6238/)