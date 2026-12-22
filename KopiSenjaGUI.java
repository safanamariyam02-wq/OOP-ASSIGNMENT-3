import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Insets;
import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.JToggleButton;
import javax.swing.SpinnerNumberModel;
import javax.swing.UIManager;
import javax.swing.table.DefaultTableModel;

// GUI CLASS (Assignment 3) - the Kopi Senja ordering window.
// It replaces the Scanner menu from Assignment 2. All prices and rules are
// still in Drink, Order, Customer and Payment; this class only handles
// the screen and the events.
public class KopiSenjaGUI extends JFrame {

    // ---------- Colours and fonts ----------
    private static final Color COFFEE = new Color(62, 39, 35);
    private static final Color SUNSET = new Color(191, 84, 32);
    private static final Color CREAM = new Color(251, 245, 236);
    private static final Color SELECTED = new Color(245, 205, 160);
    private static final Color ERROR = new Color(176, 32, 32);
    private static final Color SUCCESS = new Color(30, 110, 60);
    private static final Font NORMAL = new Font(Font.SANS_SERIF, Font.PLAIN, 13);
    private static final Font BOLD = new Font(Font.SANS_SERIF, Font.BOLD, 14);
    private static final Font RECEIPT_FONT = new Font(Font.MONOSPACED, Font.PLAIN, 13);

    // ---------- Data ----------
    private Drink[] menu = createMenu();
    private int selectedIndex = 0;         // which drink on the menu is selected
    private int orderNumber = 1001;
    private Customer customer;
    private Order order;
    private Receipt receipt = new Receipt("KOPI SENJA");
    private boolean paid = false;
    private boolean loading = false;       // true while the code itself fills the boxes

    // ---------- Customer components ----------
    private JTextField txtName = new JTextField(14);
    private JTextField txtPhone = new JTextField(11);
    private JCheckBox chkMember = new JCheckBox("Member (10% off)");
    private JRadioButton radDineIn = new JRadioButton("Dine-in", true);
    private JRadioButton radTakeaway = new JRadioButton("Takeaway (+RM0.50 per cup)");

    // ---------- Drink components ----------
    private JToggleButton[] btnDrinks = new JToggleButton[menu.length];
    private JComboBox<String> cboSize = new JComboBox<>(new String[] {"Small", "Medium", "Large"});
    private JRadioButton radHot = new JRadioButton("Hot");
    private JRadioButton radIced = new JRadioButton("Iced", true);
    private JLabel[] lblOptions = {new JLabel(), new JLabel()};
    private JComboBox<String> cboOption1 = new JComboBox<>();
    private JComboBox<String> cboOption2 = new JComboBox<>();
    private JSpinner spnQuantity = new JSpinner(new SpinnerNumberModel(1, 1, 20, 1));
    private JTextArea txtPreview = new JTextArea(3, 30);
    private JLabel lblPrice = new JLabel();
    private JButton btnAdd = new JButton("Add to order");

    // ---------- Order and payment components ----------
    private DefaultTableModel tableModel = new DefaultTableModel(
            new String[] {"Drink", "Qty", "RM"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;   // the customer can only look at the table
        }
    };
    private JTable tblOrder = new JTable(tableModel);
    private JButton btnRemove = new JButton("Remove selected");
    private JLabel lblSubtotal = new JLabel();
    private JLabel lblDiscount = new JLabel();
    private JLabel lblTakeaway = new JLabel();
    private JLabel lblTotal = new JLabel();
    private JRadioButton radCash = new JRadioButton("Cash", true);
    private JRadioButton radEWallet = new JRadioButton("E-Wallet");
    private JTextField txtCash = new JTextField(7);
    private JButton btnPay = new JButton("Pay now");
    private JButton btnNew = new JButton("New order");
    private JTextArea txtReceipt = new JTextArea();
    private JTextArea txtBarista = new JTextArea();
    private JTabbedPane tabs = new JTabbedPane();
    private JLabel lblStatus = new JLabel();

