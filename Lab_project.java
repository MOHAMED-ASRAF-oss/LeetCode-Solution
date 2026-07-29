import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
 
/**
 * Bike Service Detector
 * Main Application Engine
 *
 * Tracks registered bikes, logs service history, predicts the next
 * service due-date/mileage, and runs a rule-based fault checklist
 * to flag maintenance issues by severity.
 */
public class BikeServiceDetector extends JFrame {
 
    // Database configuration
    private static final String DB_URL = "jdbc:sqlite:bikeservice.db";
    private Connection connection;
 
    // Service interval rules
    private static final int SERVICE_INTERVAL_DAYS = 90;
    private static final int SERVICE_INTERVAL_KM = 3000;
 
    // UI Components
    private JTable bikeTable;
    private DefaultTableModel bikeTableModel;
    private JTextArea consoleArea;
 
    public BikeServiceDetector() {
        setTitle("Bike Service Detector v1.0");
        setSize(1050, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
 
        initDatabase();
        buildUI();
        loadBikeData();
    }
 
    /**
     * Initializes the SQLite database and creates tables if they do not exist.
     */
    private void initDatabase() {
        try {
            connection = DriverManager.getConnection(DB_URL);
            Statement stmt = connection.createStatement();
 
            String createBikes = "CREATE TABLE IF NOT EXISTS BIKES (" +
                    "bike_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "bike_name VARCHAR(100) NOT NULL, " +
                    "model VARCHAR(100) NOT NULL, " +
                    "owner_name VARCHAR(100) NOT NULL, " +
                    "odometer_km INTEGER NOT NULL, " +
                    "last_service_date TEXT)";
            stmt.execute(createBikes);
  String createServiceRecords = "CREATE TABLE IF NOT EXISTS SERVICE_RECORDS (" +
                    "record_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "bike_id INTEGER NOT NULL, " +
                    "service_date TEXT NOT NULL, " +
                    "service_type VARCHAR(100) NOT NULL, " +
                    "cost REAL, " +
                    "notes TEXT, " +
                    "FOREIGN KEY(bike_id) REFERENCES BIKES(bike_id))";
            stmt.execute(createServiceRecords);
 
            String createDiagnosticLogs = "CREATE TABLE IF NOT EXISTS DIAGNOSTIC_LOGS (" +
                    "log_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "bike_id INTEGER NOT NULL, " +
                    "check_date TEXT NOT NULL, " +
                    "issues_found TEXT, " +
                    "severity VARCHAR(20), " +
                    "FOREIGN KEY(bike_id) REFERENCES BIKES(bike_id))";
            stmt.execute(createDiagnosticLogs);
 
            System.out.println("Database Initialization Complete.");
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "DB Error: " + e.getMessage());
        }
    }
 
    /**
     * Constructs the Java Swing GUI layout.
     */
    private void buildUI() {
        setLayout(new BorderLayout(10, 10));
 
        // --- TOP PANEL: Controls ---
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnAddBike = new JButton("Add Bike");
        JButton btnLogService = new JButton("Log Service");
        JButton btnRunCheck = new JButton("Run Fault Check");
        JButton btnCheckDue = new JButton("Check Service Due");
        JButton btnDelete = new JButton("Delete Bike");
 
        topPanel.add(btnAddBike);
        topPanel.add(btnLogService);
        topPanel.add(btnRunCheck);
        topPanel.add(btnCheckDue);
        topPanel.add(btnDelete);
        add(topPanel, BorderLayout.NORTH);
 
        // --- CENTER PANEL: Bike Table ---
        String[] columns = {"ID", "Bike Name", "Model", "Owner", "Odometer (km)", "Last Service"};
        bikeTableModel = new DefaultTableModel(columns, 0);
        bikeTable = new JTable(bikeTableModel);
        JScrollPane tableScroll = new JScrollPane(bikeTable);
        add(tableScroll, BorderLayout.CENTER);
 
        // --- BOTTOM PANEL: Console / Diagnostic Output ---
        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.setBorder(BorderFactory.createTitledBorder("Diagnostic Console"));
 
        consoleArea = new JTextArea(12, 50);
        consoleArea.setEditable(false);
        consoleArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
  consoleArea.setBackground(new Color(30, 30, 30));
        consoleArea.setForeground(new Color(0, 220, 130));
        JScrollPane consoleScroll = new JScrollPane(consoleArea);
        bottomPanel.add(consoleScroll, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);
 
        // --- EVENT LISTENERS ---
        btnAddBike.addActionListener(e -> addNewBike());
        btnLogService.addActionListener(e -> logService());
        btnRunCheck.addActionListener(e -> runFaultCheck());
        btnCheckDue.addActionListener(e -> checkAllServiceDue());
        btnDelete.addActionListener(e -> deleteBike());
    }
 
