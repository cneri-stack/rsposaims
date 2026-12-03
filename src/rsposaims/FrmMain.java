/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package rsposaims;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;
/**
 *
 * @author User
 */
public class FrmMain extends javax.swing.JFrame {
    
   private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(FrmMain.class.getName());
    CustomerDAOImpl customerDAOImpl = new CustomerDAOImpl();
    ProductDAOImpl productDAOImpl = new ProductDAOImpl();
    CategoryDAOImpl categoryDAOImpl = new CategoryDAOImpl();
    SalesDAOImpl salesDAOImpl = new SalesDAOImpl();
    PaymentDAOImpl paymentDAOImpl = new PaymentDAOImpl();
    AccountDAOImpl accountDAOImpl = new AccountDAOImpl();
    String customerId;
    String productId;
    String categoryId;
    String accountId;
    private Account loggedInAccount = null;
    private static final int LOW_STOCK_THRESHOLD = 5;

    public FrmMain() {
        initComponents();
        setupDashboardFields();
        setTabsUnlocked(false);
        loadCustomers("*");
        loadProducts("*");
        loadTransactions("*");
        loadPayments("*");
        loadAccounts("*");
        updateDashboard();
    }
    
       private void setupDashboardFields() {
        JTextField[] cards = {tfTotalProducts, tfTotalCustomers, tfTodaysSale, tfLowStockProducts};
        Font cardFont = new Font("Segoe UI", Font.BOLD, 24);
        for (JTextField tf : cards) {
            tf.setEditable(false);
            tf.setHorizontalAlignment(SwingConstants.CENTER);
            tf.setFont(cardFont);
        }
        tfInventoryAlter1.setEditable(false);
        tfInventoryAlert2.setEditable(false);
        tfInventoryAlter1.setFont(new Font("Segoe UI", Font.BOLD, 13));
        tfInventoryAlert2.setFont(new Font("Segoe UI", Font.BOLD, 13));
    }
       
       private void setTabsUnlocked(boolean unlocked) {
        for (int i = 1; i < jtPOS.getTabCount(); i++) {
            jtPOS.setEnabledAt(i, unlocked);
        }
        if (!unlocked) {
            jtPOS.setSelectedIndex(0);
        }
        btnLogin.setEnabled(!unlocked);
        btnLogout.setEnabled(unlocked);
    }
       
       void updateDashboard() {
        List<Product> products = this.productDAOImpl.getAllProducts();
        List<Customer> customers = this.customerDAOImpl.getAllCustomers();
        List<Sales> sales = this.salesDAOImpl.getAllSales();

        tfTotalProducts.setText(String.valueOf(products.size()));
        tfTotalCustomers.setText(String.valueOf(customers.size()));

        String today = LocalDate.now().toString();
        double todaysTotal = 0.0;
        for (Sales s : sales) {
            if (s.getDate() != null && s.getDate().trim().equals(today)) {
                todaysTotal += s.getTotalAmount();
            }
        }
        tfTodaysSale.setText(String.format("%.2f", todaysTotal));
        
        int lowStockCount = 0;
        List<String> alerts = new ArrayList<>();
        for (Product p : products) {
            if (p.getQuantity() == 0) {
                lowStockCount++;
                alerts.add("OUT OF STOCK: " + p.getProductName() + " (ID: " + p.getProductId() + ") has 0 stocks left!");
            } else if (p.getQuantity() <= LOW_STOCK_THRESHOLD) {
                lowStockCount++;
                alerts.add("LOW STOCK WARNING: " + p.getProductName() + " (ID: " + p.getProductId() + ") only has " + p.getQuantity() + " left.");
            }
        }
        tfLowStockProducts.setText(String.valueOf(lowStockCount));
        
        if (alerts.isEmpty()) {
            tfInventoryAlter1.setText("All products are sufficiently stocked.");
            tfInventoryAlter1.setForeground(new Color(0, 128, 0));
            tfInventoryAlert2.setText("");
        } else {
            tfInventoryAlter1.setText(alerts.get(0));
            tfInventoryAlter1.setForeground(new Color(204, 0, 0));
            if (alerts.size() > 1) {
                tfInventoryAlert2.setText(alerts.get(1));
                tfInventoryAlert2.setForeground(new Color(204, 0, 0));
            } else {
                tfInventoryAlert2.setText("");
            }
        }
    }

       void loadCustomers(String keyword) {
        DefaultTableModel model = (DefaultTableModel) tblCustomers.getModel();
        model.setRowCount(0);

        List<Customer> list = (keyword.equals("*") || keyword.trim().isEmpty())
                ? this.customerDAOImpl.getAllCustomers()
                : this.customerDAOImpl.searchCustomers(keyword);

        for (Customer customer : list) {
            model.addRow(new Object[]{
                customer.getCustomerId(),
                customer.getFirstName(),
                customer.getLastName(),
                customer.getPhoneNumber(),
                customer.getAddress()
            });
        }
        updateDashboard();
    }
    
    void loadProducts(String keyword) {
        DefaultTableModel model = (DefaultTableModel) tblProducts.getModel();
        model.setRowCount(0);

        List<Product> list = (keyword.equals("*") || keyword.trim().isEmpty())
                ? this.productDAOImpl.getAllProducts()
                : this.productDAOImpl.searchProducts(keyword);

        for (Product product : list) {
            int index = this.categoryDAOImpl.getIndex(product.getCategoryId());
            String categoryName = (index != -1)
                    ? this.categoryDAOImpl.getAllCategories().get(index).getCategoryName()
                    : product.getCategoryId();
            model.addRow(new Object[]{
                product.getProductId(),
                product.getProductName(),
                categoryName,
                product.getPrice(),
                product.getQuantity()
            });
        }
        updateDashboard();
    }
    
    void loadTransactions(String keyword) {
        DefaultTableModel model = (DefaultTableModel) tblTransactions.getModel();
        model.setRowCount(0);

        List<Sales> list = (keyword.equals("*") || keyword.trim().isEmpty())
                ? this.salesDAOImpl.getAllSales()
                : this.salesDAOImpl.searchSales(keyword);

        for (Sales sale : list) {
            int cusIndex = this.customerDAOImpl.getIndex(sale.getCustomerId());
            String customerName = (cusIndex != -1)
                    ? this.customerDAOImpl.getAllCustomers().get(cusIndex).getFirstName() + " "
                      + this.customerDAOImpl.getAllCustomers().get(cusIndex).getLastName()
                    : sale.getCustomerId();
            
            int prodIndex = this.productDAOImpl.getIndex(sale.getProductId());
            String productName = (prodIndex != -1)
                    ? this.productDAOImpl.getAllProducts().get(prodIndex).getProductName()
                    : sale.getProductId();

            model.addRow(new Object[]{
                sale.getTransactionId(),
                customerName,
                productName,
                sale.getQuantity(),
                sale.getDate(),
                sale.getTotalAmount()
            });
        }
        updateDashboard();
    }
    
    void loadPayments(String keyword) {
        
        DefaultTableModel model = (DefaultTableModel) tblPayments.getModel();
        model.setRowCount(0);

        List<Payment> list = (keyword.equals("*") || keyword.trim().isEmpty())
                ? this.paymentDAOImpl.getAllPayments()
                : this.paymentDAOImpl.searchPayments(keyword);

        for (Payment payment : list) {
            int cusIndex = this.customerDAOImpl.getIndex(payment.getCustomerId());
            String customerName = (cusIndex != -1)
                    ? this.customerDAOImpl.getAllCustomers().get(cusIndex).getFirstName() + " "
                      + this.customerDAOImpl.getAllCustomers().get(cusIndex).getLastName()
                    : payment.getCustomerId();
             model.addRow(new Object[]{
                payment.getPaymentId(),
                customerName,
                payment.getBalance(),
                payment.getPaid(),
                payment.getRemaining()
            });
        }
        }
   
