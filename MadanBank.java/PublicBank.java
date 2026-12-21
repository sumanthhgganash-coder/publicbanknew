import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.print.Printable;
import java.awt.print.PrinterException;
import java.awt.print.PrinterJob;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Random;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;

public class PublicBank extends JFrame {

    static HashMap<String, String> pins = new HashMap<>();
    static HashMap<String, String> names = new HashMap<>();
    static HashMap<String, String> details = new HashMap<>();
    static HashMap<String, BigDecimal> balances = new HashMap<>();
    static HashMap<String, ArrayList<String>> history = new HashMap<>();

    static String currentAcc = "";

    final Color NAVY = new Color(13, 33, 71);
    final Color BLUE = new Color(31, 99, 214);
    final Color GREEN = new Color(16, 150, 100);
    final Color RED = new Color(205, 60, 60);
    final Color BG = new Color(240, 244, 250);

    CardLayout card = new CardLayout();
    JPanel main = new JPanel(card);

    JTextField regName, regAcc, regAmt, regPhone;
    JTextField regVillage, regAddress, regPincode;
    JPasswordField regPin;
    JComboBox<String> regDistrict;

    JTextField loginAcc;
    JPasswordField loginPin;

    JTextField amtField, transferAcc, transferAmt;
    JTextField billAmt, rechargeNum, rechargeAmt;

    JComboBox<String> billType;

    JLabel dashName, dashBalance, dashAccount, message;

    String[] districts = {
        "Bagalkot", "Ballari", "Belagavi", "Bengaluru Rural",
        "Bengaluru Urban", "Bidar", "Chamarajanagar",
        "Chikkaballapura", "Chikkamagaluru", "Chitradurga",
        "Dakshina Kannada", "Davanagere", "Dharwad", "Gadag",
        "Hassan", "Haveri", "Kalaburagi", "Kodagu", "Kolar",
        "Koppal", "Mandya", "Mysuru", "Raichur", "Ramanagara",
        "Shivamogga", "Tumakuru", "Udupi", "Uttara Kannada",
        "Vijayanagara", "Vijayapura", "Yadgir"
    };

    public PublicBank() {
        setTitle("PUBLIC BANK | Karnataka");
        setSize(1100, 780);
        setMinimumSize(new Dimension(900, 650));
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        main.add(registerPanel(), "register");
        main.add(loginPanel(), "login");
        main.add(detailsPanel(), "details");
        main.add(dashboardPanel(), "dashboard");

        add(main);
        card.show(main, "register");
        setVisible(true);
    }

