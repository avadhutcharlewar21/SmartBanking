package com.bank.admin;

import java.sql.*;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.util.Scanner;

import com.bank.customer.CustomerRegistration;

public class SmartBank {

    // ============================
    // DATABASE CONNECTION
    // ============================

	private static final String driver = "oracle.jdbc.OracleDriver";
	private static final String DBurl = "jdbc:oracle:thin:@localhost:1521:xe";
	private static final String DBuname = "system";
	private static final String DBpwd = "avadhut";
	
  static Scanner sc= new Scanner (System.in);
	
	public static Connection connect() throws Exception {
		Class.forName(driver);
		Connection con = DriverManager.getConnection(DBurl, DBuname, DBpwd);
		System.out.println("Database connection created successfully.");
		return con;
	}

    // ============================
    // MODULE 1
    // SYSTEM OVERVIEW
    // ============================

    public static void main(String[] args) {

        while (true) {

            System.out.println("\n================================");
            System.out.println("       SMARTBANK SYSTEM");
            System.out.println("================================");

            System.out.println("1. Customer Registration");
            System.out.println("2. Customer Login");
            System.out.println("3. Admin Login");
            System.out.println("4. Exit");

            System.out.print("Enter Choice: ");
            int choice = sc.nextInt();
            sc.nextLine();

            try {

                switch (choice) {

                    case 1:
                        customerRegistration();
                        break;

                    case 2:
                        customerLogin();
                        break;

                    case 3:
                        adminLogin();
                        break;

                    case 4:
                        System.out.println("Thank you for using SmartBank.");
                        System.exit(0);
                        break;

                    default:
                        System.out.println("Invalid Choice");

                }

            } catch (Exception e) {

                e.printStackTrace();

            }
        }
    }


    // ============================
    // MODULE 2
    // CUSTOMER REGISTRATION
    // ============================

    static void customerRegistration() throws Exception {

        Connection con = connect();

        if (con != null) {
            try {
                CustomerRegistration.register(sc, con);
            } finally {
                con.close();
            }
        }
    }


    // ============================
    // MODULE 3
    // CUSTOMER LOGIN
    // ============================

    static void customerLogin() throws Exception {

        System.out.println("\n========== CUSTOMER LOGIN ==========");

        System.out.print("Enter Account Number: ");
        String accountNo = sc.nextLine();

        System.out.print("Enter PIN: ");
        String pin = sc.nextLine();


        Connection con = connect();

        String sql =
                "SELECT * FROM accounts " +
                "WHERE account_no=? AND pin=?";

        PreparedStatement ps =
                con.prepareStatement(sql);

        ps.setString(1, accountNo);
        ps.setString(2, pin);

        ResultSet rs = ps.executeQuery();

        if (rs.next()) {

            if (!rs.getString("status").equals("ACTIVE")) {

                System.out.println("Account is frozen.");
                con.close();
                return;
            }

            System.out.println("Login Successful!");

            con.close();

            customerDashboard(accountNo);

        } else {

            System.out.println("Invalid Account Number or PIN.");

            con.close();
        }
    }


    // ============================
    // MODULE 4
    // CUSTOMER DASHBOARD
    // ============================

    static void customerDashboard(String accountNo)
            throws Exception {

        while (true) {

            System.out.println("\n================================");
            System.out.println("       CUSTOMER DASHBOARD");
            System.out.println("================================");

            System.out.println("1. Check Account Balance");
            System.out.println("2. Deposit Money");
            System.out.println("3. Withdraw Money");
            System.out.println("4. Transfer Money");
            System.out.println("5. Mini Statement");
            System.out.println("6. Change PIN");
            System.out.println("7. Update Profile");
            System.out.println("8. Close Account");
            System.out.println("9. Logout");

            System.out.print("Enter Choice: ");
            int choice = sc.nextInt();
            sc.nextLine();


            switch (choice) {

                case 1:
                    checkBalance(accountNo);
                    break;

                case 2:
                    depositMoney(accountNo);
                    break;

                case 3:
                    withdrawMoney(accountNo);
                    break;

                case 4:
                    transferMoney(accountNo);
                    break;

                case 5:
                    miniStatement(accountNo);
                    break;

                case 6:
                    changePin(accountNo);
                    break;

                case 7:
                    updateProfile(accountNo);
                    break;

                case 8:
                    closeAccount(accountNo);
                    return;

                case 9:
                    System.out.println("Logout Successful.");
                    return;

                default:
                    System.out.println("Invalid Choice.");
            }
        }
    }