      void loadAccounts(String keyword) {
        DefaultTableModel model = (DefaultTableModel) tblAccounts.getModel();
        model.setRowCount(0);

        List<Account> list = (keyword.equals("*") || keyword.trim().isEmpty())
                ? this.accountDAOImpl.getAllAccounts()
                : this.accountDAOImpl.searchAccounts(keyword);

        for (Account acc : list) {
            model.addRow(new Object[]{
                acc.getAccountId(),
                acc.getFirstName(),
                acc.getLastName(),
                acc.getPhoneNumber()
            });
        }
    }
        
    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pmnuCustomers = new javax.swing.JPopupMenu();
        pmnuiCustomerEdit = new javax.swing.JMenuItem();
        pmnuiCustomerDelete = new javax.swing.JMenuItem();
        pmnuProducts = new javax.swing.JPopupMenu();
        pmnuiProdEdit = new javax.swing.JMenuItem();
        pmnuiProdDelete = new javax.swing.JMenuItem();
        pmnuAccounts = new javax.swing.JPopupMenu();
        pmnuiAccountEdit = new javax.swing.JMenuItem();
        pmnuiAccountDelete = new javax.swing.JMenuItem();
        jtPOS = new javax.swing.JTabbedPane();
        jpDashboard = new javax.swing.JPanel();
        jPanel10 = new javax.swing.JPanel();
        jLabel14 = new javax.swing.JLabel();
        btnLogin = new javax.swing.JButton();
        jPanel11 = new javax.swing.JPanel();
        jLabel15 = new javax.swing.JLabel();
        tfTotalProducts = new javax.swing.JTextField();
        jPanel12 = new javax.swing.JPanel();
        jLabel16 = new javax.swing.JLabel();
        tfTotalCustomers = new javax.swing.JTextField();
        jPanel13 = new javax.swing.JPanel();
        jLabel17 = new javax.swing.JLabel();
        tfTodaysSale = new javax.swing.JTextField();
        jPanel14 = new javax.swing.JPanel();
        jLabel18 = new javax.swing.JLabel();
        tfLowStockProducts = new javax.swing.JTextField();
        jLabel19 = new javax.swing.JLabel();
        tfInventoryAlter1 = new javax.swing.JTextField();
        tfInventoryAlert2 = new javax.swing.JTextField();
        btnLogout = new javax.swing.JButton();
        jpCustomers = new javax.swing.JPanel();
        jPanel2 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        tfCusSearch = new javax.swing.JTextField();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblCustomers = new javax.swing.JTable();
        jPanel3 = new javax.swing.JPanel();
        jLabel3 = new javax.swing.JLabel();
        btnAddCus = new javax.swing.JButton();
        jpProducts = new javax.swing.JPanel();
        jPanel4 = new javax.swing.JPanel();
        jLabel4 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        tfProdSearch = new javax.swing.JTextField();
        jScrollPane2 = new javax.swing.JScrollPane();
        tblProducts = new javax.swing.JTable();
        jPanel5 = new javax.swing.JPanel();
        jLabel6 = new javax.swing.JLabel();
        btnAddProd = new javax.swing.JButton();
        btnAddCat = new javax.swing.JButton();
        btnCatEdit = new javax.swing.JButton();
        btnCatDelete = new javax.swing.JButton();
        jpSalesandTransaction = new javax.swing.JPanel();
        jPanel7 = new javax.swing.JPanel();
        jLabel7 = new javax.swing.JLabel();
        jLabel8 = new javax.swing.JLabel();
        tfSearchTransaction = new javax.swing.JTextField();
        jScrollPane3 = new javax.swing.JScrollPane();
        tblTransactions = new javax.swing.JTable();
        jPanel8 = new javax.swing.JPanel();
        jLabel9 = new javax.swing.JLabel();
        btnAddNewTransaction = new javax.swing.JButton();
        jpPayments = new javax.swing.JPanel();
        jPanel6 = new javax.swing.JPanel();
        jLabel10 = new javax.swing.JLabel();
        jLabel11 = new javax.swing.JLabel();
        jScrollPane4 = new javax.swing.JScrollPane();
        tblPayments = new javax.swing.JTable();
        tfSearchPayments = new javax.swing.JTextField();
        jPanel9 = new javax.swing.JPanel();
        jLabel12 = new javax.swing.JLabel();
        btnAddPayment = new javax.swing.JButton();
        jpAccounts = new javax.swing.JPanel();
        jPanel19 = new javax.swing.JPanel();
        jLabel25 = new javax.swing.JLabel();
        jLabel26 = new javax.swing.JLabel();
        jScrollPane9 = new javax.swing.JScrollPane();
        tblAccounts = new javax.swing.JTable();
        jPanel20 = new javax.swing.JPanel();
        jLabel13 = new javax.swing.JLabel();
        tfSearchAcc = new javax.swing.JTextField();
        btnAddAccount = new javax.swing.JButton();
        btnRestoreBackup = new javax.swing.JButton();
        btnBackup = new javax.swing.JButton();

        pmnuiCustomerEdit.setText("Edit");
        pmnuiCustomerEdit.addActionListener(this::pmnuiCustomerEditActionPerformed);
        pmnuCustomers.add(pmnuiCustomerEdit);

        pmnuiCustomerDelete.setText("Delete");
        pmnuiCustomerDelete.addActionListener(this::pmnuiCustomerDeleteActionPerformed);
        pmnuCustomers.add(pmnuiCustomerDelete);

        pmnuiProdEdit.setText("Product Edit");
        pmnuiProdEdit.addActionListener(this::pmnuiProdEditActionPerformed);
        pmnuProducts.add(pmnuiProdEdit);

        pmnuiProdDelete.setText("Product Delete");
        pmnuiProdDelete.addActionListener(this::pmnuiProdDeleteActionPerformed);
        pmnuProducts.add(pmnuiProdDelete);

        pmnuiAccountEdit.setText("Edit");
        pmnuiAccountEdit.addActionListener(this::pmnuiAccountEditActionPerformed);
        pmnuAccounts.add(pmnuiAccountEdit);

        pmnuiAccountDelete.setText("Delete");
        pmnuiAccountDelete.addActionListener(this::pmnuiAccountDeleteActionPerformed);
        pmnuAccounts.add(pmnuiAccountDelete);

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jtPOS.setBorder(javax.swing.BorderFactory.createTitledBorder("RS POS & IM System"));

        jPanel10.setBorder(javax.swing.BorderFactory.createBevelBorder(javax.swing.border.BevelBorder.RAISED));

        jLabel14.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel14.setText("Dashboard");

        javax.swing.GroupLayout jPanel10Layout = new javax.swing.GroupLayout(jPanel10);
        jPanel10.setLayout(jPanel10Layout);
        jPanel10Layout.setHorizontalGroup(
            jPanel10Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel10Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel14)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel10Layout.setVerticalGroup(
            jPanel10Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel10Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel14)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        btnLogin.setText("Log In");
        btnLogin.addActionListener(this::btnLoginActionPerformed);

        jPanel11.setBorder(javax.swing.BorderFactory.createBevelBorder(javax.swing.border.BevelBorder.RAISED));

        jLabel15.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel15.setText("Total Products");

