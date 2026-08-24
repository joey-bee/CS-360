# CS-360
CS-360 

Inventory Application - Project Reflection

App Summary and Goals
The Inventory Application is an Android mobile application used by small businesses and warehouse owners to monitor merchandise stock levels in real time. Its fundamental challenge was the manual, spreadsheet-centric approach to inventory management that was both time-consuming and prone to human error – users wanted a lightweight mobile solution that enabled them to quickly add products, make adjustments in real time, and get instant alerts when stock was running low.
Specific user needs the app was built to satisfy:
•	Secure, personalized access so that only authorized staff can view or modify inventory.
•	Easy and frictionless adding of items with name and starting count.
•	Instant increment and decrement controls so quantity changes require the fewest possible taps.
•	Visual out-of-stock indicators to easily identify problems without having to read numbers.
•	Automated SMS notification to a manager when an item is running low, without any follow-up from the manager.
Screens, Features, and User-Centered Design
Four screens were developed, one each for each of the following user tasks:
Login Screen: Offers a "Log In" and "Create New Account" button on one page, rather than having to register separately. Empty submission is prevented due to input validation, and a clear toast message provides the user with information on what went wrong if they entered incorrect credentials or username or if they left the field blank.
SMS Permission Screen: This screen is displayed during the login process and right before the main screen, showing the user the reason for accessing SMS before the following screen. A "Not now" option allows you to skip - the app works perfectly even without the permission. Respects user autonomy and is in line with Android best practices for dangerous permissions.
Inventory Grid Screen: Main screen has a RecyclerView list that shows all the items, along with their name and current quantity, and status badge (green "In Stock" / red "Out of Stock"). Staff can update the count on each row using the + and - buttons provided. One-tap addition of a new item is achieved with a Floating Action Button in the corner. There are no negative quantities, eliminating a whole class of data entry errors.
Add Item Screen: Simple form containing only name and quantity. Staff can use a placeholder for a product that is not yet received; an empty quantity field for that will return a zero value. The Cancel button goes back to the grid without saving, just as a dismissible dialog does.
The designs considered the user throughout, minimizing the amount of cognitive work required at each step: labels and icons explain each and every action; button colors indicate the stock's health without needing to be read aloud by a number; content descriptions provide access to every button on the screen to assist screen readers. The designs were successful because all of the features have direct links to user needs, not for technical novelty only.
Coding Approach and Strategies
This approach to development was layered and based on separation of concerns:
Single Database Helper: All SQL was stored in a single DatabaseHelper class. No activity wrote SQL directly – all called named methods (addItem, updateQuantity, deleteItem). This allowed the database logic to be easily readable, easily tested separately to the UI and changeable without affecting the UI code.
Immutable Model Object (InventoryItem): Data transfer between UI and database was done via a simple java class. Keeping the model immutable (final fields, no setters) prevented accidental mutation in the adapter and made the flow of data predictable and easy to reason about.
onResume Refresh Pattern: Instead of sending Data between the Activities through Intents, the inventory screen should update from the database each time it is visible (onResume). This way, the grid always stays in sync with persistent state, no matter how the user navigates back from the add-item screen.
Permission Guard at the Point of Use
The notifyOutOfStock method checked the runtime permission each time it was called, not caching a flag. It is OK to use the Android pattern as the user can remove the permissions from Settings while the app is in use. These principles – centralized data access, immutable models, refreshing state on resume, checking permissions at the point of use – apply to any future Android project and generalize to any platform where clean data flow and runtime authorization is required.
Testing Approach and Findings
Testing covered multiple levels:
Manual Functional Testing
For each major change (account creation, login with incorrect credentials, permission for SMS, permission denied, adding/removing items, increasing/decreasing numbers, checking the zero-floor guard, deleting items), each user flow was walked through on an emulator. Fixed a bug that presented a User Experience issue where newly added items would not show up when returning from AddItemActivity without onResume reloading.
Edge-Case Input Testing
Form submissions without input were tested in all of the input screens to ensure the validation guards. Tapping the decrement button rapidly was tested to confirm the Math.max(0, ...) floor prevented negative quantities from being written to the database.
Unit Test Baseline
The project contains an ExampleUnitTest as a starting scaffold. While the test suite is minimal, having it in place establishes the test infrastructure so that individual DatabaseHelper methods can be unit-tested with Robolectric in future iterations without restructuring the project. Testing is essential because it brings to light problems that can't be seen when developing, such as the fringe around state management & permission handling that isn't seen in the happy path. This process uncovered the data-refresh-onResume requirement, which ended up being a fundamental architectural choice.
Innovation to Overcome a Challenge
The biggest hurdle was the creation of the SMS alert feature, which not only adhered to Android's runtime permission model but also maintained a positive user experience for those who declined the permission. 
The initial sketches needed SMS permission to go beyond the permission screen. The issue with this is that it would make it seem like the permission was required, which is explicitly against Android guidelines. An innovation in this case was a three-part solution: (1) an explanation screen that contextualizes the request before presenting the system dialog; (2) a "Not now" skip path that bypasses the system dialog and goes straight to the inventory screen; and (3) a silent guard in notifyOutOfStock that skips the system dialog if permission was refused, as the rest of the app is unchanged.
This meant rethinking the navigation flow and adding SmsPermissionActivity as an intermediate screen between login and the main screen. The end result is an application that is fully functional for everyone and provides additional functionality only when given explicit consent to use that feature.
Component Demonstrating Knowledge and Skill
I applied the most knowledge in the DatabaseHelper class. It required:
•	Creating a relational schema and proper data types with two tables.
•	Using the query() and update() methods in the Android API to write safe, parameterized queries to avoid SQL injection.
•	Correctly managing the lifecycle of the SQLiteOpenHelper (onCreate / onUpgrade) to ensure that the database is created once and upgraded properly.
•	Providing a clean API for clients to connect to (addItem, getAllItems, updateQuantity, deleteItem, checkUser, addUser, userExists) which separates all actions from raw SQL.
•	Returning a typed List<InventoryItem> from getAllItems instead of a raw Cursor, so that the UI layer is never burdened with database internals.