    // ============================
    // CHECK BALANCE
    // ============================

    static void checkBalance(String accountNo)
            throws Exception {

        Connection con = connect();

        String sql =
                "SELECT balance,status FROM accounts " +
                "WHERE account_no=?";

        PreparedStatement ps =
                con.prepareStatement(sql);

        ps.setString(1, accountNo);

        ResultSet rs = ps.executeQuery();

        if (rs.next()) {

            System.out.println("\nAccount Number : " + accountNo);
            System.out.println("Balance        : ₹"
                    + rs.getDouble("balance"));

            System.out.println("Status         : "
                    + rs.getString("status"));
        }

        con.close();
    }


    // ============================
    // MODULE 5
    // DEPOSIT MONEY
    // ============================

    static void depositMoney(String accountNo)
            throws Exception {

        System.out.println("\n========== DEPOSIT MONEY ==========");

        System.out.print("Enter Amount: ");
        double amount = sc.nextDouble();
        sc.nextLine();

        if (amount <= 0) {

            System.out.println("Invalid amount.");
            return;
        }


        Connection con = connect();

        try {

            con.setAutoCommit(false);


            // Get balance

            String selectSql =
                    "SELECT balance,status FROM accounts " +
                    "WHERE account_no=? FOR UPDATE";

            PreparedStatement select =
                    con.prepareStatement(selectSql);

            select.setString(1, accountNo);

            ResultSet rs = select.executeQuery();


            if (!rs.next()) {

                System.out.println("Account not found.");
                con.rollback();
                con.close();
                return;
            }


            if (!rs.getString("status").equals("ACTIVE")) {

                System.out.println("Account is not active.");
                con.rollback();
                con.close();
                return;
            }


            double oldBalance =
                    rs.getDouble("balance");

            double newBalance =
                    oldBalance + amount;


            // Update Account

            String updateSql =
                    "UPDATE accounts SET balance=? " +
                    "WHERE account_no=?";

            PreparedStatement update =
                    con.prepareStatement(updateSql);

            update.setDouble(1, newBalance);
            update.setString(2, accountNo);

            update.executeUpdate();


            // Insert Transaction

            String txnSql =
                    "INSERT INTO bank_transactions " +
                    "(account_no,type,amount,balance) " +
                    "VALUES (?,?,?,?)";

            PreparedStatement txn =
                    con.prepareStatement(txnSql);

            txn.setString(1, accountNo);
            txn.setString(2, "DEPOSIT");
            txn.setDouble(3, amount);
            txn.setDouble(4, newBalance);

            txn.executeUpdate();


            con.commit();

            System.out.println("\nDeposit Successful!");
            System.out.println("Amount     : ₹" + amount);
            System.out.println("New Balance: ₹" + newBalance);

            con.close();

        } catch (Exception e) {

            con.rollback();
            con.close();

            System.out.println("Transaction Failed.");
        }
    }


    // ============================
    // MODULE 6
    // WITHDRAW MONEY
    // ============================