        javax.swing.GroupLayout jPanel11Layout = new javax.swing.GroupLayout(jPanel11);
        jPanel11.setLayout(jPanel11Layout);
        jPanel11Layout.setHorizontalGroup(
            jPanel11Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel11Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel11Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel11Layout.createSequentialGroup()
                        .addComponent(jLabel15)
                        .addGap(0, 114, Short.MAX_VALUE))
                    .addComponent(tfTotalProducts))
                .addContainerGap())
        );
        jPanel11Layout.setVerticalGroup(
            jPanel11Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel11Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel15)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(tfTotalProducts, javax.swing.GroupLayout.DEFAULT_SIZE, 73, Short.MAX_VALUE)
                .addContainerGap())
        );

        jPanel12.setBorder(javax.swing.BorderFactory.createBevelBorder(javax.swing.border.BevelBorder.RAISED));

        jLabel16.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel16.setText("Total Customers");

        javax.swing.GroupLayout jPanel12Layout = new javax.swing.GroupLayout(jPanel12);
        jPanel12.setLayout(jPanel12Layout);
        jPanel12Layout.setHorizontalGroup(
            jPanel12Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel12Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel12Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel12Layout.createSequentialGroup()
                        .addComponent(jLabel16)
                        .addGap(0, 109, Short.MAX_VALUE))
                    .addComponent(tfTotalCustomers))
                .addContainerGap())
        );
        jPanel12Layout.setVerticalGroup(
            jPanel12Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel12Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel16)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(tfTotalCustomers)
                .addContainerGap())
        );

        jPanel13.setBorder(javax.swing.BorderFactory.createBevelBorder(javax.swing.border.BevelBorder.RAISED));

        jLabel17.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel17.setText("Today's Sale");

        javax.swing.GroupLayout jPanel13Layout = new javax.swing.GroupLayout(jPanel13);
        jPanel13.setLayout(jPanel13Layout);
        jPanel13Layout.setHorizontalGroup(
            jPanel13Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel13Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel13Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel13Layout.createSequentialGroup()
                        .addComponent(jLabel17)
                        .addGap(0, 0, Short.MAX_VALUE))
                    .addComponent(tfTodaysSale))
                .addContainerGap())
        );
        jPanel13Layout.setVerticalGroup(
            jPanel13Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel13Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel17)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(tfTodaysSale, javax.swing.GroupLayout.DEFAULT_SIZE, 82, Short.MAX_VALUE)
                .addContainerGap())
        );

        jPanel14.setBorder(javax.swing.BorderFactory.createBevelBorder(javax.swing.border.BevelBorder.RAISED));

        jLabel18.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel18.setText("Low Stock Products");

        javax.swing.GroupLayout jPanel14Layout = new javax.swing.GroupLayout(jPanel14);
        jPanel14.setLayout(jPanel14Layout);
        jPanel14Layout.setHorizontalGroup(
            jPanel14Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel14Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel14Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel14Layout.createSequentialGroup()
                        .addComponent(jLabel18)
                        .addGap(0, 81, Short.MAX_VALUE))
                    .addComponent(tfLowStockProducts))
                .addContainerGap())
        );
        jPanel14Layout.setVerticalGroup(
            jPanel14Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel14Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel18)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(tfLowStockProducts, javax.swing.GroupLayout.DEFAULT_SIZE, 82, Short.MAX_VALUE)
                .addContainerGap())
        );

        jLabel19.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel19.setText("Inventory Alerts");

        btnLogout.setText("Log out");
        btnLogout.addActionListener(this::btnLogoutActionPerformed);

        javax.swing.GroupLayout jpDashboardLayout = new javax.swing.GroupLayout(jpDashboard);
        jpDashboard.setLayout(jpDashboardLayout);
        jpDashboardLayout.setHorizontalGroup(
            jpDashboardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jpDashboardLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel10, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(38, 38, 38)
                .addComponent(btnLogin)
                .addGap(18, 18, 18)
                .addComponent(btnLogout)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
            .addGroup(jpDashboardLayout.createSequentialGroup()
                .addGap(50, 50, 50)
                .addGroup(jpDashboardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jpDashboardLayout.createSequentialGroup()
                        .addGroup(jpDashboardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jPanel13, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jPanel11, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                        .addGap(70, 70, 70)
                        .addGroup(jpDashboardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(jPanel12, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jPanel14, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(49, 49, 49))
                    .addGroup(jpDashboardLayout.createSequentialGroup()
                        .addGroup(jpDashboardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                            .addComponent(tfInventoryAlert2, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, 326, Short.MAX_VALUE)
                            .addComponent(jLabel19, javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(tfInventoryAlter1, javax.swing.GroupLayout.Alignment.LEADING))
                        .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))))
        );
        jpDashboardLayout.setVerticalGroup(
            jpDashboardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jpDashboardLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jpDashboardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(jpDashboardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(btnLogin)
                        .addComponent(btnLogout))
                    .addComponent(jPanel10, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(44, 44, 44)
                .addGroup(jpDashboardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jPanel11, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jPanel12, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(40, 40, 40)
                .addGroup(jpDashboardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jPanel13, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jPanel14, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addComponent(jLabel19)
                .addGap(18, 18, 18)
                .addComponent(tfInventoryAlter1, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(tfInventoryAlert2, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15))
        );

        jtPOS.addTab("DashBoard", jpDashboard);

        jPanel2.setBorder(javax.swing.BorderFactory.createBevelBorder(javax.swing.border.BevelBorder.RAISED));

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel1.setText("Customer Management");

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel1)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel1)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        jLabel2.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel2.setText("Search:");

        tfCusSearch.addCaretListener(this::tfCusSearchCaretUpdate);

        tblCustomers.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null}
            },
            new String [] {
                "Customer Id", "First Name", "Last Name", "Phone Number", "Address"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblCustomers.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblCustomersMouseClicked(evt);
            }
        });
        jScrollPane1.setViewportView(tblCustomers);
        if (tblCustomers.getColumnModel().getColumnCount() > 0) {
            tblCustomers.getColumnModel().getColumn(0).setResizable(false);
            tblCustomers.getColumnModel().getColumn(1).setResizable(false);
            tblCustomers.getColumnModel().getColumn(2).setResizable(false);
            tblCustomers.getColumnModel().getColumn(3).setResizable(false);
            tblCustomers.getColumnModel().getColumn(4).setResizable(false);
        }

        jPanel3.setBorder(javax.swing.BorderFactory.createBevelBorder(javax.swing.border.BevelBorder.RAISED));

        jLabel3.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel3.setText("Customer Records");

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel3)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel3)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        btnAddCus.setText("Add Customer");
        btnAddCus.addActionListener(this::btnAddCusActionPerformed);

        javax.swing.GroupLayout jpCustomersLayout = new javax.swing.GroupLayout(jpCustomers);
        jpCustomers.setLayout(jpCustomersLayout);
        jpCustomersLayout.setHorizontalGroup(
            jpCustomersLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jpCustomersLayout.createSequentialGroup()
                .addGroup(jpCustomersLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jpCustomersLayout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jpCustomersLayout.createSequentialGroup()
                        .addGap(49, 49, 49)
                        .addGroup(jpCustomersLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGroup(jpCustomersLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                                .addGroup(jpCustomersLayout.createSequentialGroup()
                                    .addComponent(jLabel2)
                                    .addGap(18, 18, 18)
                                    .addComponent(tfCusSearch, javax.swing.GroupLayout.PREFERRED_SIZE, 300, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                    .addComponent(btnAddCus))
                                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 600, javax.swing.GroupLayout.PREFERRED_SIZE)))))
                .addContainerGap(40, Short.MAX_VALUE))
        );
        jpCustomersLayout.setVerticalGroup(
            jpCustomersLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jpCustomersLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addGroup(jpCustomersLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel2)
                    .addComponent(tfCusSearch, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnAddCus))
                .addGap(18, 18, 18)
                .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 352, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(23, Short.MAX_VALUE))
        );

        jtPOS.addTab("Customer", jpCustomers);

        jPanel4.setBorder(javax.swing.BorderFactory.createBevelBorder(javax.swing.border.BevelBorder.RAISED));

        jLabel4.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel4.setText("Product Management");

        javax.swing.GroupLayout jPanel4Layout = new javax.swing.GroupLayout(jPanel4);
        jPanel4.setLayout(jPanel4Layout);
        jPanel4Layout.setHorizontalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addComponent(jLabel4)
                .addGap(0, 12, Short.MAX_VALUE))
        );
        jPanel4Layout.setVerticalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel4Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jLabel4)
                .addContainerGap())
        );

        jLabel5.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel5.setText("Search:");

        tfProdSearch.addCaretListener(this::tfProdSearchCaretUpdate);
        tfProdSearch.addActionListener(this::tfProdSearchActionPerformed);

        tblProducts.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null}
            },
            new String [] {
                "Product Id", "Product Name", "Category", "Price", "Quantity"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblProducts.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblProductsMouseClicked(evt);
            }
        });
        jScrollPane2.setViewportView(tblProducts);
        if (tblProducts.getColumnModel().getColumnCount() > 0) {
            tblProducts.getColumnModel().getColumn(0).setResizable(false);
            tblProducts.getColumnModel().getColumn(1).setResizable(false);
            tblProducts.getColumnModel().getColumn(2).setResizable(false);
            tblProducts.getColumnModel().getColumn(3).setResizable(false);
            tblProducts.getColumnModel().getColumn(4).setResizable(false);
        }

        jPanel5.setBorder(javax.swing.BorderFactory.createBevelBorder(javax.swing.border.BevelBorder.RAISED));

        jLabel6.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel6.setText("Product Records");

        javax.swing.GroupLayout jPanel5Layout = new javax.swing.GroupLayout(jPanel5);
        jPanel5.setLayout(jPanel5Layout);
        jPanel5Layout.setHorizontalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel5Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jLabel6)
                .addContainerGap())
        );
        jPanel5Layout.setVerticalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel5Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jLabel6)
                .addContainerGap())
        );

        btnAddProd.setText("Add Product");
        btnAddProd.addActionListener(this::btnAddProdActionPerformed);

        btnAddCat.setText("Add Category");
        btnAddCat.addActionListener(this::btnAddCatActionPerformed);

        btnCatEdit.setText("Edit Category");
        btnCatEdit.addActionListener(this::btnCatEditActionPerformed);

        btnCatDelete.setText("Delete Category");
        btnCatDelete.addActionListener(this::btnCatDeleteActionPerformed);

        javax.swing.GroupLayout jpProductsLayout = new javax.swing.GroupLayout(jpProducts);
        jpProducts.setLayout(jpProductsLayout);
        jpProductsLayout.setHorizontalGroup(
            jpProductsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jpProductsLayout.createSequentialGroup()
                .addGroup(jpProductsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addGroup(jpProductsLayout.createSequentialGroup()
                        .addGap(49, 49, 49)
                        .addGroup(jpProductsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jpProductsLayout.createSequentialGroup()
                                .addComponent(jLabel5)
                                .addGap(18, 18, 18)
                                .addComponent(tfProdSearch, javax.swing.GroupLayout.PREFERRED_SIZE, 301, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(btnAddProd, javax.swing.GroupLayout.PREFERRED_SIZE, 104, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(jpProductsLayout.createSequentialGroup()
                                .addGroup(jpProductsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addGroup(jpProductsLayout.createSequentialGroup()
                                        .addComponent(jPanel5, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addGap(328, 328, 328)
                                        .addGroup(jpProductsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                            .addComponent(btnCatEdit, javax.swing.GroupLayout.PREFERRED_SIZE, 103, javax.swing.GroupLayout.PREFERRED_SIZE)
                                            .addComponent(btnCatDelete)))
                                    .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 601, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addGap(0, 0, Short.MAX_VALUE))))
                    .addGroup(jpProductsLayout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(jPanel4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(btnAddCat)))
                .addContainerGap(39, Short.MAX_VALUE))
        );
        jpProductsLayout.setVerticalGroup(
            jpProductsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jpProductsLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jpProductsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jPanel4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnAddCat))
                .addGroup(jpProductsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jpProductsLayout.createSequentialGroup()
                        .addGap(18, 18, 18)
                        .addGroup(jpProductsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel5)
                            .addComponent(tfProdSearch, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addGroup(jpProductsLayout.createSequentialGroup()
                        .addGap(9, 9, 9)
                        .addComponent(btnAddProd)))
                .addGroup(jpProductsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addGroup(jpProductsLayout.createSequentialGroup()
                        .addGap(24, 24, 24)
                        .addComponent(jPanel5, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jpProductsLayout.createSequentialGroup()
                        .addGap(4, 4, 4)
                        .addComponent(btnCatEdit)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(btnCatDelete)))
                .addGap(18, 18, 18)
                .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 346, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(24, Short.MAX_VALUE))
        );

        jtPOS.addTab("Products", jpProducts);

        jPanel7.setBorder(javax.swing.BorderFactory.createBevelBorder(javax.swing.border.BevelBorder.RAISED));

        jLabel7.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel7.setText("Sales & Transaction Management");

        javax.swing.GroupLayout jPanel7Layout = new javax.swing.GroupLayout(jPanel7);
        jPanel7.setLayout(jPanel7Layout);
        jPanel7Layout.setHorizontalGroup(
            jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel7Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel7, javax.swing.GroupLayout.PREFERRED_SIZE, 337, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel7Layout.setVerticalGroup(
            jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel7Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel7, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );

        jLabel8.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel8.setText("Search:");

        tfSearchTransaction.addCaretListener(this::tfSearchTransactionCaretUpdate);

        tblTransactions.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null}
            },
            new String [] {
                "Transaction Id", "Customer", "Product", "Quantity", "Date", "Total Amount"
            }
        ));
        jScrollPane3.setViewportView(tblTransactions);

        jPanel8.setBorder(javax.swing.BorderFactory.createBevelBorder(javax.swing.border.BevelBorder.RAISED));

        jLabel9.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel9.setText("Sales & Transactions History");

        javax.swing.GroupLayout jPanel8Layout = new javax.swing.GroupLayout(jPanel8);
        jPanel8.setLayout(jPanel8Layout);
        jPanel8Layout.setHorizontalGroup(
            jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel8Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel9)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel8Layout.setVerticalGroup(
            jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel8Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jLabel9)
                .addContainerGap())
        );

        btnAddNewTransaction.setText("Add Transaction");
        btnAddNewTransaction.addActionListener(this::btnAddNewTransactionActionPerformed);

        javax.swing.GroupLayout jpSalesandTransactionLayout = new javax.swing.GroupLayout(jpSalesandTransaction);
        jpSalesandTransaction.setLayout(jpSalesandTransactionLayout);
        jpSalesandTransactionLayout.setHorizontalGroup(
            jpSalesandTransactionLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jpSalesandTransactionLayout.createSequentialGroup()
                .addGroup(jpSalesandTransactionLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jpSalesandTransactionLayout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(jPanel7, javax.swing.GroupLayout.PREFERRED_SIZE, 304, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jpSalesandTransactionLayout.createSequentialGroup()
                        .addGap(50, 50, 50)
                        .addGroup(jpSalesandTransactionLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jPanel8, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGroup(jpSalesandTransactionLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                                .addGroup(jpSalesandTransactionLayout.createSequentialGroup()
                                    .addComponent(jLabel8)
                                    .addGap(18, 18, 18)
                                    .addComponent(tfSearchTransaction, javax.swing.GroupLayout.PREFERRED_SIZE, 301, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                    .addComponent(btnAddNewTransaction))
                                .addComponent(jScrollPane3, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.PREFERRED_SIZE, 602, javax.swing.GroupLayout.PREFERRED_SIZE)))))
                .addContainerGap(37, Short.MAX_VALUE))
        );
        jpSalesandTransactionLayout.setVerticalGroup(
            jpSalesandTransactionLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jpSalesandTransactionLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel7, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(28, 28, 28)
                .addGroup(jpSalesandTransactionLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel8)
                    .addComponent(tfSearchTransaction, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnAddNewTransaction))
                .addGap(18, 18, 18)
                .addComponent(jPanel8, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jScrollPane3, javax.swing.GroupLayout.PREFERRED_SIZE, 340, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(25, Short.MAX_VALUE))
        );

        jtPOS.addTab("Sales & Transaction", jpSalesandTransaction);

        jPanel6.setBorder(javax.swing.BorderFactory.createBevelBorder(javax.swing.border.BevelBorder.RAISED));

        jLabel10.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel10.setText("Payments & Balances Management");

        javax.swing.GroupLayout jPanel6Layout = new javax.swing.GroupLayout(jPanel6);
        jPanel6.setLayout(jPanel6Layout);
        jPanel6Layout.setHorizontalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel6Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel10)
                .addContainerGap(7, Short.MAX_VALUE))
        );
        jPanel6Layout.setVerticalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel6Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel10)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        jLabel11.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel11.setText("Search:");
        jLabel11.setToolTipText("");

        tblPayments.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null}
            },
            new String [] {
                "Payment Id", "Customer", "Balance", "Paid", "Remaining"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jScrollPane4.setViewportView(tblPayments);
        if (tblPayments.getColumnModel().getColumnCount() > 0) {
            tblPayments.getColumnModel().getColumn(0).setResizable(false);
            tblPayments.getColumnModel().getColumn(1).setResizable(false);
            tblPayments.getColumnModel().getColumn(2).setResizable(false);
            tblPayments.getColumnModel().getColumn(3).setResizable(false);
            tblPayments.getColumnModel().getColumn(4).setResizable(false);
        }

        tfSearchPayments.addCaretListener(this::tfSearchPaymentsCaretUpdate);
        tfSearchPayments.addActionListener(this::tfSearchPaymentsActionPerformed);

        jPanel9.setBorder(javax.swing.BorderFactory.createBevelBorder(javax.swing.border.BevelBorder.RAISED));

        jLabel12.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel12.setText("Payments & Balances History");

        javax.swing.GroupLayout jPanel9Layout = new javax.swing.GroupLayout(jPanel9);
        jPanel9.setLayout(jPanel9Layout);
        jPanel9Layout.setHorizontalGroup(
            jPanel9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel9Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel12)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel9Layout.setVerticalGroup(
            jPanel9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel9Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jLabel12)
                .addContainerGap())
        );

        btnAddPayment.setText("Add Payment");
        btnAddPayment.addActionListener(this::btnAddPaymentActionPerformed);

        javax.swing.GroupLayout jpPaymentsLayout = new javax.swing.GroupLayout(jpPayments);
        jpPayments.setLayout(jpPaymentsLayout);
        jpPaymentsLayout.setHorizontalGroup(
            jpPaymentsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jpPaymentsLayout.createSequentialGroup()
                .addGroup(jpPaymentsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jpPaymentsLayout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(jPanel6, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jpPaymentsLayout.createSequentialGroup()
                        .addGap(49, 49, 49)
                        .addGroup(jpPaymentsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jPanel9, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGroup(jpPaymentsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                                .addGroup(jpPaymentsLayout.createSequentialGroup()
                                    .addComponent(jLabel11)
                                    .addGap(18, 18, 18)
                                    .addComponent(tfSearchPayments, javax.swing.GroupLayout.PREFERRED_SIZE, 300, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                    .addComponent(btnAddPayment))
                                .addComponent(jScrollPane4, javax.swing.GroupLayout.PREFERRED_SIZE, 602, javax.swing.GroupLayout.PREFERRED_SIZE)))))
                .addContainerGap(38, Short.MAX_VALUE))
        );
        jpPaymentsLayout.setVerticalGroup(
            jpPaymentsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jpPaymentsLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel6, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(26, 26, 26)
                .addGroup(jpPaymentsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel11)
                    .addComponent(tfSearchPayments, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnAddPayment))
                .addGap(18, 18, 18)
                .addComponent(jPanel9, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jScrollPane4, javax.swing.GroupLayout.PREFERRED_SIZE, 336, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(31, Short.MAX_VALUE))
        );

        jtPOS.addTab("Payments & Balances", jpPayments);

        jPanel19.setBorder(javax.swing.BorderFactory.createBevelBorder(javax.swing.border.BevelBorder.RAISED));

        jLabel25.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel25.setText("Authentication & BackUp Management");

        javax.swing.GroupLayout jPanel19Layout = new javax.swing.GroupLayout(jPanel19);
        jPanel19.setLayout(jPanel19Layout);
        jPanel19Layout.setHorizontalGroup(
            jPanel19Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel19Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel25)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel19Layout.setVerticalGroup(
            jPanel19Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel19Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel25)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        jLabel26.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel26.setText("Search:");

        tblAccounts.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Account Id", "First Name", "Last Name", "Phone Number"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblAccounts.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblAccountsMouseClicked(evt);
            }
        });
        jScrollPane9.setViewportView(tblAccounts);
        if (tblAccounts.getColumnModel().getColumnCount() > 0) {
            tblAccounts.getColumnModel().getColumn(0).setResizable(false);
            tblAccounts.getColumnModel().getColumn(1).setResizable(false);
            tblAccounts.getColumnModel().getColumn(2).setResizable(false);
            tblAccounts.getColumnModel().getColumn(3).setResizable(false);
        }

        jPanel20.setBorder(javax.swing.BorderFactory.createBevelBorder(javax.swing.border.BevelBorder.RAISED));

        jLabel13.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel13.setText("Account Records");

        javax.swing.GroupLayout jPanel20Layout = new javax.swing.GroupLayout(jPanel20);
        jPanel20.setLayout(jPanel20Layout);
        jPanel20Layout.setHorizontalGroup(
            jPanel20Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel20Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel13)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel20Layout.setVerticalGroup(
            jPanel20Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel20Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel13)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        tfSearchAcc.addCaretListener(this::tfSearchAccCaretUpdate);

        btnAddAccount.setText("Add Account");
        btnAddAccount.addActionListener(this::btnAddAccountActionPerformed);

        btnRestoreBackup.setText("Restore Backup");
        btnRestoreBackup.addActionListener(this::btnRestoreBackupActionPerformed);

        btnBackup.setText("Create Backup");
        btnBackup.addActionListener(this::btnBackupActionPerformed);

        javax.swing.GroupLayout jpAccountsLayout = new javax.swing.GroupLayout(jpAccounts);
        jpAccounts.setLayout(jpAccountsLayout);
        jpAccountsLayout.setHorizontalGroup(
            jpAccountsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jpAccountsLayout.createSequentialGroup()
                .addGroup(jpAccountsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jpAccountsLayout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(jPanel19, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jpAccountsLayout.createSequentialGroup()
                        .addGap(50, 50, 50)
                        .addGroup(jpAccountsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                            .addComponent(jScrollPane9, javax.swing.GroupLayout.PREFERRED_SIZE, 600, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGroup(jpAccountsLayout.createSequentialGroup()
                                .addGroup(jpAccountsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addGroup(jpAccountsLayout.createSequentialGroup()
                                        .addComponent(jLabel26)
                                        .addGap(18, 18, 18)
                                        .addComponent(tfSearchAcc, javax.swing.GroupLayout.PREFERRED_SIZE, 300, javax.swing.GroupLayout.PREFERRED_SIZE))
                                    .addComponent(jPanel20, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addGroup(jpAccountsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(btnRestoreBackup)
                                    .addComponent(btnAddAccount, javax.swing.GroupLayout.Alignment.TRAILING)
                                    .addComponent(btnBackup, javax.swing.GroupLayout.Alignment.TRAILING))))))
                .addContainerGap(39, Short.MAX_VALUE))
        );
        jpAccountsLayout.setVerticalGroup(
            jpAccountsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jpAccountsLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jpAccountsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jpAccountsLayout.createSequentialGroup()
                        .addComponent(jPanel19, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(26, 26, 26))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jpAccountsLayout.createSequentialGroup()
                        .addComponent(btnAddAccount)
                        .addGap(18, 18, 18)))
                .addGroup(jpAccountsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jpAccountsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(jLabel26)
                        .addComponent(tfSearchAcc, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(btnBackup))
                .addGap(18, 18, 18)
                .addGroup(jpAccountsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jpAccountsLayout.createSequentialGroup()
                        .addComponent(jPanel20, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(jScrollPane9, javax.swing.GroupLayout.PREFERRED_SIZE, 332, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(btnRestoreBackup))
                .addContainerGap(35, Short.MAX_VALUE))
        );

        jtPOS.addTab("Authentication & Backup", jpAccounts);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(jtPOS, javax.swing.GroupLayout.PREFERRED_SIZE, 700, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(jtPOS)
                .addGap(573, 573, 573))
        );

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    private void pmnuiCustomerDeleteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_pmnuiCustomerDeleteActionPerformed
        // TODO add your handling code here:
        int option = JOptionPane.showConfirmDialog(this, "Are you sure?", "Confirm delete", JOptionPane.OK_CANCEL_OPTION);
           if (option != JOptionPane.OK_OPTION) {
               return;
            }
           if (this.customerDAOImpl.deleteCustomer(this.customerId)) {
              loadCustomers("*");
               JOptionPane.showMessageDialog(this, "Customer successfully deleted!", "System information", JOptionPane.INFORMATION_MESSAGE);
            } else {
               JOptionPane.showMessageDialog(this, "Error encountered, customer not deleted!", "System information", JOptionPane.WARNING_MESSAGE);
            }
    }//GEN-LAST:event_pmnuiCustomerDeleteActionPerformed

    private void pmnuiCustomerEditActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_pmnuiCustomerEditActionPerformed
        // TODO add your handling code here:
        int index = customerDAOImpl.getIndex(this.customerId);
        if (index == -1) {
            return;
        }
        Customer customer = customerDAOImpl.getAllCustomers().get(index);

        FrmEditCus frmEditCus = new FrmEditCus(this, true, customer);
        frmEditCus.setVisible(true);

        if (!frmEditCus.getUpdated()) {
            return;
        }

        if (this.customerDAOImpl.updateCustomer(this.customerId, frmEditCus.getCustomer())) {
            loadCustomers("*");
            JOptionPane.showMessageDialog(this, "Customer successfully updated!", "System information", JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this, "Error encountered, customer not updated!", "System information", JOptionPane.WARNING_MESSAGE);
        }
    }//GEN-LAST:event_pmnuiCustomerEditActionPerformed

    private void tblCustomersMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblCustomersMouseClicked
        // TODO add your handling code here:
         int row = tblCustomers.getSelectedRow();
        if (row != -1) {
            DefaultTableModel model = (DefaultTableModel) tblCustomers.getModel();
            this.customerId = model.getValueAt(row, 0).toString();
            pmnuCustomers.show(evt.getComponent(), evt.getX(), evt.getY());
        }
    }//GEN-LAST:event_tblCustomersMouseClicked

    private void btnAddCusActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAddCusActionPerformed
        // TODO add your handling code here:
        FrmAddCus frmAddCus = new FrmAddCus(this, true);
        frmAddCus.setVisible(true);

        if (frmAddCus.getCustomer() == null) {
            return;
        }

        if (this.customerDAOImpl.addCustomer(frmAddCus.getCustomer())) {
            loadCustomers("*");
            JOptionPane.showMessageDialog(this, "Customer successfully saved!", "System information", JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this, "Error encountered, customer not saved!", "System information", JOptionPane.WARNING_MESSAGE);
        }
    }//GEN-LAST:event_btnAddCusActionPerformed

    private void tfCusSearchCaretUpdate(javax.swing.event.CaretEvent evt) {//GEN-FIRST:event_tfCusSearchCaretUpdate
        // TODO add your handling code here:
        String keyword = tfCusSearch.getText();
        loadCustomers(keyword);
    }//GEN-LAST:event_tfCusSearchCaretUpdate

    private void btnAddProdActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAddProdActionPerformed
        // TODO add your handling code here:
        FrmAddProd frmAddProd = new FrmAddProd(this, true, this.categoryDAOImpl.getAllCategories());
        frmAddProd.setVisible(true);
            if (frmAddProd.getProduct() == null) {
                return;
            }
            if (this.productDAOImpl.addProduct(frmAddProd.getProduct())) {
                loadProducts("*");
                JOptionPane.showMessageDialog(this, "Product successfully saved!", "System information", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "Error encountered, product not saved!", "System information", JOptionPane.WARNING_MESSAGE);
            }
    }//GEN-LAST:event_btnAddProdActionPerformed

    private void btnAddCatActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAddCatActionPerformed
        // TODO add your handling code here:
        FrmAddCategory frmAddCategory = new FrmAddCategory(this, true);
        frmAddCategory.setVisible(true);
            if (frmAddCategory.getCategory() == null) {
            return;
            }
            if (this.categoryDAOImpl.addCategory(frmAddCategory.getCategory())) {
                loadProducts("*");
                JOptionPane.showMessageDialog(this, "Category successfully saved!", "System information", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "Error encountered, category not saved!", "System information", JOptionPane.WARNING_MESSAGE);
            }
    }//GEN-LAST:event_btnAddCatActionPerformed

    private void tfProdSearchActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_tfProdSearchActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_tfProdSearchActionPerformed

    private void tfProdSearchCaretUpdate(javax.swing.event.CaretEvent evt) {//GEN-FIRST:event_tfProdSearchCaretUpdate
        // TODO add your handling code here:
        String keyword = tfProdSearch.getText();
        loadProducts(keyword);
    }//GEN-LAST:event_tfProdSearchCaretUpdate

    private void tblProductsMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblProductsMouseClicked
        // TODO add your handling code here:
        int row = tblProducts.getSelectedRow();
        if (row != -1) {
            DefaultTableModel model = (DefaultTableModel) tblProducts.getModel();
            this.productId = model.getValueAt(row, 0).toString();

            int prodIndex = this.productDAOImpl.getIndex(this.productId);
            this.categoryId = (prodIndex != -1)
                    ? this.productDAOImpl.getAllProducts().get(prodIndex).getCategoryId()
                    : null;

            pmnuProducts.show(evt.getComponent(), evt.getX(), evt.getY());
        }
    }//GEN-LAST:event_tblProductsMouseClicked

    private void pmnuiProdEditActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_pmnuiProdEditActionPerformed
        // TODO add your handling code here:
        int index = productDAOImpl.getIndex(this.productId);
        if (index == -1) {
            return;
        }
        Product product = productDAOImpl.getAllProducts().get(index);

        FrmEditProd frmEditProd = new FrmEditProd(this, true, product, this.categoryDAOImpl.getAllCategories());
        frmEditProd.setVisible(true);

        if (!frmEditProd.getUpdated()) {
            return;
        }

        if (this.productDAOImpl.updateProduct(this.productId, frmEditProd.getProduct())) {
            loadProducts("*");
            JOptionPane.showMessageDialog(this, "Product successfully updated!", "System information", JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this, "Error encountered, product not updated!", "System information", JOptionPane.WARNING_MESSAGE);
        }
    }//GEN-LAST:event_pmnuiProdEditActionPerformed

    private void pmnuiProdDeleteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_pmnuiProdDeleteActionPerformed
        // TODO add your handling code here:
        int option = JOptionPane.showConfirmDialog(this, "Are you sure?", "Confirm delete", JOptionPane.OK_CANCEL_OPTION);
        if (option != JOptionPane.OK_OPTION) {
            return;
        }

        if (this.productDAOImpl.deleteProduct(this.productId)) {
            loadProducts("*");
            JOptionPane.showMessageDialog(this, "Product successfully deleted!", "System information", JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this, "Error encountered, product not deleted!", "System information", JOptionPane.WARNING_MESSAGE);
        }
    }//GEN-LAST:event_pmnuiProdDeleteActionPerformed

    private void btnCatEditActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCatEditActionPerformed
        // TODO add your handling code here:
         List<Category> categories = this.categoryDAOImpl.getAllCategories();
        if (categories.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No categories available!", "System information", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String[] names = new String[categories.size()];
        for (int i = 0; i < categories.size(); i++) {
            names[i] = categories.get(i).getCategoryName();
        }

        String selected = (String) JOptionPane.showInputDialog(this, "Select category to edit:", "Edit Category", JOptionPane.QUESTION_MESSAGE, null, names, names[0]);
        if (selected == null) {
            return;
        }
        
        Category category = null;
        for (Category c : categories) {
            if (c.getCategoryName().equals(selected)) {
                category = c;
                break;
            }
        }
        if (category == null) return;

        FrmEditCategory frmEditCategory = new FrmEditCategory(this, true, category);
        frmEditCategory.setVisible(true);

        if (!frmEditCategory.getUpdated()) {
            return;
        }
        
        if (this.categoryDAOImpl.updateCategory(category.getCategoryId(), frmEditCategory.getCategory())) {
            loadProducts("*");
            JOptionPane.showMessageDialog(this, "Category successfully updated!", "System information", JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this, "Error encountered, category not updated!", "System information", JOptionPane.WARNING_MESSAGE);
        }
    }//GEN-LAST:event_btnCatEditActionPerformed

    private void btnCatDeleteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCatDeleteActionPerformed
        // TODO add your handling code here:
        List<Category> categories = this.categoryDAOImpl.getAllCategories();
        if (categories.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No categories available!", "System information", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String[] names = new String[categories.size()];
        for (int i = 0; i < categories.size(); i++) {
            names[i] = categories.get(i).getCategoryName();
        }

        String selected = (String) JOptionPane.showInputDialog(this, "Select category to delete:", "Delete Category", JOptionPane.QUESTION_MESSAGE, null, names, names[0]);
        if (selected == null) {
            return;
        }
        
        String targetId = null;
        for (Category c : categories) {
            if (c.getCategoryName().equals(selected)) {
                targetId = c.getCategoryId();
                break;
            }
        }
        if (targetId == null) return;

        int option = JOptionPane.showConfirmDialog(this, "Are you sure?", "Confirm delete", JOptionPane.OK_CANCEL_OPTION);
        if (option != JOptionPane.OK_OPTION) {
            return;
        }

        if (this.categoryDAOImpl.deleteCategory(targetId)) {
            loadProducts("*");
            JOptionPane.showMessageDialog(this, "Category successfully deleted!", "System information", JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this, "Error encountered, category not deleted!", "System information", JOptionPane.WARNING_MESSAGE);
        }
    }//GEN-LAST:event_btnCatDeleteActionPerformed

    private void btnAddNewTransactionActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAddNewTransactionActionPerformed
        // TODO add your handling code here:
        FrmAddTransaction frmAddTrans = new FrmAddTransaction(this, true, this.customerDAOImpl, this.productDAOImpl);
        frmAddTrans.setVisible(true);
            if (frmAddTrans.getSale() == null) {
            return;
        }
            if (this.salesDAOImpl.addSale(frmAddTrans.getSale())) {
                loadTransactions("");
                loadProducts("");
                JOptionPane.showMessageDialog(this, "Transaction successfully saved!", "System information", JOptionPane.INFORMATION_MESSAGE);
            } else {
            JOptionPane.showMessageDialog(this, "Error encountered, Transaction ID may already exist!", "System information", JOptionPane.WARNING_MESSAGE);
        }
    }//GEN-LAST:event_btnAddNewTransactionActionPerformed

    private void tfSearchTransactionCaretUpdate(javax.swing.event.CaretEvent evt) {//GEN-FIRST:event_tfSearchTransactionCaretUpdate
        // TODO add your handling code here:
        String keyword = tfSearchTransaction.getText();
        loadTransactions(keyword);
    }//GEN-LAST:event_tfSearchTransactionCaretUpdate

    private void btnAddPaymentActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAddPaymentActionPerformed
        // TODO add your handling code here:
            FrmAddPayment frmAddPayment = new FrmAddPayment(this, true, this.salesDAOImpl, this.paymentDAOImpl);