    JLabel heading(String text, int size) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, size));
        label.setForeground(NAVY);
        return label;
    }

    JTextField field() {
        JTextField f = new JTextField();
        f.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        f.setPreferredSize(new Dimension(260, 38));
        return f;
    }

    JButton button(String text, Color color, Runnable action) {
        JButton b = new JButton(text);
        b.setBackground(color);
        b.setForeground(Color.WHITE);
        b.setFont(new Font("Segoe UI", Font.BOLD, 13));
        b.setFocusPainted(false);
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        b.setBorder(new EmptyBorder(12, 18, 12, 18));
        b.addActionListener(e -> action.run());
        return b;
    }

    JPanel box() {
        JPanel p = new JPanel();
        p.setBackground(Color.WHITE);
        p.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(210, 220, 235)),
            new EmptyBorder(15, 15, 15, 15)
        ));
        return p;
    }

    JPanel verticalBox() {
        JPanel p = box();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        return p;
    }

    void addField(JPanel p, String name, JComponent component) {
        p.add(new JLabel(name));
        p.add(component);
    }

    void error(String text) {
        JOptionPane.showMessageDialog(
            this, text, "PUBLIC BANK", JOptionPane.ERROR_MESSAGE
        );
    }

    void success(String text) {
        message.setForeground(GREEN);
        message.setText(text);
    }

    BigDecimal getAmount(String value) {
        BigDecimal amount = new BigDecimal(value.trim())
            .setScale(2, RoundingMode.UNNECESSARY);

        if (amount.signum() <= 0 ||
            amount.compareTo(new BigDecimal("10000000")) > 0) {
            throw new IllegalArgumentException();
        }

        return amount;
    }

    String money(BigDecimal amount) {
        return String.format("%,.2f", amount);
    }

    String generateAccountNumber() {
        Random random = new java.security.SecureRandom();
        String acc;

        do {
            StringBuilder number = new StringBuilder("10");

            for (int i = 0; i < 10; i++) {
                number.append(random.nextInt(10));
            }

            acc = number.toString();
        } while (pins.containsKey(acc));

        return acc;
    }

    void record(String account, String transaction) {
        String time = LocalDateTime.now().format(
            DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss")
        );

        history.get(account).add(time + " | " + transaction);
    }

    // ================= REGISTRATION =================

    JPanel registerPanel() {
        JPanel root = new JPanel(new BorderLayout(15, 15));
        root.setBackground(BG);
        root.setBorder(new EmptyBorder(25, 35, 25, 35));

        JPanel top = new JPanel();
        top.setBackground(NAVY);
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        top.setBorder(new EmptyBorder(20, 25, 20, 25));

        JLabel title = new JLabel("PUBLIC BANK");
        title.setFont(new Font("Segoe UI", Font.BOLD, 32));
        title.setForeground(Color.WHITE);

        JLabel subtitle = new JLabel("Karnataka Smart Banking");
        subtitle.setForeground(Color.WHITE);

        top.add(title);
        top.add(subtitle);

        JPanel form = box();
        form.setLayout(new GridLayout(0, 2, 15, 12));

        regName = field();
        regAcc = field();
        regAcc.setEditable(false);
        regAcc.setText("Auto-generated on creation");

        regPin = new JPasswordField();
        regAmt = field();
        regPhone = field();
        regVillage = field();
        regAddress = field();
        regPincode = field();
        regDistrict = new JComboBox<>(districts);

        addField(form, "Full Name *", regName);
        addField(form, "Account Number (Automatic)", regAcc);
        addField(form, "Create PIN (4-6 digits) *", regPin);
        addField(form, "Initial Deposit (Rs.) *", regAmt);
        addField(form, "Mobile Number *", regPhone);
        addField(form, "State", new JLabel("Karnataka"));
        addField(form, "District *", regDistrict);
        addField(form, "Village / Town *", regVillage);
        addField(form, "Home Address *", regAddress);
        addField(form, "Pincode *", regPincode);

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottom.setOpaque(false);

        bottom.add(button("EXISTING ACCOUNT LOGIN", BLUE,
            () -> card.show(main, "login")));

        bottom.add(button("CREATE ACCOUNT", GREEN, this::doRegister));

        root.add(top, BorderLayout.NORTH);
        root.add(new JScrollPane(form), BorderLayout.CENTER);
        root.add(bottom, BorderLayout.SOUTH);

        return root;
    }

    void doRegister() {
        try {
            String name = regName.getText().trim();
            String pin = new String(regPin.getPassword());
            String phone = regPhone.getText().trim();
            String village = regVillage.getText().trim();
            String address = regAddress.getText().trim();
            String pincode = regPincode.getText().trim();

            if (name.isEmpty() || village.isEmpty() ||
                address.isEmpty()) {
                error("Fill all required fields.");
                return;
            }

            if (!pin.matches("\\d{4,6}")) {
                error("PIN must contain 4-6 digits.");
                return;
            }

            if (!phone.matches("\\d{10}")) {
                error("Enter a valid 10-digit mobile number.");
                return;
            }

            if (!pincode.matches("\\d{6}")) {
                error("Enter a valid 6-digit pincode.");
                return;
            }

            BigDecimal amount = getAmount(regAmt.getText());
            String acc = generateAccountNumber();

            pins.put(acc, pin);
            names.put(acc, name);
            balances.put(acc, amount);

            details.put(acc,
                "District: " + regDistrict.getSelectedItem() +
                ", Karnataka | Village: " + village +
                " | Address: " + address +
                " | Pincode: " + pincode +
                " | Phone: " + phone
            );

            history.put(acc, new ArrayList<>());
            record(acc, "Account created | Opening deposit Rs. "
                + money(amount));

            currentAcc = acc;
            regAcc.setText(acc);

            JOptionPane.showMessageDialog(this,
                "Account created successfully!\n\n" +
                "Account Number: " + acc +
                "\nSave this number for future login.",
                "Account Created", JOptionPane.INFORMATION_MESSAGE);

            card.show(main, "details");

        } catch (Exception e) {
            error("Enter a valid initial deposit.");
        }
    }

    // ================= LOGIN =================

    JPanel loginPanel() {
        JPanel root = new JPanel(new GridBagLayout());
        root.setBackground(BG);

        JPanel p = verticalBox();
        p.setPreferredSize(new Dimension(400, 330));

        p.add(heading("Account Login", 26));
        p.add(Box.createVerticalStrut(15));

        loginAcc = field();
        loginPin = new JPasswordField();

        p.add(new JLabel("Account Number"));
        p.add(loginAcc);
        p.add(Box.createVerticalStrut(10));
        p.add(new JLabel("PIN"));
        p.add(loginPin);
        p.add(Box.createVerticalStrut(15));

        p.add(button("LOGIN", GREEN, () -> {
            String acc = loginAcc.getText().trim();
            String pin = new String(loginPin.getPassword());

            if (pins.containsKey(acc) && pins.get(acc).equals(pin)) {
                currentAcc = acc;
                loginPin.setText("");
                updateDashboard();
                card.show(main, "dashboard");
            } else {
                error("Invalid account number or PIN.");
            }
        }));

        p.add(Box.createVerticalStrut(8));
        p.add(button("CREATE NEW ACCOUNT", BLUE,
            () -> card.show(main, "register")));

        root.add(p);
        return root;
    }

    // ================= ACCOUNT DETAILS =================

    JPanel detailsPanel() {
        JPanel root = new JPanel(new BorderLayout(20, 20));
        root.setBackground(BG);
        root.setBorder(new EmptyBorder(30, 35, 30, 35));

        root.add(heading("Account Created Successfully", 28),
            BorderLayout.NORTH);

        JPanel center = new JPanel(new GridLayout(1, 2, 20, 20));
        center.setOpaque(false);

        JPanel customer = verticalBox();
        customer.add(heading("Customer Details", 20));
        customer.add(Box.createVerticalStrut(15));

        dashName = heading("", 20);
        dashAccount = new JLabel();
        customer.add(dashName);
        customer.add(dashAccount);

        JPanel bank = verticalBox();
        bank.add(heading("Bank Details", 20));
        bank.add(Box.createVerticalStrut(15));
        bank.add(new JLabel("Bank: PUBLIC BANK"));
        bank.add(new JLabel("Branch: Karnataka Main Branch"));
        bank.add(new JLabel("IFSC: PUBK0001234"));
        bank.add(new JLabel("Account Type: Savings"));
        bank.add(new JLabel("State: Karnataka"));

        center.add(customer);
        center.add(bank);

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottom.setOpaque(false);

        bottom.add(button("PRINT PASSBOOK", BLUE, this::printPassbook));
        bottom.add(button("DASHBOARD", GREEN, () -> {
            updateDashboard();
            card.show(main, "dashboard");
        }));

        root.add(center, BorderLayout.CENTER);
        root.add(bottom, BorderLayout.SOUTH);

        root.addHierarchyListener(e -> {
            if (root.isShowing() && !currentAcc.isEmpty()) {
                dashName.setText(names.get(currentAcc));
                dashAccount.setText("<html>Account: " + currentAcc +
                    "<br>Balance: Rs. " +
                    money(balances.get(currentAcc)) + "</html>");
            }
        });

        return root;
    }

    // ================= DASHBOARD =================

    JPanel dashboardPanel() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(BG);

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(NAVY);
        header.setBorder(new EmptyBorder(12, 20, 12, 20));

        JLabel title = new JLabel("PUBLIC BANK");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));

        header.add(title, BorderLayout.WEST);
        header.add(button("LOGOUT", RED, () -> {
            currentAcc = "";
            loginAcc.setText("");
            loginPin.setText("");
            regName.setText("");
            regAcc.setText("Auto-generated on creation");
            regPin.setText("");
            regAmt.setText("");
            regPhone.setText("");
            regVillage.setText("");
            regAddress.setText("");
            regPincode.setText("");
            card.show(main, "login");
        }), BorderLayout.EAST);

        JPanel content = new JPanel(new BorderLayout(12, 12));
        content.setBackground(BG);
        content.setBorder(new EmptyBorder(15, 20, 15, 20));

        JPanel balance = new JPanel();
        balance.setLayout(new BoxLayout(balance, BoxLayout.Y_AXIS));
        balance.setBackground(BLUE);
        balance.setBorder(new EmptyBorder(15, 20, 15, 20));

        dashName = new JLabel("Welcome");
        dashName.setForeground(Color.WHITE);

        dashAccount = new JLabel("Account Number");
        dashAccount.setForeground(Color.WHITE);

        dashBalance = new JLabel("Rs. 0.00");
        dashBalance.setFont(new Font("Segoe UI", Font.BOLD, 32));
        dashBalance.setForeground(Color.WHITE);

        balance.add(dashName);
        balance.add(dashAccount);
        balance.add(dashBalance);

        JPanel actions = new JPanel(new GridLayout(3, 3, 12, 12));
        actions.setOpaque(false);

        amtField = field();
        transferAcc = field();
        transferAmt = field();
        billAmt = field();
        rechargeNum = field();
        rechargeAmt = field();

        billType = new JComboBox<>(new String[]{
            "Electricity Bill", "Water Bill", "Gas Bill",
            "Internet Bill", "DTH Recharge"
        });

        JPanel deposit = verticalBox();
        deposit.add(heading("Deposit", 16));
        deposit.add(new JLabel("Amount"));
        deposit.add(amtField);
        deposit.add(button("DEPOSIT", GREEN, this::doDeposit));
        actions.add(deposit);

        actions.add(actionBox("Withdraw", "WITHDRAW", RED,
            this::doWithdraw));

        JPanel transfer = verticalBox();
        transfer.add(heading("Transfer", 16));
        transfer.add(new JLabel("Receiver Account"));
        transfer.add(transferAcc);
        transfer.add(new JLabel("Amount"));
        transfer.add(transferAmt);
        transfer.add(button("TRANSFER", BLUE, this::doTransfer));
        actions.add(transfer);

        JPanel bill = verticalBox();
        bill.add(heading("Bill Payment", 16));
        bill.add(billType);
        bill.add(billAmt);
        bill.add(button("PAY BILL", BLUE, this::doBillPay));
        actions.add(bill);

        JPanel recharge = verticalBox();
        recharge.add(heading("Mobile Recharge", 16));
        recharge.add(new JLabel("Mobile Number"));
        recharge.add(rechargeNum);
        recharge.add(new JLabel("Amount"));
        recharge.add(rechargeAmt);
        recharge.add(button("RECHARGE", GREEN, this::doRecharge));
        actions.add(recharge);

        actions.add(actionBox("Statement", "VIEW STATEMENT",
            NAVY, this::showStatement));

        actions.add(actionBox("Passbook", "PRINT PASSBOOK",
            BLUE, this::printPassbook));

        actions.add(actionBox("Balance Enquiry", "CHECK BALANCE",
            GREEN, this::balanceEnquiry));

        actions.add(actionBox("Change PIN", "CHANGE PIN",
            NAVY, this::changePin));

        message = new JLabel("Welcome to PUBLIC BANK!");
        message.setForeground(GREEN);

        content.add(balance, BorderLayout.NORTH);
        content.add(actions, BorderLayout.CENTER);
        content.add(message, BorderLayout.SOUTH);

        root.add(header, BorderLayout.NORTH);
        root.add(new JScrollPane(content), BorderLayout.CENTER);

        return root;
    }

    JPanel actionBox(String title, String btn, Color color,
                     Runnable action) {
        JPanel p = verticalBox();
        p.add(heading(title, 16));
        p.add(Box.createVerticalStrut(12));
        p.add(button(btn, color, action));
        return p;
    }

    void updateDashboard() {
        dashName.setText("Welcome, " + names.get(currentAcc));
        dashAccount.setText("Account: " + currentAcc);
        dashBalance.setText("Rs. " + money(balances.get(currentAcc)));
    }

    // ================= TRANSACTIONS =================

    void doDeposit() {
        try {
            BigDecimal amount = getAmount(amtField.getText());

            balances.put(currentAcc,
                balances.get(currentAcc).add(amount));

            record(currentAcc, "Deposited Rs. " + money(amount));
            amtField.setText("");
            updateDashboard();
            success("Money deposited successfully!");

        } catch (Exception e) {
            error("Enter a valid amount.");
        }
    }

    void doWithdraw() {
        String value = JOptionPane.showInputDialog(
            this, "Enter withdrawal amount:"
        );

        if (value == null) return;

        try {
            BigDecimal amount = getAmount(value);

            if (balances.get(currentAcc).compareTo(amount) < 0) {
                error("Insufficient balance.");
                return;
            }

            balances.put(currentAcc,
                balances.get(currentAcc).subtract(amount));

            record(currentAcc, "Withdrawn Rs. " + money(amount));
            updateDashboard();
            success("Withdrawal successful!");

        } catch (Exception e) {
            error("Enter a valid amount.");
        }
    }

    void doTransfer() {
        try {
            String receiver = transferAcc.getText().trim();
            BigDecimal amount = getAmount(transferAmt.getText());

            if (!pins.containsKey(receiver)) {
                error("Receiver account does not exist.");
                return;
            }

            if (receiver.equals(currentAcc)) {
                error("Cannot transfer to your own account.");
                return;
            }

            if (balances.get(currentAcc).compareTo(amount) < 0) {
                error("Insufficient balance.");
                return;
            }

            int confirm = JOptionPane.showConfirmDialog(this,
                "Transfer Rs. " + money(amount) + " to " +
                names.get(receiver) + "?\nAccount: " + receiver,
                "Confirm Transfer", JOptionPane.YES_NO_OPTION);

            if (confirm != JOptionPane.YES_OPTION) return;

            balances.put(currentAcc,
                balances.get(currentAcc).subtract(amount));

            balances.put(receiver,
                balances.get(receiver).add(amount));

            record(currentAcc, "Transferred Rs. " +
                money(amount) + " to " + receiver);

            record(receiver, "Received Rs. " +
                money(amount) + " from " + currentAcc);

            transferAcc.setText("");
            transferAmt.setText("");
            updateDashboard();
            success("Transfer successful!");

        } catch (Exception e) {
            error("Enter valid transfer details.");
        }
    }

    void doBillPay() {
        try {
            BigDecimal amount = getAmount(billAmt.getText());

            if (balances.get(currentAcc).compareTo(amount) < 0) {
                error("Insufficient balance.");
                return;
            }

            String type = billType.getSelectedItem().toString();

            balances.put(currentAcc,
                balances.get(currentAcc).subtract(amount));

            record(currentAcc, type + " paid Rs. " + money(amount));
            billAmt.setText("");
            updateDashboard();
            success("Bill paid successfully!");

        } catch (Exception e) {
            error("Enter a valid amount.");
        }
    }

    void doRecharge() {
        try {
            String mobile = rechargeNum.getText().trim();
            BigDecimal amount = getAmount(rechargeAmt.getText());

            if (!mobile.matches("\\d{10}")) {
                error("Enter a valid 10-digit mobile number.");
                return;
            }

            if (balances.get(currentAcc).compareTo(amount) < 0) {
                error("Insufficient balance.");
                return;
            }

            balances.put(currentAcc,
                balances.get(currentAcc).subtract(amount));

            record(currentAcc, "Recharge Rs. " +
                money(amount) + " for " + mobile);

            rechargeNum.setText("");
            rechargeAmt.setText("");
            updateDashboard();
            success("Recharge successful!");

        } catch (Exception e) {
            error("Enter valid recharge details.");
        }
    }

    // ================= NEW FEATURES =================

    void balanceEnquiry() {
        JOptionPane.showMessageDialog(this,
            "Account Number: " + currentAcc +
            "\nAvailable Balance: Rs. " +
            money(balances.get(currentAcc)),
            "Balance Enquiry", JOptionPane.INFORMATION_MESSAGE);
    }

    void changePin() {
        JPasswordField oldPin = new JPasswordField();
        JPasswordField newPin = new JPasswordField();
        JPasswordField confirmPin = new JPasswordField();

        JPanel p = new JPanel(new GridLayout(0, 1, 5, 5));
        p.add(new JLabel("Current PIN"));
        p.add(oldPin);
        p.add(new JLabel("New PIN (4-6 digits)"));
        p.add(newPin);
        p.add(new JLabel("Confirm New PIN"));
        p.add(confirmPin);

        int result = JOptionPane.showConfirmDialog(this, p,
            "Change PIN", JOptionPane.OK_CANCEL_OPTION);

        if (result != JOptionPane.OK_OPTION) return;

        String oldValue = new String(oldPin.getPassword());
        String newValue = new String(newPin.getPassword());
        String confirmValue = new String(confirmPin.getPassword());

        if (!pins.get(currentAcc).equals(oldValue)) {
            error("Incorrect current PIN.");
            return;
        }

        if (!newValue.matches("\\d{4,6}")) {
            error("New PIN must contain 4-6 digits.");
            return;
        }

        if (!newValue.equals(confirmValue)) {
            error("New PINs do not match.");
            return;
        }

        pins.put(currentAcc, newValue);
        record(currentAcc, "PIN changed");
        success("PIN changed successfully!");
    }

    // ================= PASSBOOK =================

    String passbookContent() {
        StringBuilder sb = new StringBuilder();

        sb.append("                 PUBLIC BANK\n");
        sb.append("            SAVINGS ACCOUNT PASSBOOK\n");
        sb.append("============================================\n");
        sb.append("Branch: Karnataka Main Branch\n");
        sb.append("IFSC: PUBK0001234\n");
        sb.append("Name: ").append(names.get(currentAcc)).append("\n");
        sb.append("Account: ").append(currentAcc).append("\n");
        sb.append("Account Type: Savings\n");
        sb.append("Balance: Rs. ")
            .append(money(balances.get(currentAcc))).append("\n");
        sb.append("============================================\n");
        sb.append("TRANSACTION HISTORY\n");
        sb.append("--------------------------------------------\n");

        for (String transaction : history.get(currentAcc)) {
            sb.append(transaction).append("\n");
        }

        sb.append("============================================\n");
        sb.append("Generated: ").append(LocalDateTime.now().format(
            DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss")
        )).append("\n");

        return sb.toString();
    }

    void showStatement() {
        JTextArea area = new JTextArea(passbookContent(), 20, 65);
        area.setEditable(false);
        area.setFont(new Font("Monospaced", Font.PLAIN, 12));

        JOptionPane.showMessageDialog(this,
            new JScrollPane(area), "Account Statement",
            JOptionPane.INFORMATION_MESSAGE);
    }

    void printPassbook() {
        JTextArea area = new JTextArea(passbookContent());
        area.setFont(new Font("Monospaced", Font.PLAIN, 10));
        area.setEditable(false);

        PrinterJob job = PrinterJob.getPrinterJob();
        job.setJobName("PUBLIC BANK Passbook - " + currentAcc);

        job.setPrintable((graphics, pageFormat, pageIndex) -> {
            if (pageIndex > 0) return Printable.NO_SUCH_PAGE;

            Graphics2D g = (Graphics2D) graphics;
            g.translate(pageFormat.getImageableX(),
                        pageFormat.getImageableY());

            g.setFont(new Font("Monospaced", Font.PLAIN, 9));

            String[] lines = area.getText().split("\n");
            int y = 12;

            for (String line : lines) {
                g.drawString(line, 0, y);
                y += 12;
            }

            return Printable.PAGE_EXISTS;
        });

        try {
            if (job.printDialog()) {
                job.print();
                success("Passbook sent to printer.");
            }
        } catch (PrinterException e) {
            error("Printing failed: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(PublicBank::new);
    }
}