    static void withdrawMoney(String accountNo)
            throws Exception {

        System.out.println("\n========== WITHDRAW MONEY ==========");

        System.out.print("Enter Amount: ");
        double amount = sc.nextDouble();
        sc.nextLine();

        if (amount <= 0) {

            System.out.println("Invalid amount.");
            return;
        }


        Connection con = connect();

        try {

            con.setAutoCommit(false);


            String sql =
                    "SELECT balance,status FROM accounts " +
                    "WHERE account_no=? FOR UPDATE";

            PreparedStatement ps =
                    con.prepareStatement(sql);

            ps.setString(1, accountNo);

            ResultSet rs = ps.executeQuery();


            if (!rs.next()) {

                System.out.println("Account not found.");
                con.rollback();
                con.close();
                return;
            }


            if (!rs.getString("status").equals("ACTIVE")) {

                System.out.println("Account is not active.");
                con.rollback();
                con.close();
                return;
            }


            double balance =
                    rs.getDouble("balance");


            if (balance < amount) {

                System.out.println("Insufficient Balance!");
                con.rollback();
                con.close();
                return;
            }


            double newBalance =
                    balance - amount;


            // Update balance

            String updateSql =
                    "UPDATE accounts SET balance=? " +
                    "WHERE account_no=?";

            PreparedStatement update =
                    con.prepareStatement(updateSql);

            update.setDouble(1, newBalance);
            update.setString(2, accountNo);

            update.executeUpdate();


            // Transaction record

            String txnSql =
                    "INSERT INTO bank_transactions " +
                    "(account_no,type,amount,balance) " +
                    "VALUES (?,?,?,?)";

            PreparedStatement txn =
                    con.prepareStatement(txnSql);

            txn.setString(1, accountNo);
            txn.setString(2, "WITHDRAW");
            txn.setDouble(3, amount);
            txn.setDouble(4, newBalance);

            txn.executeUpdate();


            con.commit();


            System.out.println("\nWithdrawal Successful!");
            System.out.println("Amount     : ₹" + amount);
            System.out.println("New Balance: ₹" + newBalance);

            con.close();

        } catch (Exception e) {

            con.rollback();
            con.close();

            System.out.println("Transaction Failed.");
        }
    }


    // ============================
    // MODULE 7
    // FUND TRANSFER
    // ============================

