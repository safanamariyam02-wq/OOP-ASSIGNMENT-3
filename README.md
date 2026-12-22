# Kopi Senja - Java GUI Ordering System (Assignment 3)

GUI version of the Assignment 2 console system, built with Java Swing.

## How to run
1. Put all `.java` files in one folder (or the `src` folder of your IDE project).
2. Run `KopiSenjaMain.java`.

From a terminal: `javac *.java` then `java KopiSenjaMain`. Needs Java 8 or newer.

## Changes from Assignment 2
| File | Change |
|---|---|
| KopiSenjaGUI.java | New. The window and all event handlers |
| KopiSenjaMain.java | Opens the window; the Scanner menu is gone |
| DrinkPreparation, Drink, CoffeeDrink, NonCoffeeDrink | `prepareDrink()` returns a String; new option methods |
| Order.java | `setOrderType()`, `getBaristaTicket()` |
| Receipt.java | `getReceiptText()` returns a String |
| Customer.java, Payment.java | No change |
