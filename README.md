# OOP-ASSIGNMENT-3
OOP ASSIGNMENT 3
# ☕ Kopi Senja — Java GUI Coffee Ordering System

Kopi Senja is a Java Swing desktop application for ordering drinks at a café. It was developed for **Object-Oriented Programming Assignment 3** and upgrades the console-based system from Assignment 2 into a full **Graphical User Interface (GUI)** with event handling and polymorphism.

## Features
- Clickable drink menu (sold-out drinks are disabled)
- Customise size, temperature and quantity
- Coffee options: espresso shots and milk type
- Non-coffee options: sweetness level and topping
- Live price and preparation preview
- Add and remove drinks from the order table
- 10% member discount and loyalty points
- Dine-in or takeaway (+RM0.50 per cup)
- Cash (with change) or E-Wallet payment
- Customer receipt with masked phone number
- Barista ticket with preparation steps for each drink
- Input validation and confirmation before clearing an unpaid order

## Polymorphism
| Requirement | Where it is used |
|---|---|
| Method overriding | `CoffeeDrink` and `NonCoffeeDrink` override `calculateUnitPrice()`, `prepareDrink()` and the option methods from `Drink` |
| Common interface | `Drink` implements `DrinkPreparation` |
| Polymorphic reference | `Drink[] menu` in `createMenu()` and `Drink drink = menu[selectedIndex].makeCopy();` in `createChosenDrink()` |
| Called from a GUI event | `updatePreview()` runs when a drink or option is changed and calls `calculateTotalPrice()` and `prepareDrink()` |

The same method calls give different results for each drink type:
- **CoffeeDrink:** `[ESPRESSO BAR]` preparation, plus shot and oat milk charges
- **NonCoffeeDrink:** `[DRINK STATION]` preparation, plus topping charge
- **Drink:** `[COUNTER]` preparation (Mineral Water)

## GUI Components
`JFrame`, `JPanel`, `JLabel`, `JTextField`, `JButton`, `JToggleButton`, `JCheckBox`, `JRadioButton`, `JComboBox`, `JSpinner`, `JTable`, `JTextArea`, `JTabbedPane`

## Java Classes
| File | Description |
|---|---|
| `DrinkPreparation.java` | Interface with `prepareDrink()` and `calculateUnitPrice()` |
| `Drink.java` | Base class for all drinks |
| `CoffeeDrink.java` | Derived class for coffee drinks |
| `NonCoffeeDrink.java` | Derived class for non-coffee drinks |
| `Customer.java` | Customer details, discount and loyalty points |
| `Order.java` | Ordered drinks, totals and barista ticket |
| `Payment.java` | Cash and E-Wallet payment (method overloading) |
| `Receipt.java` | Builds the receipt text |
| `KopiSenjaGUI.java` | Main window, GUI components and event handlers |
| `KopiSenjaMain.java` | Starts the application |

## Changes from Assignment 2
- Replaced the `Scanner` console menu with a Java Swing GUI
- `prepareDrink()`, the receipt and the barista ticket now return text to display in the window
- Added option methods so each drink type supplies its own customisation choices
- Menu now shows the actual price charged, including default milk or topping
- `Customer` and `Payment` were reused without changes

## How to Run
**Requirement:** Java 8 or newer

**Using the terminal**
1. Download or clone this repository.
2. Open a terminal in the folder containing the `.java` files.
3. Run:
   ```
   javac *.java
   java KopiSenjaMain
   ```

**Using an IDE** (VS Code, IntelliJ, NetBeans or Eclipse)
1. Open the project folder.
2. Run `KopiSenjaMain.java`.

## Course Information
- **Course:** Object-Oriented Programming (CCS20704)
- **Assignment:** Assignment 3 — Polymorphism and GUI Programming
- **Lecturer:** Dr. Jamal Abdullahi
- **Semester:** September 2026
- **University:** Management & Science University (MSU)

## Group Members
- Safana Mariyam binti Haja Maideen
- Dhiya Zulaikha binti Zulhailmy