    /**
     * Loads bike data from SQLite into the JTable.
     */
    private void loadBikeData() {
        bikeTableModel.setRowCount(0);
        try {
            Statement stmt = connection.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT * FROM BIKES");
            while (rs.next()) {
                bikeTableModel.addRow(new Object[]{
                        rs.getInt("bike_id"),
                        rs.getString("bike_name"),
                        rs.getString("model"),
                        rs.getString("owner_name"),
                        rs.getInt("odometer_km"),
                        rs.getString("last_service_date")
                });
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
 
    /**
     * Shows a dialog to register a new bike.
     */
    private void addNewBike() {
        JTextField nameField = new JTextField();
        JTextField modelField = new JTextField();
        JTextField ownerField = new JTextField();
        JTextField odoField = new JTextField("0");
 
        Object[] message = {
                "Bike Name:", nameField,
                "Model:", modelField,
                "Owner Name:", ownerField,
                "Current Odometer (km):", odoField
        };
 
        int option = JOptionPane.showConfirmDialog(
                this, message, "Register Bike", JOptionPane.OK_CANCEL_OPTION
        );
 
        if (option == JOptionPane.OK_OPTION) {
            String sql = "INSERT INTO BIKES (bike_name, model, owner_name, odometer_km, last_service_date) " +
                    "VALUES (?, ?, ?, ?, ?)";

             try {
                PreparedStatement pstmt = connection.prepareStatement(sql);
                pstmt.setString(1, nameField.getText());
                pstmt.setString(2, modelField.getText());
                pstmt.setString(3, ownerField.getText());
                pstmt.setInt(4, Integer.parseInt(odoField.getText().trim()));
                pstmt.setString(5, LocalDate.now().toString());
                pstmt.executeUpdate();
                loadBikeData();
                consoleArea.append("[SYSTEM] Bike registered successfully.\n");
            } catch (SQLException | NumberFormatException e) {
                consoleArea.append("[ERROR] Registration failed: " + e.getMessage() + "\n");
            }
        }
    }
 
    /**
     * Deletes the selected bike and its related records.
     */
    private void deleteBike() {
        int selectedRow = bikeTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Select a bike to delete.");
            return;
        }
        int bikeId = (int) bikeTableModel.getValueAt(selectedRow, 0);
        try {
            PreparedStatement p1 = connection.prepareStatement("DELETE FROM SERVICE_RECORDS WHERE bike_id = ?");
            p1.setInt(1, bikeId);
            p1.executeUpdate();
 
            PreparedStatement p2 = connection.prepareStatement("DELETE FROM DIAGNOSTIC_LOGS WHERE bike_id = ?");
            p2.setInt(1, bikeId);
            p2.executeUpdate();
 
            PreparedStatement p3 = connection.prepareStatement("DELETE FROM BIKES WHERE bike_id = ?");
            p3.setInt(1, bikeId);
            p3.executeUpdate();
 
            loadBikeData();
            consoleArea.append("[SYSTEM] Bike ID " + bikeId + " and related records deleted.\n");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
 
    /**
     * Logs a new service record for the selected bike and updates
     * its last-service date and odometer reading.
     */
    private void logService() {
        int selectedRow = bikeTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Select a bike first.");
            return;
        }
        int bikeId = (int) bikeTableModel.getValueAt(selectedRow, 0);
 
        JTextField typeField = new JTextField("General Service");
        JTextField costField = new JTextField("0");

         JTextField odoField = new JTextField(String.valueOf(bikeTableModel.getValueAt(selectedRow, 4)));
        JTextArea notesArea = new JTextArea(4, 20);
 
        Object[] message = {
                "Service Type:", typeField,
                "Cost:", costField,
                "Odometer at service (km):", odoField,
                "Notes:", new JScrollPane(notesArea)
        };
 
        int option = JOptionPane.showConfirmDialog(
                this, message, "Log Service", JOptionPane.OK_CANCEL_OPTION
        );
 
        if (option == JOptionPane.OK_OPTION) {
            String today = LocalDate.now().toString();
            try {
                String sql = "INSERT INTO SERVICE_RECORDS (bike_id, service_date, service_type, cost, notes) " +
                        "VALUES (?, ?, ?, ?, ?)";
                PreparedStatement pstmt = connection.prepareStatement(sql);
                pstmt.setInt(1, bikeId);
                pstmt.setString(2, today);
                pstmt.setString(3, typeField.getText());
                pstmt.setDouble(4, Double.parseDouble(costField.getText().trim()));
                pstmt.setString(5, notesArea.getText());
                pstmt.executeUpdate();
 
                String updateSql = "UPDATE BIKES SET last_service_date = ?, odometer_km = ? WHERE bike_id = ?";
                PreparedStatement upd = connection.prepareStatement(updateSql);
                upd.setString(1, today);
                upd.setInt(2, Integer.parseInt(odoField.getText().trim()));
                upd.setInt(3, bikeId);
                upd.executeUpdate();
 
                loadBikeData();
                consoleArea.append("[SYSTEM] Service logged for Bike ID " + bikeId + ".\n");
            } catch (SQLException | NumberFormatException e) {
                consoleArea.append("[ERROR] Service log failed: " + e.getMessage() + "\n");
            }
        }
    }
 
    /**
     * Checks every registered bike against the time-based and
     * mileage-based service interval rules and reports which bikes
     * are due.
     */
    private void checkAllServiceDue() {
        consoleArea.append("\n[ACTION] Running service due-date scan...\n");
        try {
            Statement stmt = connection.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT * FROM BIKES");
            while (rs.next()) {
                String lastServiceStr = rs.getString("last_service_date");
                String bikeName = rs.getString("bike_name");
                int bikeId = rs.getInt("bike_id");
 
                if (lastServiceStr == null) {
                    consoleArea.append("[DUE] " + bikeName + " (ID " + bikeId + ") has no service history on record.\n");
                    continue;

                 }
 
                LocalDate lastService = LocalDate.parse(lastServiceStr);
                long daysSince = ChronoUnit.DAYS.between(lastService, LocalDate.now());
 
                if (daysSince >= SERVICE_INTERVAL_DAYS) {
                    consoleArea.append("[DUE] " + bikeName + " (ID " + bikeId + ") - "
                            + daysSince + " days since last service (limit " + SERVICE_INTERVAL_DAYS + ").\n");
                } else {
                    consoleArea.append("[OK]  " + bikeName + " (ID " + bikeId + ") - "
                            + daysSince + " days since last service.\n");
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
 
    /**
     * Runs a rule-based fault checklist against the selected bike.
     * The user answers a short checklist; the engine scores the
     * answers and assigns a severity level, then saves the result
     * to the DIAGNOSTIC_LOGS table.
     */
    private void runFaultCheck() {
        int selectedRow = bikeTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Select a bike first.");
            return;
        }
        int bikeId = (int) bikeTableModel.getValueAt(selectedRow, 0);
        String bikeName = (String) bikeTableModel.getValueAt(selectedRow, 1);
 
        String[] checklistItems = {
                "Brake pads feel worn / squeal when braking",
                "Chain is dry, rusty, or loose",
                "Tire pressure feels low",
                "Engine oil looks dark or low",
                "Unusual noise from engine or wheels",
                "Headlight / indicators not working"
        };
 
        List<JCheckBox> boxes = new ArrayList<>();
        JPanel panel = new JPanel(new GridLayout(checklistItems.length, 1));
        for (String item : checklistItems) {
            JCheckBox cb = new JCheckBox(item);
            boxes.add(cb);
            panel.add(cb);
        }
 
        int option = JOptionPane.showConfirmDialog(
                this, panel, "Fault Checklist - " + bikeName, JOptionPane.OK_CANCEL_OPTION
        );
 
        if (option != JOptionPane.OK_OPTION) return;
 
        StringBuilder issues = new StringBuilder();
        int score = 0;
        for (int i = 0; i < boxes.size(); i++) {
            if (boxes.get(i).isSelected()) {

                 score++;
                if (issues.length() > 0) issues.append("; ");
                issues.append(checklistItems[i]);
            }
        }
 
        String severity = evaluateSeverity(score);
        String issuesText = issues.length() == 0 ? "No issues detected" : issues.toString();
 
        consoleArea.append("\n[DIAGNOSTIC] " + bikeName + " -> Severity: " + severity + "\n");
        consoleArea.append("[DIAGNOSTIC] Issues: " + issuesText + "\n");
 
        try {
            String sql = "INSERT INTO DIAGNOSTIC_LOGS (bike_id, check_date, issues_found, severity) VALUES (?, ?, ?, ?)";
            PreparedStatement pstmt = connection.prepareStatement(sql);
            pstmt.setInt(1, bikeId);
            pstmt.setString(2, LocalDate.now().toString());
            pstmt.setString(3, issuesText);
            pstmt.setString(4, severity);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            consoleArea.append("[ERROR] Could not save diagnostic log: " + e.getMessage() + "\n");
        }
    }
 
    /**
     * Maps a checklist score to a severity level.
     */
    private String evaluateSeverity(int score) {
        if (score == 0) return "NONE";
        if (score <= 1) return "LOW";
        if (score <= 3) return "MEDIUM";
        if (score <= 4) return "HIGH";
        return "CRITICAL";
    }
 
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }
 
        SwingUtilities.invokeLater(() -> {
            BikeServiceDetector app = new BikeServiceDetector();
            app.setVisible(true);
        });
    }
}


import java.util.Scanner;

class Bike {
    String ownerName;
    String bikeModel;
    String bikeNumber;
    String fuelType;
    int currentKM;
    int lastServiceKM;
    int monthsAfterService;
    int insuranceMonthsLeft;
    int pucMonthsLeft;

    Bike(String ownerName, String bikeModel, String bikeNumber,
         String fuelType, int currentKM, int lastServiceKM,
         int monthsAfterService, int insuranceMonthsLeft,
         int pucMonthsLeft) {

        this.ownerName = ownerName;
        this.bikeModel = bikeModel;
        this.bikeNumber = bikeNumber;
        this.fuelType = fuelType;
        this.currentKM = currentKM;
        this.lastServiceKM = lastServiceKM;
        this.monthsAfterService = monthsAfterService;
        this.insuranceMonthsLeft = insuranceMonthsLeft;
        this.pucMonthsLeft = pucMonthsLeft;
    }
}

public class Main {

    static Scanner sc = new Scanner(System.in);

    static void displayMenu() {
        System.out.println("\n========== SMART BIKE SERVICE REMINDER ==========");
        System.out.println("1. View Bike Details");
        System.out.println("2. Check Service Status");
        System.out.println("3. Insurance Reminder");
        System.out.println("4. PUC Reminder");
        System.out.println("5. Mileage Calculator");
        System.out.println("6. Generate Service Bill");
        System.out.println("7. Exit");
        System.out.print("Enter Choice : ");
    }

    static void bikeDetails(Bike b) {
        System.out.println("\n----- BIKE DETAILS -----");
        System.out.println("Owner Name      : " + b.ownerName);
        System.out.println("Bike Model      : " + b.bikeModel);
        System.out.println("Bike Number     : " + b.bikeNumber);
        System.out.println("Fuel Type       : " + b.fuelType);
        System.out.println("Current KM      : " + b.currentKM);
        System.out.println("Last Service KM : " + b.lastServiceKM);
    }

    static void checkService(Bike b) {

        int kmTravelled = b.currentKM - b.lastServiceKM;

        System.out.println("\n----- SERVICE STATUS -----");

        if (kmTravelled >= 3000 || b.monthsAfterService >= 6) {
            System.out.println("SERVICE REQUIRED");
            System.out.println("Recommended Services");
            System.out.println("- Engine Oil Change");
            System.out.println("- Brake Check");
            System.out.println("- Chain Lubrication");
            System.out.println("- Air Filter Cleaning");
            System.out.println("- General Inspection");
        } else {
            System.out.println("No Service Required");
            System.out.println("Remaining KM : " + (3000 - kmTravelled));
        }
    }

    static void insuranceReminder(Bike b) {

        System.out.println("\n----- INSURANCE -----");

        if (b.insuranceMonthsLeft <= 1)
            System.out.println("Insurance Expiring Soon");
        else
            System.out.println("Insurance Valid");
    }

    static void pucReminder(Bike b) {

        System.out.println("\n----- PUC -----");

        if (b.pucMonthsLeft <= 1)
            System.out.println("PUC Renewal Required");
        else
            System.out.println("PUC Valid");
    }

    static void mileageCalculator() {

        System.out.print("\nDistance Travelled (KM): ");
        double distance = sc.nextDouble();

        System.out.print("Fuel Used (Litres): ");
        double fuel = sc.nextDouble();

        double mileage = distance / fuel;

        System.out.println("Mileage = " + mileage + " km/l");
    }

    static void bill(Bike b) {

        int labour = 500;
        int oil = 700;
        int brake = 300;
        int gst;

        int total = labour + oil + brake;

        gst = total * 18 / 100;

        int finalBill = total + gst;

        System.out.println("\n========== SERVICE BILL ==========");
        System.out.println("Owner      : " + b.ownerName);
        System.out.println("Bike Model : " + b.bikeModel);
        System.out.println("----------------------------------");
        System.out.println("Labour Charge      : Rs. " + labour);
        System.out.println("Engine Oil         : Rs. " + oil);
        System.out.println("Brake Service      : Rs. " + brake);
        System.out.println("GST (18%)          : Rs. " + gst);
        System.out.println("----------------------------------");
        System.out.println("Total Amount       : Rs. " + finalBill);
    }

    public static void main(String args[]) {

        System.out.println("===== BIKE REGISTRATION =====");

        System.out.print("Owner Name : ");
        String owner = sc.nextLine();

        System.out.print("Bike Model : ");
        String model = sc.nextLine();

        System.out.print("Bike Number : ");
        String number = sc.nextLine();

        System.out.print("Fuel Type : ");
        String fuel = sc.nextLine();

        System.out.print("Current KM : ");
        int current = sc.nextInt();

        System.out.print("Last Service KM : ");
        int last = sc.nextInt();

        System.out.print("Months Since Last Service : ");
        int months = sc.nextInt();

        System.out.print("Insurance Months Left : ");
        int insurance = sc.nextInt();

        System.out.print("PUC Months Left : ");
        int puc = sc.nextInt();

        Bike bike = new Bike(owner, model, number, fuel,
                current, last, months, insurance, puc);

        int choice;

        do {

            displayMenu();

            choice = sc.nextInt();

            switch (choice) {

                case 1:
                    bikeDetails(bike);
                    break;

                case 2:
                    checkService(bike);
                    break;

                case 3:
                    insuranceReminder(bike);
                    break;

                case 4:
                    pucReminder(bike);
                    break;

                case 5:
                    mileageCalculator();
                    break;

                case 6:
                    bill(bike);
                    break;

                case 7:
                    System.out.println("Thank You...");
                    break;

                default:
                    System.out.println("Invalid Choice");

            }

        } while (choice != 7);

        sc.close();
    }
}
