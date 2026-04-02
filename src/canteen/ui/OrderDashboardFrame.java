package canteen.ui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTextArea;
import javax.swing.SpinnerNumberModel;

import canteen.model.FoodItem;
import canteen.model.OrderItem;
import canteen.service.OrderService;

public class OrderDashboardFrame extends JFrame {
    private final OrderService orderService = new OrderService();
    private final DecimalFormat money = new DecimalFormat("0.00");
    private final String loggedInUser;

    private final JLabel runningTotalLabel = new JLabel("Running Total: Rs. 0.00");
    private final javax.swing.JTextField studentIdField = new javax.swing.JTextField(12);

    private final Map<FoodItem, JCheckBox> checkboxMap = new HashMap<>();
    private final Map<FoodItem, JSpinner> quantityMap = new HashMap<>();

    public OrderDashboardFrame(String username) {
        this.loggedInUser = username;
        setTitle("Order Dashboard - Logged in as " + username);
        setSize(640, 480);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        JPanel topPanel = new JPanel(new GridLayout(2, 2, 10, 10));
        topPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 0, 10));
        topPanel.add(new JLabel("Student ID:"));
        topPanel.add(studentIdField);
        topPanel.add(new JLabel("Tax:"));
        topPanel.add(new JLabel("5% (applied at checkout)"));
        add(topPanel, BorderLayout.NORTH);

        add(buildItemsPanel(), BorderLayout.CENTER);
        add(buildFooter(), BorderLayout.SOUTH);
    }

    private JScrollPane buildItemsPanel() {
        List<FoodItem> items = orderService.fetchAvailableItems();
        if (items.size() < 5) {
            JOptionPane.showMessageDialog(this,
                    "Inventory has fewer than 5 items. Add more rows in inventory table.",
                    "Notice",
                    JOptionPane.INFORMATION_MESSAGE);
        }

        JPanel itemsContainer = new JPanel();
        itemsContainer.setLayout(new BoxLayout(itemsContainer, BoxLayout.Y_AXIS));
        itemsContainer.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        for (FoodItem item : items) {
            JPanel row = new JPanel(new GridLayout(1, 4, 8, 8));
            row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 35));

            JCheckBox select = new JCheckBox(item.getName());
            JLabel price = new JLabel("Rs. " + money.format(item.getPrice()));
            JLabel stock = new JLabel("Stock: " + item.getStock());
            JSpinner qtySpinner = new JSpinner(new SpinnerNumberModel(1, 1, Math.max(1, item.getStock()), 1));

            qtySpinner.setEnabled(false);
            if (item.getStock() == 0) {
                select.setEnabled(false);
                qtySpinner.setEnabled(false);
            }

            select.addActionListener(e -> {
                qtySpinner.setEnabled(select.isSelected() && item.getStock() > 0);
                updateRunningTotal();
            });

            qtySpinner.addChangeListener(e -> updateRunningTotal());

            checkboxMap.put(item, select);
            quantityMap.put(item, qtySpinner);

            row.add(select);
            row.add(price);
            row.add(stock);
            row.add(qtySpinner);
            itemsContainer.add(row);
        }

        return new JScrollPane(itemsContainer);
    }

    private JPanel buildFooter() {
        JPanel footer = new JPanel(new BorderLayout(10, 10));
        footer.setBorder(BorderFactory.createEmptyBorder(0, 10, 10, 10));

        JButton viewDbButton = new JButton("View DB Data");
        viewDbButton.addActionListener(e -> onViewDatabaseData());

        JButton placeOrderButton = new JButton("Place Order");
        placeOrderButton.addActionListener(e -> onPlaceOrder());

        JPanel rightButtons = new JPanel();
        rightButtons.add(viewDbButton);
        rightButtons.add(placeOrderButton);

        footer.add(runningTotalLabel, BorderLayout.WEST);
        footer.add(rightButtons, BorderLayout.EAST);
        return footer;
    }

    private void updateRunningTotal() {
        double total = orderService.calculateSubTotal(getSelectedOrderItems());
        runningTotalLabel.setText("Running Total: Rs. " + money.format(total));
    }

    private List<OrderItem> getSelectedOrderItems() {
        List<OrderItem> orderItems = new ArrayList<>();
        for (Map.Entry<FoodItem, JCheckBox> entry : checkboxMap.entrySet()) {
            if (entry.getValue().isSelected()) {
                FoodItem item = entry.getKey();
                int qty = (int) quantityMap.get(item).getValue();
                orderItems.add(new OrderItem(item, qty));
            }
        }
        return orderItems;
    }

    private void onPlaceOrder() {
        List<OrderItem> orderItems = getSelectedOrderItems();
        String studentId = studentIdField.getText();

        try {
            double subTotal = orderService.calculateSubTotal(orderItems);
            double tax = orderService.calculateTax(subTotal);
            double grandTotal = orderService.calculateGrandTotal(subTotal);

            orderService.placeOrder(studentId, orderItems);
            String receipt = buildReceipt(orderItems, subTotal, tax, grandTotal);

            JOptionPane.showMessageDialog(this, receipt, "Order Summary", JOptionPane.INFORMATION_MESSAGE);
            dispose();
            new OrderDashboardFrame(loggedInUser).setVisible(true);
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Order Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private String buildReceipt(List<OrderItem> orderItems, double subTotal, double tax, double grandTotal) {
        StringBuilder sb = new StringBuilder();
        sb.append("Order Receipt\n");
        sb.append("-------------------------\n");
        for (OrderItem orderItem : orderItems) {
            sb.append(orderItem.getFoodItem().getName())
                    .append(" x ")
                    .append(orderItem.getQuantity())
                    .append(" = Rs. ")
                    .append(money.format(orderItem.getLineTotal()))
                    .append("\n");
        }
        sb.append("-------------------------\n");
        sb.append("Subtotal: Rs. ").append(money.format(subTotal)).append("\n");
        sb.append("Tax (5%): Rs. ").append(money.format(tax)).append("\n");
        sb.append("Total Price: Rs. ").append(money.format(grandTotal)).append("\n");
        return sb.toString();
    }

    private void onViewDatabaseData() {
        try {
            String dbText = orderService.getDatabaseSnapshotText();
            JTextArea area = new JTextArea(dbText, 20, 50);
            area.setEditable(false);
            area.setCaretPosition(0);
            JOptionPane.showMessageDialog(this, new JScrollPane(area), "Database Snapshot",
                    JOptionPane.INFORMATION_MESSAGE);
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Data Fetch Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