frmAddPayment.setVisible(true);
if (frmAddPayment.getPayment() == null) {
return;
}
if (this.paymentDAOImpl.addPayment(frmAddPayment.getPayment())) {
loadPayments("*");
JOptionPane.showMessageDialog(this, "Payment successfully saved!", "System information", JOptionPane.INFORMATION_MESSAGE);
} else {
JOptionPane.showMessageDialog(this, "Error encountered, Payment ID may already exist!", "System information", JOptionPane.WARNING_MESSAGE);
}
    }//GEN-LAST:event_btnAddPaymentActionPerformed

    private void tfSearchPaymentsActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_tfSearchPaymentsActionPerformed
        // TODO add your handling code here:
        String keyword = tfSearchPayments.getText();
        loadPayments(keyword);
    }//GEN-LAST:event_tfSearchPaymentsActionPerformed

    private void btnAddAccountActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAddAccountActionPerformed
        // TODO add your handling code here:
        FrmAddAccount frmAddAcc = new FrmAddAccount(this, true);
        frmAddAcc.setVisible(true);
            if (frmAddAcc.getAccount() == null) {
                return;
                
}
if (this.accountDAOImpl.addAccount(frmAddAcc.getAccount())) {
loadAccounts("*");
JOptionPane.showMessageDialog(this, "Account successfully saved!", "System information", JOptionPane.INFORMATION_MESSAGE);
} else {
JOptionPane.showMessageDialog(this, "Error encountered, Account ID may already exist!", "System information", JOptionPane.WARNING_MESSAGE);
}
    }//GEN-LAST:event_btnAddAccountActionPerformed

    private void tblAccountsMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblAccountsMouseClicked
        // TODO add your handling code here:
        int row = tblAccounts.getSelectedRow();
