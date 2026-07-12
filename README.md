# 🍽️ FoodExpress — Online Food Ordering System
## ✨ Features

- **Multi-restaurant browsing** — search/browse 6 seeded restaurants across
  cuisines (North Indian, Chinese, Pizza, South Indian, Burgers, Bakery),
  each with its own menu.
- **Authentication** — secure registration & login. Passwords are never
  stored in plain text: each account gets a random salt, and the password
  is hashed with SHA-256(password + salt) before it touches the database.
- **Shopping cart** — add/remove items, adjust quantities, live subtotal.
  (Matches real apps: switching restaurants clears the cart.)
- **Checkout & simulated payment gateway** — choose Card, UPI, or Cash on
  Delivery. A short "processing" animation runs, then a fake transaction
  ID is generated. **No real payment network is used and no real money
  moves** — this is a safe classroom/demo simulation.
- **Automatic bill/receipt generation** — a formatted receipt is shown
  after every order and can be saved to a `.txt` file.
- **Order tracking** — customers can view order history and see a visual
  progress tracker (Placed → Preparing → Out for Delivery → Delivered).
- **Admin panel** — a separate role can log in to:
  - Add / edit / delete restaurants
  - Add / edit / delete menu items per restaurant
  - View all orders and update their delivery status
- **Modern UI** — custom-painted rounded cards, buttons and text fields,
  a warm red/orange food-delivery color palette, and a card-based
  restaurant browsing layout (no external UI library required).

---

## 🧱 Tech Stack

| Layer      | Technology                              |
|------------|------------------------------------------|
| Frontend   | Java Swing (pure JDK, no external UI libs) |
| Backend    | Plain Java (DAO pattern, JDBC)          |
| Database   | MySQL 5.7+/8.x                          |
| Language   | Java 11+ (tested with Java 21)          |

---

## 📁 Project Structure

```
FoodExpress/
├── FoodExpress.jar        ← pre-built, ready to run
├── db.properties          ← EDIT THIS with your MySQL credentials
├── lib/                    ← place mysql-connector-j.jar here (see below)
├── sql/schema.sql          ← run this once to create the database
├── run.sh / run.bat        ← double-click / execute to launch the app
├── build.sh / build.bat    ← recompiles from source if you edit the code
└── src/                    ← full Java source code
    └── com/foodapp/
        ├── Main.java
        ├── config/         (DB connection handling)
        ├── model/           (User, Restaurant, MenuItem, Order, Cart...)
        ├── dao/             (JDBC data-access classes)
        ├── util/            (security, session, UI theme, receipt gen.)
        └── ui/              (all Swing screens, ui/admin for admin panel)
```

---

## 🚀 Setup Instructions

### 1. Install prerequisites
- **Java JDK 11 or newer** (`java -version` / `javac -version` to check)
- **MySQL Server** (5.7+ or 8.x), running locally or reachable over network

### 2. Create the database
Open a MySQL client (MySQL Workbench, `mysql` CLI, phpMyAdmin, etc.) and run
the script in `sql/schema.sql`. For example, from a terminal:

```bash
mysql -u root -p < sql/schema.sql
```

This creates the `food_ordering_system` database with all tables and
seed data: **6 restaurants, ~36 menu items, and one admin account.**

### 3. Download the MySQL JDBC driver
The driver (MySQL Connector/J) can't be bundled in this zip because of
its own license terms — it's a one-time 3 MB download:

1. Go to https://dev.mysql.com/downloads/connector/j/
2. Choose "Platform Independent" → download the ZIP/TAR archive
3. Extract the file named like `mysql-connector-j-9.x.x.jar`
4. Copy it into this project's `lib/` folder and **rename it to**
   `mysql-connector-j.jar` (so the path is `lib/mysql-connector-j.jar`)

(A `lib/PUT_MYSQL_CONNECTOR_JAR_HERE.txt` file repeats these steps.)

### 4. Configure your database connection
Open `db.properties` in a text editor and set your MySQL username/password:

```properties
db.url=jdbc:mysql://localhost:3306/food_ordering_system?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true
db.user=root
db.password=YOUR_MYSQL_PASSWORD
```

