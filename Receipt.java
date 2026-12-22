// ADDITIONAL CLASS 4 - builds the receipt.
// A3: it returns the receipt as text so the GUI can show it in a JTextArea.
// It does not change any data (e.g. it does not add points),
// so showing the receipt twice will not cause problems.
public class Receipt {

    private static final String LINE = "------------------------------------------\n";

    private String shopName;

    public Receipt(String shopName) {
        this.shopName = shopName;
    }

    public String getShopName() {
        return shopName;
    }

    public void setShopName(String shopName) {
        this.shopName = shopName;
    }

    public String getReceiptText(Order order, Payment payment) {
        Customer customer = order.getCustomer();

        String text = "                " + shopName + "\n" + LINE;
        text = text + "Order    : " + order.getOrderID() + " (" + order.getOrderType() + ")\n";
        text = text + "Customer : " + customer.getCustomerName() + "\n";
        text = text + "Phone    : " + customer.getHiddenPhone() + "\n" + LINE;

        for (int i = 0; i < order.getCount(); i++) {
            Drink drink = order.getDrink(i);
            text = text + makeLine(drink.getQuantity() + " x " + drink.getDrinkName(),
                    drink.calculateTotalPrice());
            text = text + "    " + drink.getSize() + ", " + drink.getTemperature() + "\n";
            // Show the extra options, if this type of drink has any.
            String[] labels = drink.getOptionLabels();
            for (int j = 0; j < labels.length; j++) {
                text = text + "    " + labels[j] + ": " + drink.getOptionValue(j) + "\n";
            }
        }

        text = text + LINE + makeLine("Subtotal", order.calculateSubtotal());
        if (customer.isMember()) {
            text = text + makeLine("Member discount (10%)", -order.calculateDiscount());
        }
        if (order.getOrderType().equals("Takeaway")) {
            text = text + makeLine("Takeaway cups", order.calculateTakeawayFee());
        }
        text = text + makeLine("TOTAL", order.calculateTotal());
        text = text + makeLine("Paid by " + payment.getMethod(), payment.getAmountPaid());
        if (payment.getMethod().equals("Cash")) {
            text = text + makeLine("Change", payment.getChange());
        }
        if (customer.isMember()) {
            text = text + "Loyalty points earned: " + customer.getLoyaltyPoints() + "\n";
        }
        return text + LINE + "    Thank you for visiting " + shopName + "!\n";
    }

    // One line with the name on the left and the price on the right.
    private String makeLine(String name, double amount) {
        return String.format("%-31s RM%8.2f%n", name, amount).replace("\r\n", "\n");
    }
}
