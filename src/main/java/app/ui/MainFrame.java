package app.ui;

import app.dao.OrderDao;
import app.dao.ProductDao;
import app.model.CartItem;
import app.model.Product;
import app.model.User;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class MainFrame extends JFrame {

    private final User user;
    private final ProductDao productDao = new ProductDao();
    private final OrderDao orderDao = new OrderDao();

    private final DefaultTableModel productModel = new DefaultTableModel(
            new Object[]{"ID","Name","Price","Stock"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable productTable = new JTable(productModel);

    private final DefaultTableModel cartModel = new DefaultTableModel(
            new Object[]{"ID","Name","Price","Qty","Subtotal"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable cartTable = new JTable(cartModel);

    private final List<CartItem> cart = new ArrayList<>();

    private final JTextField aName = new JTextField();
    private final JTextField aDesc = new JTextField();
    private final JTextField aPrice = new JTextField();
    private final JTextField aStock = new JTextField();
    private final JSpinner restockQty = new JSpinner(new SpinnerNumberModel(1,1,1000,1));

    public MainFrame(User user) {
        this.user = user;

        setTitle("E-Commerce - Hello, " + user.name + " (" + user.role + ")");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 600);
        setLocationRelativeTo(null);

        JTabbedPane tabs = new JTabbedPane();
        tabs.add("Shop", buildShopPanel());
        tabs.add("Cart", buildCartPanel());
        tabs.add("My Orders", buildOrdersPanel());
        if ("ADMIN".equalsIgnoreCase(user.role)) {
            tabs.add("Admin", buildAdminPanel());
        }

        add(tabs);
        loadProducts();
        refreshOrders();
    }

    private JPanel buildShopPanel() {
        JPanel p = new JPanel(new BorderLayout());
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton refresh = new JButton("Refresh");
        JSpinner qty = new JSpinner(new SpinnerNumberModel(1,1,100,1));
        JButton addToCart = new JButton("Add to Cart");

        top.add(refresh); top.add(new JLabel("Qty:")); top.add(qty); top.add(addToCart);
        p.add(top, BorderLayout.NORTH);
        p.add(new JScrollPane(productTable), BorderLayout.CENTER);

        refresh.addActionListener(e -> loadProducts());
        addToCart.addActionListener(e -> {
            int row = productTable.getSelectedRow();
            if (row == -1) { JOptionPane.showMessageDialog(this, "Select a product."); return; }
            int id = (Integer) productModel.getValueAt(row, 0);
            String name = (String) productModel.getValueAt(row, 1);
            double price = (Double) productModel.getValueAt(row, 2);
            int stock = (Integer) productModel.getValueAt(row, 3);
            int q = (Integer) qty.getValue();
            if (q <= 0) { JOptionPane.showMessageDialog(this, "Quantity must be > 0"); return; }
            if (q > stock) { JOptionPane.showMessageDialog(this, "Not enough stock."); return; }

            for (CartItem ci : cart) {
                if (ci.product.id == id) {
                    if (ci.qty + q > stock) { JOptionPane.showMessageDialog(this, "Not enough stock."); return; }
                    ci.qty += q;
                    updateCartTable();
                    return;
                }
            }
            Product pdt = new Product(id, name, "", price, stock);
            cart.add(new CartItem(pdt, q));
            updateCartTable();
        });

        return p;
    }

    private JPanel buildCartPanel() {
        JPanel p = new JPanel(new BorderLayout());
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton remove = new JButton("Remove Selected");
        JButton clear = new JButton("Clear Cart");
        JButton checkout = new JButton("Checkout");

        top.add(remove); top.add(clear); top.add(checkout);
        p.add(top, BorderLayout.NORTH);
        p.add(new JScrollPane(cartTable), BorderLayout.CENTER);

        remove.addActionListener(e -> {
            int row = cartTable.getSelectedRow();
            if (row == -1) { JOptionPane.showMessageDialog(this, "Pick an item."); return; }
            cart.remove(row);
            updateCartTable();
        });
        clear.addActionListener(e -> { cart.clear(); updateCartTable(); });
        checkout.addActionListener(e -> {
            if (cart.isEmpty()) { JOptionPane.showMessageDialog(this, "Cart is empty."); return; }
            try {
                boolean ok = orderDao.placeOrder(user.id, cart);
                if (ok) {
                    JOptionPane.showMessageDialog(this, "Order placed! 🎉");
                    cart.clear();
                    updateCartTable();
                    loadProducts();
                    refreshOrders();
                } else {
                    JOptionPane.showMessageDialog(this, "Failed: maybe stock changed. Try refresh.");
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage());
            }
        });

        return p;
    }

    private JTextArea ordersArea;
    private JPanel buildOrdersPanel() {
        JPanel p = new JPanel(new BorderLayout());
        JButton refresh = new JButton("Refresh");
        ordersArea = new JTextArea();
        ordersArea.setEditable(false);

        p.add(refresh, BorderLayout.NORTH);
        p.add(new JScrollPane(ordersArea), BorderLayout.CENTER);

        refresh.addActionListener(e -> refreshOrders());
        return p;
    }

    private JPanel buildAdminPanel() {
        JPanel p = new JPanel(new BorderLayout());

        JPanel addPanel = new JPanel(new GridLayout(5,2,8,8));
        addPanel.setBorder(BorderFactory.createTitledBorder("Add New Product"));
        addPanel.add(new JLabel("Name:")); addPanel.add(aName);
        addPanel.add(new JLabel("Description:")); addPanel.add(aDesc);
        addPanel.add(new JLabel("Price:")); addPanel.add(aPrice);
        addPanel.add(new JLabel("Stock:")); addPanel.add(aStock);
        JButton addBtn = new JButton("Add Product");
        addPanel.add(new JLabel()); addPanel.add(addBtn);

        JPanel restockPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        restockPanel.setBorder(BorderFactory.createTitledBorder("Restock Selected Product"));
        JButton restockBtn = new JButton("Restock");
        restockPanel.add(new JLabel("Add Qty:")); restockPanel.add(restockQty); restockPanel.add(restockBtn);

        JPanel center = new JPanel(new BorderLayout());
        center.add(new JScrollPane(productTable), BorderLayout.CENTER);

        p.add(addPanel, BorderLayout.NORTH);
        p.add(center, BorderLayout.CENTER);
        p.add(restockPanel, BorderLayout.SOUTH);

        addBtn.addActionListener(e -> {
            try {
                String name = aName.getText().trim();
                String desc = aDesc.getText().trim();
                double price = Double.parseDouble(aPrice.getText().trim());
                int stock = Integer.parseInt(aStock.getText().trim());
                if (name.isEmpty()) { JOptionPane.showMessageDialog(this, "Name required"); return; }
                if (price < 0 || stock < 0) { JOptionPane.showMessageDialog(this, "Price/stock must be >= 0"); return; }
                boolean ok = productDao.addProduct(name, desc, price, stock);
                if (ok) { JOptionPane.showMessageDialog(this, "Added."); aName.setText(""); aDesc.setText(""); aPrice.setText(""); aStock.setText(""); loadProducts(); }
                else { JOptionPane.showMessageDialog(this, "Failed to add."); }
            } catch (NumberFormatException nfe) {
                JOptionPane.showMessageDialog(this, "Enter valid numbers for price and stock.");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage());
            }
        });

        restockBtn.addActionListener(e -> {
            int row = productTable.getSelectedRow();
            if (row == -1) { JOptionPane.showMessageDialog(this, "Select a product in the table above."); return; }
            int id = (Integer) productModel.getValueAt(row, 0);
            int add = (Integer) restockQty.getValue();
            try {
                boolean ok = productDao.restock(id, add);
                if (ok) { JOptionPane.showMessageDialog(this, "Restocked."); loadProducts(); }
                else { JOptionPane.showMessageDialog(this, "Failed to restock."); }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage());
            }
        });

        return p;
    }

    private void loadProducts() {
        productModel.setRowCount(0);
        List<Product> list = productDao.listAll();
        for (Product p : list) {
            productModel.addRow(new Object[]{p.id, p.name, p.price, p.stock});
        }
    }

    private void updateCartTable() {
        cartModel.setRowCount(0);
        double total = 0;
        for (CartItem ci : cart) {
            cartModel.addRow(new Object[]{ci.product.id, ci.product.name, ci.product.price, ci.qty, ci.subtotal()});
            total += ci.subtotal();
        }
        cartModel.addRow(new Object[]{"", "", "Total", "", total});
    }

    private void refreshOrders() {
        ordersArea.setText(orderDao.myOrdersText(user.id));
    }
}