    static void transferMoney(String senderAccount)
            throws Exception {

        System.out.println("\n========== FUND TRANSFER ==========");

        System.out.print("Receiver Account: ");
        String receiverAccount = sc.nextLine();

        System.out.print("Amount: ");
        double amount = sc.nextDouble();
        sc.nextLine();


        if (amount <= 0) {

            System.out.println("Invalid amount.");
            return;
        }


        if (senderAccount.equals(receiverAccount)) {

            System.out.println("Cannot transfer to same account.");
            return;
        }


        Connection con = connect();

        try {

            con.setAutoCommit(false);


            // Sender

            String senderSql =
                    "SELECT balance,status FROM accounts " +
                    "WHERE account_no=? FOR UPDATE";

            PreparedStatement senderPs =
                    con.prepareStatement(senderSql);

            senderPs.setString(1, senderAccount);

            ResultSet senderRs =
                    senderPs.executeQuery();


            if (!senderRs.next()) {

                System.out.println("Sender account not found.");
                con.rollback();
                con.close();
                return;
            }


            double senderBalance =
                    senderRs.getDouble("balance");


            if (!senderRs.getString("status")
                    .equals("ACTIVE")) {

                System.out.println("Sender account is frozen.");
                con.rollback();
                con.close();
                return;
            }


            if (senderBalance < amount) {

                System.out.println("Insufficient Balance.");
                con.rollback();
                con.close();
                return;
            }


            // Receiver

            String receiverSql =
                    "SELECT balance,status FROM accounts " +
                    "WHERE account_no=? FOR UPDATE";

            PreparedStatement receiverPs =
                    con.prepareStatement(receiverSql);

            receiverPs.setString(1, receiverAccount);

            ResultSet receiverRs =
                    receiverPs.executeQuery();


            if (!receiverRs.next()) {

                System.out.println("Receiver account not found.");
                con.rollback();
                con.close();
                return;
            }


            if (!receiverRs.getString("status")
                    .equals("ACTIVE")) {

                System.out.println("Receiver account is frozen.");
                con.rollback();
                con.close();
                return;
            }


            double receiverBalance =
                    receiverRs.getDouble("balance");


            double newSenderBalance =
                    senderBalance - amount;

            double newReceiverBalance =
                    receiverBalance + amount;


            // Update sender

            String updateSender =
                    "UPDATE accounts SET balance=? " +
                    "WHERE account_no=?";

            PreparedStatement us =
                    con.prepareStatement(updateSender);

            us.setDouble(1, newSenderBalance);
            us.setString(2, senderAccount);

            us.executeUpdate();


            // Update receiver

            String updateReceiver =
                    "UPDATE accounts SET balance=? " +
                    "WHERE account_no=?";

            PreparedStatement ur =
                    con.prepareStatement(updateReceiver);

            ur.setDouble(1, newReceiverBalance);
            ur.setString(2, receiverAccount);

            ur.executeUpdate();


            // Sender transaction

            String txnSql =
                    "INSERT INTO bank_transactions " +
                    "(account_no,type,amount,balance,receiver_account) " +
                    "VALUES (?,?,?,?,?)";

            PreparedStatement txn =
                    con.prepareStatement(txnSql);

            txn.setString(1, senderAccount);
            txn.setString(2, "TRANSFER");
            txn.setDouble(3, amount);
            txn.setDouble(4, newSenderBalance);
            txn.setString(5, receiverAccount);

            txn.executeUpdate();


            // Receiver transaction

            String receiverTxnSql =
                    "INSERT INTO bank_transactions " +
                    "(account_no,type,amount,balance,receiver_account) " +
                    "VALUES (?,?,?,?,?)";

            PreparedStatement receiverTxn =
                    con.prepareStatement(receiverTxnSql);

            receiverTxn.setString(1, receiverAccount);
            receiverTxn.setString(2, "CREDIT");
            receiverTxn.setDouble(3, amount);
            receiverTxn.setDouble(4, newReceiverBalance);
            receiverTxn.setString(5, senderAccount);

            receiverTxn.executeUpdate();


            con.commit();


            System.out.println("\nTransfer Successful!");
            System.out.println("From   : " + senderAccount);
            System.out.println("To     : " + receiverAccount);
            System.out.println("Amount : ₹" + amount);

            con.close();

        } catch (Exception e) {

            con.rollback();
            con.close();

            System.out.println("Transfer Failed.");
        }
    }


    // ============================
    // MODULE 8
    // MINI STATEMENT
    // ============================

    static void miniStatement(String accountNo)
            throws Exception {

        System.out.println("\n========== MINI STATEMENT ==========");

        Connection con = connect();

        String sql =
                "SELECT txn_id,txn_date,type,amount,balance " +
                "FROM bank_transactions " +
                "WHERE account_no=? " +
                "ORDER BY txn_id DESC FETCH FIRST 10 ROWS ONLY";

        PreparedStatement ps =
                con.prepareStatement(sql);

        ps.setString(1, accountNo);

        ResultSet rs =
                ps.executeQuery();


        System.out.println(
                "--------------------------------------------------------");

        System.out.printf(
                "%-8s %-20s %-12s %-12s %-12s%n",
                "TXN ID",
                "DATE",
                "TYPE",
                "AMOUNT",
                "BALANCE");

        System.out.println(
                "--------------------------------------------------------");


        while (rs.next()) {

            System.out.printf(
                    "%-8d %-20s %-12s %-12.2f %-12.2f%n",

                    rs.getInt("txn_id"),

                    rs.getTimestamp("txn_date"),

                    rs.getString("type"),

                    rs.getDouble("amount"),

                    rs.getDouble("balance")
            );
        }


        con.close();
    }