    public KopiSenjaGUI() {
        setTitle("Kopi Senja Ordering System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        UIManager.put("ToggleButton.select", SELECTED);

        JPanel centre = new JPanel(new GridLayout(1, 2, 12, 0));
        centre.setBackground(CREAM);
        centre.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
        centre.add(createDrinkPanel());
        centre.add(createTabs());

        lblStatus.setFont(BOLD);
        lblStatus.setOpaque(true);
        lblStatus.setBackground(Color.WHITE);
        lblStatus.setBorder(BorderFactory.createEmptyBorder(8, 14, 8, 14));

        setLayout(new BorderLayout());
        add(createTopPanel(), BorderLayout.NORTH);
        add(centre, BorderLayout.CENTER);
        add(lblStatus, BorderLayout.SOUTH);

        addListeners();
        startNewOrder();

        setSize(1080, 690);
        setMinimumSize(new Dimension(1000, 660));
        setLocationRelativeTo(null);   // middle of the screen
    }

    // The menu is a Drink[] array holding three different types of object.
    private static Drink[] createMenu() {
        return new Drink[] {
            new CoffeeDrink("D001", "Iced Latte", 12.00, "Iced", true, 1, "Fresh Milk"),
            new CoffeeDrink("D002", "Cappuccino", 10.00, "Hot", true, 1, "Fresh Milk"),
            new CoffeeDrink("D003", "Americano", 8.00, "Iced", false, 1, "No Milk"),
            new CoffeeDrink("D004", "Gula Melaka Latte", 13.50, "Iced", true, 1, "Oat Milk"),
            new NonCoffeeDrink("D005", "Chocolate", 11.00, "Iced", true, 75, "Cream"),
            new NonCoffeeDrink("D006", "Matcha Latte", 13.00, "Iced", true, 50, "None"),
            new NonCoffeeDrink("D007", "Teh Tarik", 6.50, "Hot", true, 100, "None"),
            new Drink("D008", "Mineral Water", 3.00, "Medium", "Iced", 1, true)
        };
    }

    // =====================================================================
    // PART 1: BUILDING THE SCREEN
    // =====================================================================

    // Shop name and customer details.
    private JPanel createTopPanel() {
        JLabel title = new JLabel("KOPI SENJA");
        title.setFont(new Font(Font.SERIF, Font.BOLD, 26));
        title.setForeground(SELECTED);
        JPanel titlePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 14, 8));
        titlePanel.setBackground(COFFEE);
        titlePanel.add(title);

        groupButtons(radDineIn, radTakeaway);
        JPanel customerPanel = createRow(new JLabel("Name"), txtName, new JLabel("Phone"),
                txtPhone, chkMember, radDineIn, radTakeaway);
        customerPanel.setBorder(BorderFactory.createEmptyBorder(6, 8, 0, 8));

