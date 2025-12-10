import java.sql.*;
import java.util.Scanner;

public class BankManagementSystem {
    // MySQL connection details
    private static final String URL = "jdbc:mysql://localhost:3306/bank_db";
    private static final String USER = "root"; // your MySQL username
    private static final String PASSWORD = "Pooju@2244"; // your MySQL password

    public static void main(String[] args) {
        try (Scanner sc = new Scanner(System.in)) {
            Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
            System.out.println("Connected to the database successfully!");

            while (true) {
                System.out.println("\n=== BANK MANAGEMENT SYSTEM ===");
                System.out.println("1. Create Account");
                System.out.println("2. View Account");
                System.out.println("3. Deposit Money");
                System.out.println("4. Withdraw Money");
                System.out.println("5. Delete Account");
                System.out.println("6. Exit");
                System.out.print("Enter your choice: ");
                int choice = sc.nextInt();
                sc.nextLine(); // consume newline

                switch (choice) {
                    case 1 -> createAccount(conn, sc);
                    case 2 -> viewAccount(conn, sc);
                    case 3 -> depositMoney(conn, sc);
                    case 4 -> withdrawMoney(conn, sc);
                    case 5 -> deleteAccount(conn, sc);
                    case 6 -> {
                        System.out.println("Exiting... Thank you!");
                        conn.close();
                        System.exit(0);
                    }
                    default -> System.out.println("Invalid choice!");
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private static void createAccount(Connection conn, Scanner sc) {
        try {
            System.out.print("Enter Name: ");
            String name = sc.nextLine();
            System.out.print("Enter Email: ");
            String email = sc.nextLine();
            System.out.print("Enter Initial Deposit: ");
            double balance = sc.nextDouble();
            sc.nextLine(); // consume newline

            String sql = "INSERT INTO accounts (name, email, balance) VALUES (?, ?, ?)";
            PreparedStatement pst = conn.prepareStatement(sql);
            pst.setString(1, name);
            pst.setString(2, email);
            pst.setDouble(3, balance);
            pst.executeUpdate();
            System.out.println("Account created successfully!");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private static void viewAccount(Connection conn, Scanner sc) {
        try {
            System.out.print("Enter Account Number: ");
            int accNo = sc.nextInt();
            sc.nextLine();

            String sql = "SELECT * FROM accounts WHERE account_no = ?";
            PreparedStatement pst = conn.prepareStatement(sql);
            pst.setInt(1, accNo);
            ResultSet rs = pst.executeQuery();

            if (rs.next()) {
                System.out.println("Account No: " + rs.getInt("account_no"));
                System.out.println("Name: " + rs.getString("name"));
                System.out.println("Email: " + rs.getString("email"));
                System.out.println("Balance: " + rs.getDouble("balance"));
            } else {
                System.out.println("Account not found!");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private static void depositMoney(Connection conn, Scanner sc) {
        try {
            System.out.print("Enter Account Number: ");
            int accNo = sc.nextInt();
            System.out.print("Enter Amount to Deposit: ");
            double amount = sc.nextDouble();

            String sql = "UPDATE accounts SET balance = balance + ? WHERE account_no = ?";
            PreparedStatement pst = conn.prepareStatement(sql);
            pst.setDouble(1, amount);
            pst.setInt(2, accNo);
            int rows = pst.executeUpdate();

            if (rows > 0) {
                System.out.println("Amount deposited successfully!");
            } else {
                System.out.println("Account not found!");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private static void withdrawMoney(Connection conn, Scanner sc) {
        try {
            System.out.print("Enter Account Number: ");
            int accNo = sc.nextInt();
            System.out.print("Enter Amount to Withdraw: ");
            double amount = sc.nextDouble();

            String checkSql = "SELECT balance FROM accounts WHERE account_no = ?";
            PreparedStatement checkPst = conn.prepareStatement(checkSql);
            checkPst.setInt(1, accNo);
            ResultSet rs = checkPst.executeQuery();

            if (rs.next()) {
                double balance = rs.getDouble("balance");
                if (amount > balance) {
                    System.out.println("Insufficient balance!");
                } else {
                    String sql = "UPDATE accounts SET balance = balance - ? WHERE account_no = ?";
                    PreparedStatement pst = conn.prepareStatement(sql);
                    pst.setDouble(1, amount);
                    pst.setInt(2, accNo);
                    pst.executeUpdate();
                    System.out.println("Amount withdrawn successfully!");
                }
            } else {
                System.out.println("Account not found!");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private static void deleteAccount(Connection conn, Scanner sc) {
        try {
            System.out.print("Enter Account Number to Delete: ");
            int accNo = sc.nextInt();

            String sql = "DELETE FROM accounts WHERE account_no = ?";
            PreparedStatement pst = conn.prepareStatement(sql);
            pst.setInt(1, accNo);
            int rows = pst.executeUpdate();

            if (rows > 0) {
                System.out.println("Account deleted successfully!");
            } else {
                System.out.println("Account not found!");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