    // ============================
    // MODULE 9
    // CHANGE PIN
    // ============================

    static void changePin(String accountNo)
            throws Exception {

        System.out.println("\n========== CHANGE PIN ==========");

        System.out.print("Enter Old PIN: ");
        String oldPin = sc.nextLine();

        System.out.print("Enter New PIN: ");
        String newPin = sc.nextLine();

        System.out.print("Confirm New PIN: ");
        String confirmPin = sc.nextLine();


        if (!newPin.equals(confirmPin)) {

            System.out.println("New PIN and Confirm PIN do not match.");
            return;
        }


        if (newPin.length() != 4) {

            System.out.println("PIN must contain 4 digits.");
            return;
        }


        Connection con = connect();


        String checkSql =
                "SELECT pin FROM accounts WHERE account_no=?";

        PreparedStatement check =
                con.prepareStatement(checkSql);

        check.setString(1, accountNo);

        ResultSet rs =
                check.executeQuery();


        if (!rs.next()) {

            System.out.println("Account not found.");
            con.close();
            return;
        }


        if (!rs.getString("pin").equals(oldPin)) {

            System.out.println("Old PIN is incorrect.");
            con.close();
            return;
        }


        String updateSql =
                "UPDATE accounts SET pin=? " +
                "WHERE account_no=?";

        PreparedStatement update =
                con.prepareStatement(updateSql);

        update.setString(1, newPin);
        update.setString(2, accountNo);

        update.executeUpdate();


        System.out.println("PIN Changed Successfully.");

        con.close();
    }


	// ============================
    // UPDATE PROFILE
    // ============================

    static void updateProfile(String accountNo)
            throws Exception {

        System.out.println("\n========== UPDATE PROFILE ==========");

        System.out.print("Enter New Mobile: ");
        String mobile = sc.nextLine();

        System.out.print("Enter New Email: ");
        String email = sc.nextLine();

        System.out.print("Enter New Address: ");
        String address = sc.nextLine();


        Connection con = connect();


        String sql =
                "UPDATE customers SET mobile=?, email=?, address=? " +
                "WHERE customer_id = " +
                "(SELECT customer_id FROM accounts WHERE account_no=?)";

        PreparedStatement ps =
                con.prepareStatement(sql);

        ps.setString(1, mobile);
        ps.setString(2, email);
        ps.setString(3, address);
        ps.setString(4, accountNo);

        int rows = ps.executeUpdate();


        if (rows > 0)
            System.out.println("Profile Updated Successfully.");
        else
            System.out.println("Profile Update Failed.");


        con.close();
    }


    // ============================
    // CLOSE ACCOUNT
    // ============================

    static void closeAccount(String accountNo)
            throws Exception {

        System.out.println("\n========== CLOSE ACCOUNT ==========");

        System.out.print("Are you sure? (YES/NO): ");
        String choice = sc.nextLine();


        if (!choice.equalsIgnoreCase("YES")) {

            System.out.println("Account closing cancelled.");
            return;
        }


        Connection con = connect();


        String sql =
                "UPDATE accounts SET status='CLOSED' " +
                "WHERE account_no=?";

        PreparedStatement ps =
                con.prepareStatement(sql);

        ps.setString(1, accountNo);

        ps.executeUpdate();


        System.out.println("Account Closed.");

        con.close();
    }


    // ============================
    // MODULE 10
    // ADMIN LOGIN
    // ============================

    static void adminLogin() throws Exception {

        System.out.println("\n========== ADMIN LOGIN ==========");

        System.out.print("Username: ");
        String username = sc.nextLine();

        System.out.print("Password: ");
        String password = sc.nextLine();


        Connection con = connect();


        String sql =
                "SELECT * FROM admin " +
                "WHERE username=? AND password=?";

        PreparedStatement ps =
                con.prepareStatement(sql);

        ps.setString(1, username);
        ps.setString(2, password);

        ResultSet rs =
                ps.executeQuery();


        if (rs.next()) {

            System.out.println("Admin Login Successful.");

            con.close();

            adminDashboard();

        } else {

            System.out.println("Invalid Admin Credentials.");

            con.close();
        }
    }


