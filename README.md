# E-commerce Mini Portal (Java + MySQL via XAMPP)

## Prereqs
- IntelliJ IDEA
- JDK 17+
- XAMPP (start **MySQL**)
- Maven (bundled with IntelliJ)

## Setup
1) Start XAMPP ➜ **MySQL**.
2) phpMyAdmin ➜ http://localhost/phpmyadmin ➜ SQL tab ➜ paste `schema.sql` and run.
3) Open this project in IntelliJ by opening `pom.xml`.
4) Wait for Maven to download dependencies.
5) If your MySQL has a password, edit `src/main/java/app/DB.java` (USER/PASS).
6) Run `app.Main`.

### Default admin login
- Email: `admin@shop.com`
- Password: `admin123`

### Features
- **Customer:** Sign up, log in, browse products, add to cart, checkout (orders reduce stock), view past orders.
- **Admin:** Add new products, restock existing items.

### Notes
- Desktop app using Java Swing (no web server).
- Demo-only: no payments; passwords are plaintext.