if (row != -1) {
DefaultTableModel model = (DefaultTableModel) tblAccounts.getModel();
this.accountId = model.getValueAt(row, 0).toString();
pmnuAccounts.show(evt.getComponent(), evt.getX(), evt.getY());
}
    }//GEN-LAST:event_tblAccountsMouseClicked

    private void pmnuiAccountEditActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_pmnuiAccountEditActionPerformed
        // TODO add your handling code here:
        int index = this.accountDAOImpl.getIndex(this.accountId);
if (index == -1) {
return;
}
Account account = this.accountDAOImpl.getAllAccounts().get(index);
FrmEditAcc frmEditAcc = new FrmEditAcc(this, true, account);
frmEditAcc.setVisible(true);
if (!frmEditAcc.getUpdated()) {
return;
}
if (this.accountDAOImpl.updateAccount(this.accountId, frmEditAcc.getAccount())) {
loadAccounts("*");
JOptionPane.showMessageDialog(this, "Account successfully updated!", "System information", JOptionPane.INFORMATION_MESSAGE);
} else {
JOptionPane.showMessageDialog(this, "Error encountered, account not updated!", "System information", JOptionPane.WARNING_MESSAGE);
}
    }//GEN-LAST:event_pmnuiAccountEditActionPerformed

    private void tfSearchPaymentsCaretUpdate(javax.swing.event.CaretEvent evt) {//GEN-FIRST:event_tfSearchPaymentsCaretUpdate
        // TODO add your handling code here:
        String keyword = tfSearchPayments.getText();
loadPayments(keyword);
    }//GEN-LAST:event_tfSearchPaymentsCaretUpdate

    private void tfSearchAccCaretUpdate(javax.swing.event.CaretEvent evt) {//GEN-FIRST:event_tfSearchAccCaretUpdate
        // TODO add your handling code here:
        String keyword = tfSearchAcc.getText();
loadAccounts(keyword);
    }//GEN-LAST:event_tfSearchAccCaretUpdate

    private void pmnuiAccountDeleteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_pmnuiAccountDeleteActionPerformed
        // TODO add your handling code here:
        int option = JOptionPane.showConfirmDialog(this, "Are you sure?", "Confirm delete", JOptionPane.OK_CANCEL_OPTION);
