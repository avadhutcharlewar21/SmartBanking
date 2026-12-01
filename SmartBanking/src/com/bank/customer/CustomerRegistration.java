package com.bank.customer;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Date;
import java.util.Scanner;

public class CustomerRegistration {

    public static void register(Scanner sc, Connection con)
            throws Exception {

        System.out.println("\n========== CUSTOMER REGISTRATION ==========");

        System.out.print("Enter Name: ");
        String name = sc.nextLine();

        System.out.print("Enter Date of Birth (YYYY-MM-DD): ");
        String dob = sc.nextLine();

        System.out.print("Enter Mobile Number: ");
        String mobile = sc.nextLine();

        System.out.print("Enter Email: ");
        String email = sc.nextLine();

        System.out.print("Enter Address: ");
        String address = sc.nextLine();

        System.out.print("Enter Aadhar Number: ");
        String aadhar = sc.nextLine();

        System.out.print("Enter PAN Number: ");
        String pan = sc.nextLine();

        System.out.print("Enter Initial Deposit: ");
        double initialDeposit = sc.nextDouble();
        sc.nextLine();

        System.out.print("Create 4 Digit PIN: ");
        String pin = sc.nextLine();

        if (!mobile.matches("\\d{10}")) {
            System.out.println("Invalid mobile number.");
            return;
        }

        if (!pin.matches("\\d{4}")) {
            System.out.println("PIN must contain 4 digits.");
            return;
        }

        if (initialDeposit < 0) {
            System.out.println("Invalid initial deposit.");
            return;
        }

        String customerId =
                "CUST" + (System.currentTimeMillis() % 100000);

        String accountNo =
                "SB" + (System.currentTimeMillis() % 100000000);

        try {
            con.setAutoCommit(false);

            String checkSql =
                    "SELECT * FROM customers WHERE mobile=?";

            PreparedStatement check =
                    con.prepareStatement(checkSql);

            check.setString(1, mobile);

            ResultSet rs = check.executeQuery();

            if (rs.next()) {
                System.out.println(
                        "Mobile number already registered.");
                con.rollback();
                return;
            }

            String customerSql =
                    "INSERT INTO customers " +
                    "(customer_id,name,dob,mobile,email,address,aadhaar,pan,status) " +
                    "VALUES (?,?,?,?,?,?,?,?,?)";

            PreparedStatement ps =
                    con.prepareStatement(customerSql);

            ps.setString(1, customerId);
            ps.setString(2, name);
            ps.setDate(3, Date.valueOf(dob));
            ps.setString(4, mobile);
            ps.setString(5, email);
            ps.setString(6, address);
            ps.setString(7, aadhar);
            ps.setString(8, pan);
            ps.setString(9, "ACTIVE");

            ps.executeUpdate();

            String accountSql =
                    "INSERT INTO accounts " +
                    "(account_no,customer_id,pin,balance,status) " +
                    "VALUES (?,?,?,?,?)";

            PreparedStatement aps =
                    con.prepareStatement(accountSql);

            aps.setString(1, accountNo);
            aps.setString(2, customerId);
            aps.setString(3, pin);
            aps.setDouble(4, initialDeposit);
            aps.setString(5, "ACTIVE");

            aps.executeUpdate();

            if (initialDeposit > 0) {

                String txnSql =
                        "INSERT INTO bank_transactions " +
                        "(account_no,type,amount,balance) " +
                        "VALUES (?,?,?,?)";

                PreparedStatement txn =
                        con.prepareStatement(txnSql);

                txn.setString(1, accountNo);
                txn.setString(2, "DEPOSIT");
                txn.setDouble(3, initialDeposit);
                txn.setDouble(4, initialDeposit);

                txn.executeUpdate();
                txn.close();
            }

            con.commit();

            System.out.println("\nRegistration Successful!");
            System.out.println("Customer ID : " + customerId);
            System.out.println("Account No : " + accountNo);
            System.out.println("Initial Balance : " + initialDeposit);

            ps.close();
            aps.close();
            rs.close();
            check.close();

        } catch (Exception e) {
            con.rollback();
            throw e;
        } finally {
            con.setAutoCommit(true);
        }
    }
}