# Kory Giles | Computer Science ePortfolio
**B.S. in Computer Science • Southern New Hampshire University**

[View Source Repository](https://github.com/koryg333/koryg333.github.io)

---

## Navigation
* [Professional Self-Assessment](#professional-self-assessment)
* [Code Review](#code-review)
* [Software Design & Engineering](#software-design-and-engineering)
* [Algorithms & Data Structures](#algorithms-and-data-structures)
* [Databases](#databases)

---

## Professional Self-Assessment

### Program Growth and Career Goals
TODO
### Core Competencies
TODO
## How These Artifacts Fit Together
TODO

[Back to Top ↑](#navigation)

---

## Code Review

### Video
[Watch Code Review on YouTube](https://www.youtube.com/watch?v=rfSTuRHjtSI)

[Back to Top ↑](#navigation)

---
## Software Design and Engineering

### Artifact Overview: CS 320: Project One
* **Original Code:** [View Original Folder](https://github.com/koryg333/koryg333.github.io/tree/main/Software%20Engineering%20and%20Design/original/CS320ProjectOne)
* **Enhanced Code:** [View Enhancement Folder](https://github.com/koryg333/koryg333.github.io/tree/main/Software%20Engineering%20and%20Design/enhancement/CS320ProjectOne)

![Project Screenshot](assets/images/cs320.png)

### Enhancement Narrative
The artifact chosen was Project One from CS320 (Software Testing Automation) for the Software Engineering and Design. This project involved developing three classes and their services (Contact, Appointment, and Task) that allowed for creating, updating, reading, and deleting different records. It was originally developed with Java and used object-oriented principles throughout the code, and diagrams were created showing the interaction between the services. It included a Contact, Appointment, and Task classes to represent individual records of specific objects and their own service classes to complete operations. JUnit was used for automated tests that verified the functionality and error handling and input validation of the application. It was created during my CS 320 course, which I took in April 2026. 

I selected this because I believed it was appropriate for what typical applications do behind the scenes, which are typically implemented by software engineers. I also chose this because it provides a strong foundation to make improvements while offering opportunities for architectural growth. The original implementation showcases my ability to ensure data integrity, by following the requirements of a class and validating character limits, null values, and unique IDs. It also shows that I can separate data models from service logic. Additionally, the accompanying JUnit tests demonstrate my ability to systematically verify requirements and catch edge-case bugs. I would also add that I implemented important integration testing, which shows that my database components work together. 

I had planned to meet the course outcomes 3, 4, and 5 when conceptualizing my enhancements. It supports course outcome 3 by replacing the original in-memory storage with a SQLite database, allowing data to persist between sessions and even when the application is turned off. Although relational database storage has certain concerns, like managing disk usage or database management, it addresses the issues with in-memory storage by keeping records safe even after application closes. Additionally, separating database operations into their own DAO classes allows for a clear separation between application logic and data access, which follows established practices in software engineering.

	My enhancement also supports course outcome 4 through the use of computer science and software development principles to use SQLite and applying JDBC. Implementing data-access classes and using JUnit to verify database operations shows my ability to apply Java tools to test how individual components function and whether they work with other parts of the code. By testing CRUD operations, service and DAO working together, and data persistence, I was able to verify that the application integrates these components and that they behave as intended and changes are shown in the database. 
	
	Lastly, my enhancement aligns with course outcome 5 by including modern software development practices, specifically database integration, separation of application responsibilities, and automated testing using Java tools. Introducing SQL type storage also requires consideration of security vulnerabilities, such as SQL injection. I faced this issue by using parameterized PreparedStatement queries and using input validation to prevent malicious inputs from affecting the database. Together, these improvements make this application more maintainable, consistent, and secure while demonstrating the ability to improve an existing project in terms of software engineering and design.
	
One of the most important things I learned was that transitioning an application from simplistic in-memory storage to a database involves more than just replacing a collection with a database. I had to consider how the service classes would interact with the database, how records would be retrieved or modified using database operations, and how information would stay consistent between database operations. Implementing separate DAO classes for each class helped me understand the importance of separating application logic from data access operations.

	Testing was another substantial part of the process. I expanded the original tests to include database operations, service and DAO integration, and validating data persistence. One challenge I had was adapting the original tests to the newer application and data access logic. Some tests were still checking original in-memory objects rather than verifying information from the SQLite database. This helped me understand that testing should account for changes in an application’s code, not just whether the original methods still exist.
	
	I also encountered issues configuring the SQLite JDBC module in Eclipse, which prevented the database tests from running. Once I resolved that, I focused on finding problems in the implementation and correcting the tests. I also had some tests that were failing, and even ones that had errors. This involved changing the test and application code, and ensuring the code was accurate or properly working before running the tests again. Overall, this project gave me an improved understanding of database persistence, DAO pattern, and integration testing. It also strengthened the importance of testing how components work together rather than just tests of individual methods.

[Back to Top ↑](#navigation)

---

## Algorithms and Data Structures

### Artifact Overview: CS 360 Project Two: Event Tracker Mobile App
* **Original Code:** [View Original Folder](https://github.com/koryg333/koryg333.github.io/tree/main/Data%20Structures%20and%20Algorithms/original/CS360ProjectTwo)
* **Enhanced Code:** [View Enhancement Folder](https://github.com/koryg333/koryg333.github.io/tree/main/Data%20Structures%20and%20Algorithms/enhancement/CS499MilestoneThreeEnhancement)

<img src="assets/images/cs360.png" alt="CS 360 Project Screenshot" width="500">

### Enhancement Narrative
The artifact I chose was Project One from CS360: Mobile Architecture and Programming. It was an Android Event Tracker application developed using Java and Android Studio. The application was designed to allow users to create accounts, sign in, and manage their scheduled events through a dashboard. It allows them to create, edit, view, and remove the events that users need to keep track of. It uses Android Fragments for navigating through the app, a Room database for persistent event storage, and a RecyclerView to display event records in an efficient manner. The original application also included authentication and a way for users to receive SMS reminders for upcoming events. It allowed me to learn and demonstrate knowledge that I learned while developing a mobile application, implementing database integration, and managing data.

	I selected this artifact because it already contained a database that kept and displayed a user’s events, but lacked useful features (searching, sorting, and filtering) that users would typically need from applications like this. As the number of events increases, a user finding a specific record or being able to organize them made it much harder for users to successfully use this application. This provided me an opportunity to improve the app’s data retrieval and organization using algorithms and data structures. The main parts demonstrating my improvements are the Quicksort implementation for organizing events alphabetically and chronologically, and binary search for searching for events by name. I also implemented filtering that allows users to narrow down events using particular dates or date ranges. Binary search provides logarithmic search complexity compared to linear search that examines records by themselves. To account for duplicate names, it also used iteration to retrieve more than one record rather than a single result. The application was improved by designing and developing a dedicated search and filter screen and integrating it within the dashboard. Users can organize events by specific names, and narrow down records based on dates. These changes make this application more useful as an event management tool while showing the use of algorithmic principles to improve retrieval and organization.
	
	In Module One, I planned to reach course outcomes 3, 4, and 5 with this enhancement. I have made progress towards these outcomes through the implementation of sorting, searching, and filtering functionality. The third outcome focuses on designing and evaluating solutions using algorithmic principles and computer science techniques. I added Quicksort and binary search to improve how events are sorted and retrieved. I also considered trade-offs with using these algorithms, especially the requirement to sort records before using binary search. The fourth outcome involves using computing techniques, skills, and tools to develop solutions. I demonstrated this by using Java development, Android components, and integrating the searching and filtering functionality with the existing database and interface. The fifth outcome focuses on creating a security mindset and anticipating flaws before they happen. While the primary purpose of this enhancement was improving the use of algorithms, I also considered input validation, edge-cases, and handling invalid search results to prevent errors. I believe there is still room to strengthen security in this application in different ways. My original outcome plan has not changed significantly. However, the enhancement has shown me how algorithmic principles and defensive programming can be used with existing applications.
	
	One of the most important things I have learned while enhancing this application was how to select the most fitting searching and sorting algorithms for a specific problem. Initially, understanding which algorithms to use and how they interact in an app was difficult. I learned that binary search requires an already sorted application, and that different sorting orders are needed depending on the way events are organized. I also had to account for duplicate event names, which required iteration to retrieve matching records. Another issue was integrating the functionality with the existing interface. Implementing the algorithms was only a small part of the process because the search and filter choices needed to communicate with the dashboard and update displayed events. Debugging navigation and applying changes required examining how fragments would talk to each other and ensuring criteria were applied through testing.
	
Overall, this enhancement showed me how to understand the relationship between algorithms and data structures, and how they relate to application functionality. I learned improving applications is not only about implementing algorithms with better time complexity. It also involves understanding the data itself, considering edge cases, and ensuring the existing application works correctly with the newer features. This experience has allowed me to improve and develop my understanding of data structures and algorithms, and how they can be useful in software development.

[Back to Top ↑](#navigation)

---

## Databases

### Artifact Overview: CS 465 Final Project: Travlr Full-Stack App
* **Original Code:** [View Original Folder](https://github.com/koryg333/koryg333.github.io/tree/main/Databases/original/travlr_original)
* **Enhanced Code:** [View Enhancement Folder](https://github.com/koryg333/koryg333.github.io/tree/main/Databases/enhancement/travlr_enhancement)

![Project Screenshot](assets/images/cs465.png)

### Enhancement Narrative
The artifact I selected is the Travlr Getaways web application, which I originally developed in CS465 Full-Stack Development I which I took this year. It is a full-stack application built using the MEAN stack which includes MongoDB for the database, Express.js for the backend, Angular for the administrator Single-Page Application, and Node.js for running JavaScript. The application provides a customer facing website for viewing trips and other related information (such as meals, rooms, or the news) and an administrative interface for managing trip information. I completed my enhancement for the artifact on November 29, 2026.

I selected this artifact because it shows my ability to work with different technologies to develop and improve a full-stack application. The original project already demonstrated skills in working with databases, developing the backend, API communication, and frontend development. I wanted to build on all those skills, but namely the database, by adding a page that could provide useful information beyond the trip management functionality. For the enhancement, I developed an analytics feature using MongoDB and its aggregation framework. It takes existing trip records and processes them to calculate useful statistics like the total number of trips, the average trip price, minimum and maximum trip prices, destination distribution, and monthly departure trends. I also created an API endpoint that returns this information as a JSON file which connects to an Angular dashboard page in the administrative SPA. The dashboard presents these analytics in summary cards and tables, making the information easier to comprehend using useful charts.

I met most of the course outcomes I planned to address during this enhancement. The work mostly fits course outcomes 2, 4, and 5. It supports outcome 2 (technical communication) by presenting database information using an Angular dashboard in a clean manner readable by any audience. It supports course outcome 4 by using algorithmic concepts through filtering data, converting data, grouping, sorting, and performing statistical calculations in the MongoDB aggregation pipeline. It supports outcome 5 by ensuring a read-only connection to the interface so that database records are not exploited and changed to ensure a security mindset. The enhancement also has a connection to outcome 3 because aggregation operations do not change data and preserve the existing records. However, I know that these operations are not the same as enforcing read-only permissions on the database. Although this benefits a security mindset by supporting data integrity, it does not fulfill outcome 3 completely because I did not implement database read-only permissions. I do not plan to make significant changes to the outcome-coverage, but the completed enhancement provides evidence for the outcomes I chose, though I would emphasize that I mostly accomplished outcomes 2, 4, and 5 the best.

While working on the enhancement, it helped me understand how parts of a full-stack application communicate with each other. I gained experience using MongoDB’s aggregation framework, specifically how several pipeline stages can filter, convert, group, and summarize information in the database. I also learned how to process and return those results through an API endpoint and display them in an easily readable manner. One of the main challenges was troubleshooting issues that occurred with developing the enhancements. For example, I encountered a Mongoose model registration error when the aggregation service tried to use a model before it was registered. I also had to fix an aggregation expression involving a dollar sign that MongoDB understood as a field path at first. On the frontend, I faced an Angular change-detection issue where the API response was received correctly, but the dashboard did not update to display the analytics. I resolved this by using Angular’s module that allows you to control when a component’s view is checked and updated, which marked the component for checking after the response was received. These challenges taught me that implementing different features involves more than just writing the components. I also need to understand how components in the backend interact with the frontend and how to troubleshoot these issues. Overall, this enhancement improved my confidence working with the database and how it interacts with the application. It also showed me how to expand on past work without having to completely redesign the application.

[Back to Top ↑](#navigation)