if (option != JOptionPane.OK_OPTION) {
return;
}
if (this.accountDAOImpl.deleteAccount(this.accountId)) {
loadAccounts("*");
JOptionPane.showMessageDialog(this, "Account successfully deleted!", "System information", JOptionPane.INFORMATION_MESSAGE);
} else {
JOptionPane.showMessageDialog(this, "Error encountered, account not deleted!", "System information", JOptionPane.WARNING_MESSAGE);
}
    }//GEN-LAST:event_pmnuiAccountDeleteActionPerformed

    private void btnBackupActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBackupActionPerformed
        // TODO add your handling code here:
        JFileChooser chooser = new JFileChooser();
chooser.setDialogTitle("Select Backup Destination Folder");
chooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
return;
}
File selectedDir = chooser.getSelectedFile();
String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss"));
Path backupFolder = selectedDir.toPath().resolve("POS_Backup_" + timestamp);
String[] dataFiles = {"dbcus.dat", "dbprod.dat", "dbcat.dat", "dbsale.dat", "dbpayment.dat", "dbacc.dat"};
try {
Files.createDirectories(backupFolder);
int copiedCount = 0;
for (String fileName : dataFiles) {
Path source = Paths.get(fileName);
if (Files.exists(source)) {
Files.copy(source, backupFolder.resolve(fileName), StandardCopyOption.REPLACE_EXISTING);
copiedCount++;
}
}
if (copiedCount == 0) {
JOptionPane.showMessageDialog(this, "No data files found to back up yet.", "Backup Info", JOptionPane.INFORMATION_MESSAGE);
} else {
JOptionPane.showMessageDialog(this,
"Backup created successfully (" + copiedCount + " files) at:\n" + backupFolder.toAbsolutePath(),
"Backup Complete",
JOptionPane.INFORMATION_MESSAGE);
}
} catch (Exception e) {
JOptionPane.showMessageDialog(this, "Backup failed: " + e.getMessage(), "Backup Error", JOptionPane.ERROR_MESSAGE);
}
    }//GEN-LAST:event_btnBackupActionPerformed

    private void btnRestoreBackupActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRestoreBackupActionPerformed
        // TODO add your handling code here:
        JFileChooser chooser = new JFileChooser();
