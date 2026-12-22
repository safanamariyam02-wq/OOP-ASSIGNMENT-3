// Common interface for all drinks.
// Every drink must have these two methods, but each type of drink
// can write them in its own way (polymorphism).
public interface DrinkPreparation {
    String prepareDrink();   // A3: returns text so the GUI can show it
    double calculateUnitPrice();
}
