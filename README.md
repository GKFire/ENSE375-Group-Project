# ENSE375-Group-Project

The presentation.pptx is recommended over the pdf export for it's preservation of the high-quality image embeds (the pdf export are downscaled and hard to read)


The `TESTING.md` is recommended


The Project Report.docx is recommended over the `REPORT.md`, as the docx has the table and figure lists along with captions for both.

### [ENSE 375 - Personal Password Manager - Presentation Video](https://youtu.be/ofAsoYXTVZo)


## Importing the program
- Java 17 or newer
- Maven 3.8 or newer
- VSCode or Eclipse IDE

### VSCode
Open the personalpasswordmanager as the root folder in an VSCode instance

```
mvn test          
mvn compile 
java -cp target/classes ense375.personalpasswordmanager.main 
```

### Eclipse IDE
After opening Eclipse IDE: File > Import... > Maven > Existing Maven Project.
Search for and select the `pom.xml` file located in the personalpasswordmanager project folder.

#### Running Testing Suite
Right Click Project > Run As > JUnit Test

#### Running the Program Itself
Right Click Project > Run As > Java Application.
Main - ense375.personalpasswordmanager.


## Using the Program

| Screen     | What you see                               | What to do                                                                                                            |
| ---------- | ------------------------------------------ | --------------------------------------------------------------------------------------------------------------------- |
| Login      | Master Password                            | Type your master password. The first time you run the app, this creates a new encrypted database. You get 3 attempts. |
| Login list | User's Login List                          | Type an ID to open a login, N to add a new one, or 0 to save and exit.                                                |
| Open login | Passwords and secret keys appear as ****** | Click to view passwords                                                                                               |
| New login  | Text and TOTP login l                      | Enter a username and website. Then enter the password also TOTP logins                                                |
