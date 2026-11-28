# Doctor Appointment Scheduler

A simple Java console project to book and cancel doctor appointments. It blocks double booking of the same slot. Data is saved in a MySQL database using JDBC.

## Features
- Show the list of doctors
- Show free slots of a doctor on a date
- Book an appointment
- Cancel an appointment by ID
- Show all appointments
- Show appointments of one patient
- Double booking of the same doctor, date and time is blocked

## Tech Used
- Java (OOP, Collections, Exception Handling)
- JDBC
- MySQL

## Project Files
- **Main.java**: Menu of the program. Run this file.
- **AppointmentService.java**: Main logic to book, cancel and show appointments (JDBC queries).
- **DBConnection.java**: Connects Java to MySQL.
- **Doctor.java**: Doctor data (id, name, speciality, slots).
- **SlotAlreadyBookedException.java**: Error when the slot is already booked.
- **AppointmentNotFoundException.java**: Error when the appointment ID is wrong.
- **DoctorNotFoundException.java**: Error when the doctor ID is wrong.
- **schema.sql**: Creates the database, tables and sample doctors.

## How Double Booking Is Blocked
1. Before booking, the code checks the database with `SELECT COUNT(*)` for the same doctor, date and time.
2. The table also has a `UNIQUE (doctor_id, appt_date, appt_time)` rule, so MySQL itself rejects a duplicate.

## How to Run
1. Install MySQL and Java (JDK).
2. Run `schema.sql` in MySQL to create the database and tables.
3. Open `DBConnection.java` and put your MySQL username and password.
4. Download the MySQL Connector/J jar and keep it in the project folder.
5. Compile and run (Windows):
```
javac *.java
java -cp ".;mysql-connector-j-8.x.x.jar" Main
```
On Mac or Linux, use `:` instead of `;`.

## Concepts Practiced
- Classes and objects, encapsulation
- Custom exceptions and try/catch
- JDBC: Connection, PreparedStatement, ResultSet
- try-with-resources
- SQL: SELECT, INSERT, DELETE, JOIN, UNIQUE constraint

## Future Improvements
- Date format validation
- Patient login
- Convert to Spring Boot REST APIs