    // ============================
    // ADMIN DASHBOARD
    // ============================

    static void adminDashboard() throws Exception {

        while (true) {

            System.out.println("\n====================================");
            System.out.println("         ADMIN DASHBOARD");
            System.out.println("====================================");

            System.out.println("1. View All Customers");
            System.out.println("2. Search Customer");
            System.out.println("3. View All Accounts");
            System.out.println("4. View All Transactions");
            System.out.println("5. Search Transactions");
            System.out.println("6. Freeze Account");
            System.out.println("7. Unfreeze Account");
            System.out.println("8. Close Customer Account");
            System.out.println("9. Daily Transaction Summary");
            System.out.println("10. Logout");


            System.out.print("Enter Choice: ");

            int choice = sc.nextInt();
            sc.nextLine();


            switch (choice) {

                case 1:
                    viewAllCustomers();
                    break;

                case 2:
                    searchCustomer();
                    break;

                case 3:
                    viewAllAccounts();
                    break;

                case 4:
                    viewAllTransactions();
                    break;

                case 5:
                    searchTransactions();
                    break;

                case 6:
                    freezeAccount();
                    break;

                case 7:
                    unfreezeAccount();
                    break;

                case 8:
                    adminCloseAccount();
                    break;

                case 9:
                    dailySummary();
                    break;

                case 10:
                    System.out.println("Admin Logout.");
                    return;

                default:
                    System.out.println("Invalid Choice.");
            }
        }
    }


    // ============================
    // MODULE 11
    // SEARCH CUSTOMER
    // ============================

    static void searchCustomer() throws Exception {

        System.out.println("\n========== SEARCH CUSTOMER ==========");

        System.out.println("1. Customer ID");
        System.out.println("2. Account Number");
        System.out.println("3. Mobile Number");
        System.out.println("4. Email");
        System.out.println("5. PAN");

        System.out.print("Search By: ");

        int choice = sc.nextInt();
        sc.nextLine();


        System.out.print("Enter Value: ");

        String value = sc.nextLine();


        Connection con = connect();

        String sql = "";


        switch (choice) {

            case 1:

                sql =
                    "SELECT c.*,a.account_no,a.balance,a.status " +
                    "FROM customers c " +
                    "JOIN accounts a ON c.customer_id=a.customer_id " +
                    "WHERE c.customer_id=?";

                break;


            case 2:

                sql =
                    "SELECT c.*,a.account_no,a.balance,a.status " +
                    "FROM customers c " +
                    "JOIN accounts a ON c.customer_id=a.customer_id " +
                    "WHERE a.account_no=?";

                break;


            case 3:

                sql =
                    "SELECT c.*,a.account_no,a.balance,a.status " +
                    "FROM customers c " +
                    "JOIN accounts a ON c.customer_id=a.customer_id " +
                    "WHERE c.mobile=?";

                break;


            case 4:

                sql =
                    "SELECT c.*,a.account_no,a.balance,a.status " +
                    "FROM customers c " +
                    "JOIN accounts a ON c.customer_id=a.customer_id " +
                    "WHERE c.email=?";

                break;


            case 5:

                sql =
                    "SELECT c.*,a.account_no,a.balance,a.status " +
                    "FROM customers c " +
                    "JOIN accounts a ON c.customer_id=a.customer_id " +
                    "WHERE c.pan=?";

                break;


            default:

                System.out.println("Invalid Choice.");
                con.close();
                return;
        }


        PreparedStatement ps =
                con.prepareStatement(sql);

        ps.setString(1, value);

        ResultSet rs =
                ps.executeQuery();


        if (rs.next()) {

            System.out.println("\n========== CUSTOMER FOUND ==========");

            System.out.println(
                    "Customer ID : " +
                    rs.getString("customer_id"));

            System.out.println(
                    "Name        : " +
                    rs.getString("name"));

            System.out.println(
                    "Mobile      : " +
                    rs.getString("mobile"));

            System.out.println(
                    "Email       : " +
                    rs.getString("email"));

            System.out.println(
                    "Account No  : " +
                    rs.getString("account_no"));

            System.out.println(
                    "Balance     : ₹" +
                    rs.getDouble("balance"));

            System.out.println(
                    "Status      : " +
                    rs.getString("status"));

        } else {

            System.out.println("Customer Not Found.");
        }


        con.close();
    }