chooser.setDialogTitle("Select Backup Folder to Restore From");
chooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
if (chooser.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) {
return;
}
int confirm = JOptionPane.showConfirmDialog(this,
"Restoring will overwrite your current records with the selected backup. Continue?",
"Confirm Restore",
JOptionPane.OK_CANCEL_OPTION);
if (confirm != JOptionPane.OK_OPTION) {
return;
}
Path backupFolder = chooser.getSelectedFile().toPath();
String[] dataFiles = {"dbcus.dat", "dbprod.dat", "dbcat.dat", "dbsale.dat", "dbpayment.dat", "dbacc.dat"};
try {
int restoredCount = 0;
for (String fileName : dataFiles) {
Path backupFile = backupFolder.resolve(fileName);
if (Files.exists(backupFile)) {
Files.copy(backupFile, Paths.get(fileName), StandardCopyOption.REPLACE_EXISTING);
restoredCount++;
}
}
if (restoredCount == 0) {
JOptionPane.showMessageDialog(this, "No valid POS backup files (.dat) found in that folder.", "Restore Warning", JOptionPane.WARNING_MESSAGE);
return;
}
this.customerDAOImpl.loadFromFile();
this.categoryDAOImpl.loadFromFile();
this.productDAOImpl.loadFromFile();
this.salesDAOImpl.loadFromFile();
this.paymentDAOImpl.loadFromFile();
this.accountDAOImpl.loadFromFile();
loadCustomers("");
loadProducts("");
loadTransactions("");
loadPayments("");
loadAccounts("*");
JOptionPane.showMessageDialog(this,
"Backup restored successfully (" + restoredCount + " files reloaded)!",
"Restore Complete",
JOptionPane.INFORMATION_MESSAGE);
} catch (Exception e) {
JOptionPane.showMessageDialog(this, "Restore failed: " + e.getMessage(), "Restore Error", JOptionPane.ERROR_MESSAGE);
}
    }//GEN-LAST:event_btnRestoreBackupActionPerformed

    private void btnLoginActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLoginActionPerformed
        // TODO add your handling code here:
        if (this.accountDAOImpl.getAllAccounts().isEmpty()) {
            int setup = JOptionPane.showConfirmDialog(this,
                    "No authorized accounts exist yet. Create an initial account now?",
                    "Initial Setup",
                    JOptionPane.YES_NO_OPTION);
            if (setup == JOptionPane.YES_OPTION) {
                FrmAddAccount frmAddAcc = new FrmAddAccount(this, true);
                frmAddAcc.setVisible(true);
                if (frmAddAcc.getAccount() != null && this.accountDAOImpl.addAccount(frmAddAcc.getAccount())) {
                    loadAccounts("*");
                    this.loggedInAccount = frmAddAcc.getAccount();
                    setTabsUnlocked(true);
                    JOptionPane.showMessageDialog(this,
                            "Account created and logged in as " + this.loggedInAccount.getFirstName() + "!",
                            "Welcome",
                            JOptionPane.INFORMATION_MESSAGE);
                }
            }
            return;
        }

        FrmLogin frmLogin = new FrmLogin(this, true, this.accountDAOImpl);
        frmLogin.setVisible(true);

        if (frmLogin.getAuthenticatedAccount() != null) {
            this.loggedInAccount = frmLogin.getAuthenticatedAccount();
            setTabsUnlocked(true);
            JOptionPane.showMessageDialog(this,
                    "Welcome, " + this.loggedInAccount.getFirstName() + " " + this.loggedInAccount.getLastName() + "!",
                    "Login Successful",
                    JOptionPane.INFORMATION_MESSAGE);
        }
    }//GEN-LAST:event_btnLoginActionPerformed

    private void btnLogoutActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLogoutActionPerformed
        // TODO add your handling code here:
        int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to log out?", "Log Out", JOptionPane.OK_CANCEL_OPTION);
        if (confirm == JOptionPane.OK_OPTION) {
            this.loggedInAccount = null;
            setTabsUnlocked(false);
            JOptionPane.showMessageDialog(this, "You have been logged out.", "Session Info", JOptionPane.INFORMATION_MESSAGE);
        }
    }//GEN-LAST:event_btnLogoutActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ex) {
            logger.log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>
        
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ex) {
            logger.log(java.util.logging.Level.SEVERE, null, ex);
        }
        /* Create and display the form */
        java.awt.EventQueue.invokeLater(() -> new FrmMain().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAddAccount;
    private javax.swing.JButton btnAddCat;
    private javax.swing.JButton btnAddCus;
    private javax.swing.JButton btnAddNewTransaction;
    private javax.swing.JButton btnAddPayment;
    private javax.swing.JButton btnAddProd;
    private javax.swing.JButton btnBackup;
    private javax.swing.JButton btnCatDelete;
    private javax.swing.JButton btnCatEdit;
    private javax.swing.JButton btnLogin;
    private javax.swing.JButton btnLogout;
    private javax.swing.JButton btnRestoreBackup;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel13;
    private javax.swing.JLabel jLabel14;
    private javax.swing.JLabel jLabel15;
    private javax.swing.JLabel jLabel16;
    private javax.swing.JLabel jLabel17;
    private javax.swing.JLabel jLabel18;
    private javax.swing.JLabel jLabel19;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel25;
    private javax.swing.JLabel jLabel26;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JPanel jPanel10;
    private javax.swing.JPanel jPanel11;
    private javax.swing.JPanel jPanel12;
    private javax.swing.JPanel jPanel13;
    private javax.swing.JPanel jPanel14;
    private javax.swing.JPanel jPanel19;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel20;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JPanel jPanel5;
    private javax.swing.JPanel jPanel6;
    private javax.swing.JPanel jPanel7;
    private javax.swing.JPanel jPanel8;
    private javax.swing.JPanel jPanel9;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JScrollPane jScrollPane3;
    private javax.swing.JScrollPane jScrollPane4;
    private javax.swing.JScrollPane jScrollPane9;
    private javax.swing.JPanel jpAccounts;
    private javax.swing.JPanel jpCustomers;
    private javax.swing.JPanel jpDashboard;
    private javax.swing.JPanel jpPayments;
    private javax.swing.JPanel jpProducts;
    private javax.swing.JPanel jpSalesandTransaction;
    private javax.swing.JTabbedPane jtPOS;
    private javax.swing.JPopupMenu pmnuAccounts;
    private javax.swing.JPopupMenu pmnuCustomers;
    private javax.swing.JPopupMenu pmnuProducts;
    private javax.swing.JMenuItem pmnuiAccountDelete;
    private javax.swing.JMenuItem pmnuiAccountEdit;
    private javax.swing.JMenuItem pmnuiCustomerDelete;
    private javax.swing.JMenuItem pmnuiCustomerEdit;
    private javax.swing.JMenuItem pmnuiProdDelete;
    private javax.swing.JMenuItem pmnuiProdEdit;
    private javax.swing.JTable tblAccounts;
    private javax.swing.JTable tblCustomers;
    private javax.swing.JTable tblPayments;
    private javax.swing.JTable tblProducts;
    private javax.swing.JTable tblTransactions;
    private javax.swing.JTextField tfCusSearch;
    private javax.swing.JTextField tfInventoryAlert2;
    private javax.swing.JTextField tfInventoryAlter1;
    private javax.swing.JTextField tfLowStockProducts;
    private javax.swing.JTextField tfProdSearch;
    private javax.swing.JTextField tfSearchAcc;
    private javax.swing.JTextField tfSearchPayments;
    private javax.swing.JTextField tfSearchTransaction;
    private javax.swing.JTextField tfTodaysSale;
    private javax.swing.JTextField tfTotalCustomers;
    private javax.swing.JTextField tfTotalProducts;
    // End of variables declaration//GEN-END:variables
}
