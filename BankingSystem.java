package bank;
import java.sql.SQLException;
import java.util.List;
import java.util.Scanner;

public class BankingSystem {

    private static AccountDAO accountDAO = new AccountDAO();
    private static TransactionDAO transactionDAO = new TransactionDAO();

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);
        int choice = -1;

        while (choice != 0) {
            System.out.println("\n==== Online Banking System ====");
            System.out.println("1. Create Account");
            System.out.println("2. View All Accounts");
            System.out.println("3. Deposit");
            System.out.println("4. Withdraw");
            System.out.println("5. Transfer");
            System.out.println("0. Exit");
            System.out.print("Enter choice: ");

            choice = sc.nextInt();
            sc.nextLine();  // Consume newline

            try {
                switch (choice) {
                    case 1:
                        createAccount(sc);
                        break;
                    case 2:
                        viewAccounts();
                        break;
                    case 3:
                        deposit(sc);
                        break;
                    case 4:
                        withdraw(sc);
                        break;
                    case 5:
                        transfer(sc);
                        break;
                    case 0:
                        System.out.println("Exiting system. Goodbye!");
                        break;
                    default:
                        System.out.println("Invalid choice!");
                }
            } catch (SQLException e) {
                System.err.println("Database error: " + e.getMessage());
            }
        }

        sc.close();
    }

    private static void createAccount(Scanner sc) throws SQLException {
        System.out.print("Enter Account Holder Name: ");
        String name = sc.nextLine();
        System.out.print("Enter initial deposit: ");
        double initialDeposit = sc.nextDouble();
        accountDAO.createAccount(name, initialDeposit);

        // Add deposit transaction
        Account account = getLatestAccount(); // get last inserted account
        if (account != null) {
            transactionDAO.addTransaction(null, account.getAccountId(), initialDeposit, "Deposit");
        }
    }

    private static Account getLatestAccount() throws SQLException {
        List<Account> accounts = accountDAO.getAllAccounts();
        if (!accounts.isEmpty()) {
            return accounts.get(accounts.size() - 1);
        }
        return null;
    }

    private static void viewAccounts() throws SQLException {
        List<Account> accounts = accountDAO.getAllAccounts();
        System.out.println("\n-- All Accounts --");
        for (Account acc : accounts) {
            System.out.println(acc);
        }
    }

    private static void deposit(Scanner sc) throws SQLException {
        System.out.print("Enter Account ID: ");
        int accId = sc.nextInt();
        System.out.print("Enter amount to deposit: ");
        double amount = sc.nextDouble();

        Account acc = accountDAO.getAccountById(accId);
        if (acc == null) {
            System.out.println("Account not found!");
            return;
        }
        double newBalance = acc.getBalance() + amount;
        accountDAO.updateBalance(accId, newBalance);
        transactionDAO.addTransaction(null, accId, amount, "Deposit");
        System.out.println("Deposit successful. New Balance: " + newBalance);
    }

    private static void withdraw(Scanner sc) throws SQLException {
        System.out.print("Enter Account ID: ");
        int accId = sc.nextInt();
        System.out.print("Enter amount to withdraw: ");
        double amount = sc.nextDouble();

        Account acc = accountDAO.getAccountById(accId);
        if (acc == null) {
            System.out.println("Account not found!");
            return;
        }

        if (acc.getBalance() < amount) {
            System.out.println("Insufficient balance!");
            return;
        }

        double newBalance = acc.getBalance() - amount;
        accountDAO.updateBalance(accId, newBalance);
        transactionDAO.addTransaction(accId, null, amount, "Withdrawal");
        System.out.println("Withdrawal successful. New Balance: " + newBalance);
    }

    private static void transfer(Scanner sc) throws SQLException {
        System.out.print("Enter Sender Account ID: ");
        int fromAccId = sc.nextInt();
        System.out.print("Enter Receiver Account ID: ");
        int toAccId = sc.nextInt();
        System.out.print("Enter amount to transfer: ");
        double amount = sc.nextDouble();

        Account fromAcc = accountDAO.getAccountById(fromAccId);
        Account toAcc = accountDAO.getAccountById(toAccId);

        if (fromAcc == null || toAcc == null) {
            System.out.println("One or both accounts not found!");
            return;
        }

        if (fromAcc.getBalance() < amount) {
            System.out.println("Insufficient balance in sender's account!");
            return;
        }

        // Deduct from sender
        accountDAO.updateBalance(fromAccId, fromAcc.getBalance() - amount);
        // Add to receiver
        accountDAO.updateBalance(toAccId, toAcc.getBalance() + amount);

        transactionDAO.addTransaction(fromAccId, toAccId, amount, "Transfer");
        System.out.println("Transfer successful.");
    }
}