    // ============================
    // VIEW ALL CUSTOMERS
    // ============================

    static void viewAllCustomers()
            throws Exception {

        Connection con = connect();


        String sql =
                "SELECT * FROM customers";

        PreparedStatement ps =
                con.prepareStatement(sql);

        ResultSet rs =
                ps.executeQuery();


        System.out.println("\n========== ALL CUSTOMERS ==========");


        while (rs.next()) {

            System.out.println(
                    rs.getString("customer_id")
                    + " | "
                    + rs.getString("name")
                    + " | "
                    + rs.getString("mobile")
                    + " | "
                    + rs.getString("email")
                    + " | "
                    + rs.getString("status"));
        }


        con.close();
    }


    // ============================
    // VIEW ALL ACCOUNTS
    // ============================

    static void viewAllAccounts()
            throws Exception {

        Connection con = connect();


        String sql =
                "SELECT * FROM accounts";

        PreparedStatement ps =
                con.prepareStatement(sql);

        ResultSet rs =
                ps.executeQuery();


        System.out.println("\n========== ALL ACCOUNTS ==========");


        while (rs.next()) {

            System.out.println(
                    "Account: "
                    + rs.getString("account_no")
                    + " | Customer: "
                    + rs.getString("customer_id")
                    + " | Balance: ₹"
                    + rs.getDouble("balance")
                    + " | Status: "
                    + rs.getString("status"));
        }


        con.close();
    }


    // ============================
    // VIEW ALL TRANSACTIONS
    // ============================

    static void viewAllTransactions()
            throws Exception {

        Connection con = connect();


        String sql =
                "SELECT * FROM bank_transactions " +
                "ORDER BY txn_id DESC";

        PreparedStatement ps =
                con.prepareStatement(sql);

        ResultSet rs =
                ps.executeQuery();


        System.out.println("\n========== ALL TRANSACTIONS ==========");


        while (rs.next()) {

            System.out.println(
                    "Txn ID: "
                    + rs.getInt("txn_id")
                    + " | Account: "
                    + rs.getString("account_no")
                    + " | Type: "
                    + rs.getString("type")
                    + " | Amount: ₹"
                    + rs.getDouble("amount")
                    + " | Balance: ₹"
                    + rs.getDouble("balance")
                    + " | Date: "
                    + rs.getTimestamp("txn_date"));
        }


        con.close();
    }


    // ============================
    // SEARCH TRANSACTIONS
    // ============================

    static void searchTransactions()
            throws Exception {

        System.out.println("\n========== SEARCH TRANSACTIONS ==========");

        System.out.print("Enter Account Number: ");

        String accountNo =
                sc.nextLine();


        Connection con = connect();


        String sql =
                "SELECT * FROM bank_transactions " +
                "WHERE account_no=? " +
                "ORDER BY txn_id DESC";

        PreparedStatement ps =
                con.prepareStatement(sql);

        ps.setString(1, accountNo);

        ResultSet rs =
                ps.executeQuery();


        while (rs.next()) {

            System.out.println(
                    "Txn ID: "
                    + rs.getInt("txn_id")
                    + " | Type: "
                    + rs.getString("type")
                    + " | Amount: ₹"
                    + rs.getDouble("amount")
                    + " | Balance: ₹"
                    + rs.getDouble("balance")
                    + " | Date: "
                    + rs.getTimestamp("txn_date"));
        }


        con.close();
    }