### 5. Run the app
- **Windows:** double-click `run.bat`
- **Mac/Linux:** run `./run.sh` in a terminal (or `java -jar FoodExpress.jar`)

If you ever change the Java source code in `src/`, run `build.sh` /
`build.bat` first to recompile before running again.

---

## 🔑 Demo Login Credentials

| Role     | Email                     | Password  |
|----------|----------------------------|-----------|
| Admin    | admin@foodexpress.com     | admin123  |
| Customer | *(register a new account)* | *(you choose)* |

---

## 💳 About the "Payment Gateway"

This project **simulates** a payment gateway rather than integrating a
real one (Razorpay, Stripe, etc.), which is the standard, safe approach
for a student/academic project — real gateways require a registered
business account, live API keys, and would let you (accidentally or not)
move real money. The simulation:

- Lets you pick Card / UPI / Cash-on-Delivery
- Runs a short "processing" animation
- Generates a realistic-looking transaction ID
- Marks the order as PAID (or PENDING for Cash on Delivery)

If you later want to wire in a **real** sandbox gateway (e.g. Razorpay
Test Mode or Stripe Test Mode), the `PaymentFrame.java` class is the
single place to swap the simulated logic for an actual API call.

---

## 🛠️ Troubleshooting

- **"MySQL JDBC Driver not found"** → you skipped step 3; make sure
  `lib/mysql-connector-j.jar` exists (exact filename).
- **"Communications link failure" / connection refused** → MySQL isn't
  running, or the host/port in `db.properties` is wrong.
- **"Access denied for user"** → wrong username/password in
  `db.properties`.
- **Unknown database 'food_ordering_system'** → you skipped step 2;
  run `sql/schema.sql` against your MySQL server first.

---

Enjoy building on top of FoodExpress! The codebase is deliberately kept
to plain JDK + JDBC (no Maven/Gradle, no external UI kit) so it's easy
to read, present, and extend for a college project or portfolio piece.

---

## 🩹 What was fixed

### 1. "Database error: Communications link failure" on login
This wasn't a bug in the Java code — it means the app couldn't reach a
MySQL server at all. It happens for one of three reasons:
1. **MySQL isn't installed/running** on your machine.
2. **`sql/schema.sql` was never run**, so the `food_ordering_system`
   database doesn't exist yet.
3. **`db.properties` still has the placeholder** `YOUR_MYSQL_PASSWORD`
   instead of your real MySQL root password.

This app talks to a real database — there's no way around setting one
up locally. Steps 1–4 in **🚀 Setup Instructions** above are not
optional; once MySQL is running, the schema is loaded, the connector
jar is in `lib/`, and `db.properties` has your real password, login
works immediately (verified end-to-end against a live MySQL-compatible
server while preparing this build — admin login, restaurant/menu
browsing, and DB writes all confirmed working).

### 2. Windows opening small instead of maximized
Every screen (`LoginFrame`, `DashboardFrame`, `CartFrame`,
`CheckoutFrame`, `PaymentFrame`, `OrderSuccessFrame`, `MyOrdersFrame`,
`RegisterFrame`, `MenuFrame`, `AdminDashboard`) only called
`setSize(...)`, so it always opened at a fixed pixel size no matter
your monitor. Each frame now also calls
`setExtendedState(JFrame.MAXIMIZED_BOTH)`, so every screen opens full
screen consistently, with the old fixed size kept as a sensible
minimum if the window is ever un-maximized.

### 3. Emoji showing as little squares (□) instead of icons
Java Swing draws text with a single font, and the app's UI font
("Segoe UI") doesn't contain glyphs for emoji like 🍽️ or 🛒 — so
instead of falling back to another font like a browser would, Swing
just draws an empty box. A new helper,
`com.foodapp.util.EmojiText`, wraps label/button text in lightweight
HTML and marks just the emoji characters with whichever emoji font
your OS actually ships (Segoe UI Emoji on Windows, Apple Color Emoji
on macOS, Noto Color Emoji on most Linux desktops), while the rest of
the text keeps using the app's normal theme font. All ~20 spots in the
UI that use emoji (logo, cart/orders/logout buttons, ratings, delivery
time, veg/non-veg dots, order-status checklist, payment icons, admin
tabs, etc.) now go through this helper.