        JPanel top = new JPanel(new BorderLayout());
        top.add(titlePanel, BorderLayout.NORTH);
        top.add(customerPanel, BorderLayout.CENTER);
        return top;
    }

    // Left side: choose a drink and customise it.
    private JPanel createDrinkPanel() {
        JPanel menuPanel = new JPanel(new GridLayout(0, 2, 6, 6));
        menuPanel.setBackground(CREAM);
        ButtonGroup drinkGroup = new ButtonGroup();
        for (int i = 0; i < menu.length; i++) {
            btnDrinks[i] = createDrinkButton(menu[i]);
            drinkGroup.add(btnDrinks[i]);
            menuPanel.add(btnDrinks[i]);
        }

        groupButtons(radHot, radIced);
        JPanel form = new JPanel(new GridLayout(0, 2, 6, 5));
        form.setBackground(CREAM);
        form.add(new JLabel("Size"));
        form.add(cboSize);
        form.add(new JLabel("Temperature"));
        form.add(createRow(radHot, radIced));
        form.add(lblOptions[0]);
        form.add(cboOption1);
        form.add(lblOptions[1]);
        form.add(cboOption2);
        form.add(new JLabel("Quantity"));
        form.add(spnQuantity);

        setUpTextArea(txtPreview, NORMAL);
        txtPreview.setBorder(BorderFactory.createTitledBorder("How we make it"));
        lblPrice.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 18));
        lblPrice.setForeground(SUNSET);
        styleButton(btnAdd, SUNSET);

        JPanel addRow = new JPanel(new BorderLayout());
        addRow.setBackground(CREAM);
        addRow.add(lblPrice, BorderLayout.WEST);
        addRow.add(btnAdd, BorderLayout.EAST);

        JPanel bottom = new JPanel(new BorderLayout(0, 8));
        bottom.setBackground(CREAM);
        bottom.add(form, BorderLayout.NORTH);
        bottom.add(txtPreview, BorderLayout.CENTER);
        bottom.add(addRow, BorderLayout.SOUTH);

        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setBackground(CREAM);
        panel.add(menuPanel, BorderLayout.CENTER);
        panel.add(bottom, BorderLayout.SOUTH);
        return panel;
    }

    private JToggleButton createDrinkButton(Drink drink) {
        // calculateUnitPrice() is used here, not getPrice(), so the price on the
        // menu already includes the default milk or topping.
        String text = String.format("RM%.2f", drink.calculateUnitPrice());
        if (!drink.isAvailable()) {
            text = "SOLD OUT";
        }
        JToggleButton button = new JToggleButton("<html><center><b>" + drink.getDrinkName()
                + "</b><br>" + text + "</center></html>");
        button.setFont(NORMAL);
        button.setBackground(Color.WHITE);
        button.setFocusPainted(false);
        button.setEnabled(drink.isAvailable());
        button.setToolTipText(drink.getDrinkType() + " - " + drink.checkAvailability());
        return button;
    }

    // Right side: three tabs.
    private JTabbedPane createTabs() {
        setUpTextArea(txtReceipt, RECEIPT_FONT);
        setUpTextArea(txtBarista, RECEIPT_FONT);
        tabs.setFont(NORMAL);
        tabs.addTab("Order", createOrderPanel());
        tabs.addTab("Receipt", new JScrollPane(txtReceipt));
        tabs.addTab("Barista", new JScrollPane(txtBarista));
        return tabs;
    }

    private JPanel createOrderPanel() {
        tblOrder.setFont(NORMAL);
        tblOrder.setRowHeight(26);
        tblOrder.setSelectionBackground(SELECTED);
        tblOrder.setSelectionForeground(Color.BLACK);
        tblOrder.getColumnModel().getColumn(0).setPreferredWidth(360);
        tblOrder.getColumnModel().getColumn(1).setPreferredWidth(40);
        tblOrder.getColumnModel().getColumn(2).setPreferredWidth(60);

        lblTotal.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 20));
        lblTotal.setForeground(SUNSET);
        JPanel totals = new JPanel(new GridLayout(0, 1, 0, 2));
        totals.setBackground(CREAM);
        totals.add(createRow(btnRemove));
        totals.add(lblSubtotal);
        totals.add(lblDiscount);
        totals.add(lblTakeaway);
        totals.add(lblTotal);

        groupButtons(radCash, radEWallet);
        styleButton(btnRemove, COFFEE);
        styleButton(btnPay, SUNSET);
        styleButton(btnNew, COFFEE);

        JPanel payment = new JPanel(new GridLayout(0, 1));
        payment.add(createRow(radCash, new JLabel("RM"), txtCash, radEWallet));
        payment.add(createRow(btnPay, btnNew));

        JPanel bottom = new JPanel(new BorderLayout(0, 4));
        bottom.setBackground(CREAM);
        bottom.add(totals, BorderLayout.CENTER);
        bottom.add(payment, BorderLayout.SOUTH);

        JPanel panel = new JPanel(new BorderLayout(0, 6));
        panel.setBackground(CREAM);
        panel.setBorder(BorderFactory.createEmptyBorder(8, 8, 4, 8));
        panel.add(new JScrollPane(tblOrder), BorderLayout.CENTER);
        panel.add(bottom, BorderLayout.SOUTH);
        return panel;
    }

    // ---------- Small helpers for building the screen ----------

    private JPanel createRow(Component... components) {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 2));
        row.setBackground(CREAM);
        for (Component component : components) {
            if (component instanceof JRadioButton || component instanceof JCheckBox) {
                component.setBackground(CREAM);
            }
            row.add(component);
        }
        return row;
    }

    // Only one radio button in a group can be selected.
    private void groupButtons(JRadioButton first, JRadioButton second) {
        ButtonGroup group = new ButtonGroup();
        group.add(first);
        group.add(second);
    }

    private void styleButton(JButton button, Color colour) {
        button.setFont(BOLD);
        button.setBackground(colour);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
    }

    private void setUpTextArea(JTextArea area, Font font) {
        area.setFont(font);
        area.setEditable(false);
        area.setMargin(new Insets(8, 10, 8, 10));
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
    }

    // =====================================================================
    // PART 2: EVENT HANDLING
    // =====================================================================

    // Connects every component to the method that runs when it is used.
    private void addListeners() {
        for (int i = 0; i < btnDrinks.length; i++) {
            final int index = i;
            btnDrinks[i].addActionListener(e -> selectDrink(index));
        }

        // Any change to the drink updates the price and preparation straight away.
        cboSize.addActionListener(e -> updatePreview());
        cboOption1.addActionListener(e -> updatePreview());
        cboOption2.addActionListener(e -> updatePreview());
        radHot.addActionListener(e -> updatePreview());
        radIced.addActionListener(e -> updatePreview());
        spnQuantity.addChangeListener(e -> updatePreview());

        chkMember.addActionListener(e -> updateOrderDetails());
        radDineIn.addActionListener(e -> updateOrderDetails());
        radTakeaway.addActionListener(e -> updateOrderDetails());

        // Cash amount is only needed when paying by cash.
        radCash.addActionListener(e -> txtCash.setEnabled(true));
        radEWallet.addActionListener(e -> txtCash.setEnabled(false));

        btnAdd.addActionListener(e -> addToOrder());
        btnRemove.addActionListener(e -> removeFromOrder());
        btnPay.addActionListener(e -> payOrder());
        btnNew.addActionListener(e -> confirmNewOrder());
    }

    // Runs when a drink on the menu is clicked.
    // Polymorphism: the drink itself tells the GUI which options it has.
    private void selectDrink(int index) {
        selectedIndex = index;
        Drink drink = menu[index];

        loading = true;   // stop updatePreview() while the boxes are being filled
        btnDrinks[index].setSelected(true);
        cboSize.setSelectedItem(drink.getSize());
        spnQuantity.setValue(1);
        radHot.setSelected(drink.getTemperature().equals("Hot"));
        radIced.setSelected(drink.getTemperature().equals("Iced"));

        // Mineral water is always served cold.
        boolean canChangeTemperature = !drink.getDrinkType().equals("Other");
        radHot.setEnabled(canChangeTemperature);
        radIced.setEnabled(canChangeTemperature);

        fillOption(drink, 0, cboOption1);
        fillOption(drink, 1, cboOption2);
        loading = false;

        updatePreview();
    }

    // Fills one option box, or hides it if this drink does not have the option.
    private void fillOption(Drink drink, int option, JComboBox<String> box) {
        boolean hasOption = option < drink.getOptionLabels().length;
        lblOptions[option].setVisible(hasOption);
        box.setVisible(hasOption);
        if (hasOption) {
            lblOptions[option].setText(drink.getOptionLabels()[option]);
            box.setModel(new DefaultComboBoxModel<>(drink.getOptionChoices(option)));
            box.setSelectedItem(drink.getOptionValue(option));
        }
    }

    // Makes a drink from the choices on the screen.
    // Polymorphic reference: the type is Drink, but the object may be a
    // CoffeeDrink, a NonCoffeeDrink or a plain Drink.
    private Drink createChosenDrink() {
        Drink drink = menu[selectedIndex].makeCopy();
        drink.setSize((String) cboSize.getSelectedItem());
        drink.setTemperature(radHot.isSelected() ? "Hot" : "Iced");
        drink.setQuantity((Integer) spnQuantity.getValue());
        if (drink.getOptionLabels().length > 0) {
            drink.setOptionValue(0, (String) cboOption1.getSelectedItem());
            drink.setOptionValue(1, (String) cboOption2.getSelectedItem());
        }
        return drink;
    }

    // Polymorphism: the same two calls give a different price and different
    // preparation steps, depending on the real type of the drink.
    private void updatePreview() {
        if (loading) {
            return;
        }
        Drink drink = createChosenDrink();
        lblPrice.setText(String.format("RM%.2f", drink.calculateTotalPrice()));
        txtPreview.setText(drink.prepareDrink());
    }

    // Runs when "Add to order" is clicked.
    private void addToOrder() {
        Drink drink = createChosenDrink();
        if (order.addDrink(drink)) {
            refreshOrder();
            tabs.setSelectedIndex(0);
            showMessage("Added " + drink.getQuantity() + " x " + drink.getDrinkName() + ".", SUCCESS);
        } else {
            showMessage("Your order is full (maximum 10 drinks).", ERROR);
        }
    }

    // Runs when "Remove selected" is clicked.
    private void removeFromOrder() {
        int row = tblOrder.getSelectedRow();
        if (row == -1) {
            showMessage("Click a drink in the order table first.", ERROR);
            return;
        }
        String name = order.getDrink(row).getDrinkName();
        order.removeDrink(row + 1);   // removeDrink() counts from 1
        refreshOrder();
        showMessage(name + " has been removed.", SUCCESS);
    }

    // Runs when Member, Dine-in or Takeaway is changed.
    private void updateOrderDetails() {
        customer.setMember(chkMember.isSelected());
        order.setOrderType(radTakeaway.isSelected() ? "Takeaway" : "Dine-in");
        refreshOrder();
    }

    // Runs when "Pay now" is clicked.
    private void payOrder() {
        if (order.getCount() == 0) {
            showMessage("Your order is empty. Please add a drink first.", ERROR);
            return;
        }
        if (!saveCustomerDetails()) {
            return;
        }

        double total = order.calculateTotal();
        Payment payment;
        if (radCash.isSelected()) {
            String cash = txtCash.getText().trim();
            // Only accept numbers like 50 or 50.00
            if (!cash.matches("\\d{1,6}(\\.\\d{1,2})?")) {
                showInputError(txtCash, "Enter the cash amount, e.g. 50.00");
                return;
            }
            payment = new Payment(total, "Cash");
            if (!payment.pay(Double.parseDouble(cash))) {
                showInputError(txtCash, String.format("Not enough cash. You need RM%.2f.", total));
                return;
            }
        } else {
            payment = new Payment(total, "E-Wallet");
            payment.pay();
        }

        customer.addLoyaltyPoints(total);
        txtReceipt.setText(receipt.getReceiptText(order, payment));
        txtBarista.setText(order.getBaristaTicket());
        txtReceipt.setCaretPosition(0);
        txtBarista.setCaretPosition(0);
        setPaid(true);
        tabs.setSelectedIndex(1);
        showMessage(String.format("Payment successful. Change: RM%.2f", payment.getChange()), SUCCESS);
    }

    // Checks the name and phone number. Returns false if something is wrong.
    private boolean saveCustomerDetails() {
        if (!customer.setCustomerName(txtName.getText().trim())) {
            showInputError(txtName, "Please enter the customer name.");
            return false;
        }
        String phone = txtPhone.getText().trim();
        if (phone.isEmpty() && !customer.isMember()) {
            phone = "Not Provided";   // only members must give a phone number
        }
        if (!customer.setPhoneNumber(phone)) {
            showInputError(txtPhone, "Enter a valid phone number, e.g. 0123456789");
            return false;
        }
        return true;
    }

    // Runs when "New order" is clicked. Asks first if the order is not paid yet.
    private void confirmNewOrder() {
        if (!paid && order.getCount() > 0) {
            int answer = JOptionPane.showConfirmDialog(this,
                    "This order is not paid yet. Clear it?", "New order", JOptionPane.YES_NO_OPTION);
            if (answer != JOptionPane.YES_OPTION) {
                return;
            }
        }
        startNewOrder();
    }

    // =====================================================================
    // PART 3: UPDATING THE SCREEN
    // =====================================================================

    private void startNewOrder() {
        customer = new Customer("C" + orderNumber, "Guest", "Not Provided", "Not Provided", 0, false);
        order = new Order("KS" + orderNumber, customer, "Dine-in");
        orderNumber++;

        txtName.setText("");
        txtPhone.setText("");
        txtCash.setText("");
        chkMember.setSelected(false);
        radDineIn.setSelected(true);
        radCash.setSelected(true);
        txtReceipt.setText("The receipt will appear here after payment.");
        txtBarista.setText("The barista ticket will appear here after payment.");
        tabs.setSelectedIndex(0);

        setPaid(false);
        selectDrink(0);
        refreshOrder();
        showMessage("Welcome to Kopi Senja! Choose a drink to start.", COFFEE);
    }

    // After payment, the order is locked until "New order" is clicked.
    private void setPaid(boolean paid) {
        this.paid = paid;
        Component[] components = {txtName, txtPhone, chkMember, radDineIn, radTakeaway,
            btnAdd, btnRemove, radCash, radEWallet, btnPay};
        for (Component component : components) {
            component.setEnabled(!paid);
        }
        txtCash.setEnabled(!paid && radCash.isSelected());
    }

    // Shows the drinks and totals from the Order object.
    private void refreshOrder() {
        tableModel.setRowCount(0);
        for (int i = 0; i < order.getCount(); i++) {
            Drink drink = order.getDrink(i);
            tableModel.addRow(new Object[] {drink.getDetails(), drink.getQuantity(),
                String.format("%.2f", drink.calculateTotalPrice())});
        }
        lblSubtotal.setText(String.format("Subtotal: RM%.2f", order.calculateSubtotal()));
        lblDiscount.setText(String.format("Member discount: -RM%.2f", order.calculateDiscount()));
        lblTakeaway.setText(String.format("Takeaway cups: RM%.2f", order.calculateTakeawayFee()));
        lblTotal.setText(String.format("Total: RM%.2f", order.calculateTotal()));
    }

    private void showMessage(String message, Color colour) {
        lblStatus.setForeground(colour);
        lblStatus.setText(message);
    }

    // Shows the error and moves the cursor to the box that needs fixing.
    private void showInputError(JTextField field, String message) {
        showMessage(message, ERROR);
        field.requestFocusInWindow();
        field.selectAll();
    }
}