    // ============================
    // MODULE 12
    // FREEZE ACCOUNT
    // ============================

    static void freezeAccount()
            throws Exception {

        System.out.println("\n========== FREEZE ACCOUNT ==========");

        System.out.print("Enter Account Number: ");

        String accountNo =
                sc.nextLine();


        Connection con = connect();


        String sql =
                "UPDATE accounts SET status='FROZEN' " +
                "WHERE account_no=?";

        PreparedStatement ps =
                con.prepareStatement(sql);

        ps.setString(1, accountNo);

        int rows =
                ps.executeUpdate();


        if (rows > 0)
            System.out.println("Account Frozen Successfully.");
        else
            System.out.println("Account Not Found.");


        con.close();
    }


    // ============================
    // UNFREEZE ACCOUNT
    // ============================

    static void unfreezeAccount()
            throws Exception {

        System.out.println("\n========== UNFREEZE ACCOUNT ==========");

        System.out.print("Enter Account Number: ");

        String accountNo =
                sc.nextLine();


        Connection con = connect();


        String sql =
                "UPDATE accounts SET status='ACTIVE' " +
                "WHERE account_no=?";

        PreparedStatement ps =
                con.prepareStatement(sql);

        ps.setString(1, accountNo);

        int rows =
                ps.executeUpdate();


        if (rows > 0)
            System.out.println("Account Unfrozen Successfully.");
        else
            System.out.println("Account Not Found.");


        con.close();
    }


    // ============================
    // ADMIN CLOSE ACCOUNT
    // ============================

    static void adminCloseAccount()
            throws Exception {

        System.out.println("\n========== CLOSE ACCOUNT ==========");

        System.out.print("Enter Account Number: ");

        String accountNo =
                sc.nextLine();


        Connection con = connect();


        String sql =
                "UPDATE accounts SET status='CLOSED' " +
                "WHERE account_no=?";

        PreparedStatement ps =
                con.prepareStatement(sql);

        ps.setString(1, accountNo);

        int rows =
                ps.executeUpdate();


        if (rows > 0)
            System.out.println("Account Closed Successfully.");
        else
            System.out.println("Account Not Found.");


        con.close();
    }


    // ============================
    // DAILY TRANSACTION SUMMARY
    // ============================

    static void dailySummary()
            throws Exception {

        System.out.println("\n========== DAILY SUMMARY ==========");

        Connection con = connect();


        String sql =
                "SELECT " +
                "COUNT(*) AS total_transactions, " +
                "COALESCE(SUM(CASE " +
                "WHEN type='DEPOSIT' THEN amount ELSE 0 END),0) AS deposits, " +
                "COALESCE(SUM(CASE " +
                "WHEN type='WITHDRAW' THEN amount ELSE 0 END),0) AS withdrawals, " +
                "COALESCE(SUM(CASE " +
                "WHEN type='TRANSFER' THEN amount ELSE 0 END),0) AS transfers " +
                "FROM bank_transactions " +
                "WHERE TRUNC(txn_date)=TRUNC(SYSDATE)";


        PreparedStatement ps =
                con.prepareStatement(sql);

        ResultSet rs =
                ps.executeQuery();


        if (rs.next()) {

            System.out.println(
                    "Total Transactions : "
                    + rs.getInt("total_transactions"));

            System.out.println(
                    "Total Deposits     : ₹"
                    + rs.getDouble("deposits"));

            System.out.println(
                    "Total Withdrawals   : ₹"
                    + rs.getDouble("withdrawals"));

            System.out.println(
                    "Total Transfers     : ₹"
                    + rs.getDouble("transfers"));
        }


        con.close();
    }
}