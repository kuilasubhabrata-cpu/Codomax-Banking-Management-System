import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

// Interface demonstrating Abstraction
interface BankingOperations {
    void deposit(double amount);
    void withdraw(double amount) throws InsufficientBalanceException;
    double getBalance();
    void printTransactionHistory();
}

// Custom Exception
class InsufficientBalanceException extends Exception {
    public InsufficientBalanceException(String message) {
        super(message);
    }
}

// Encapsulated Transaction model
class Transaction {
    private final String type;
    private final double amount;
    private final double postBalance;
    private final String timestamp;

    public Transaction(String type, double amount, double postBalance) {
        this.type = type;
        this.amount = amount;
        this.postBalance = postBalance;
        this.timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
    }

    @Override
    public String toString() {
        return String.format("[%s] %-12s | Amount: Rs. %10.2f | Balance: Rs. %10.2f",
                timestamp, type, amount, postBalance);
    }
}

// Abstract Base Class demonstrating Abstraction, Encapsulation, and Constructors
abstract class BankAccount implements BankingOperations {
    private final String accountNumber;
    private final String holderName;
    protected double balance;
    private final List<Transaction> transactions;

    public BankAccount(String accountNumber, String holderName, double initialDeposit) {
        this.accountNumber = accountNumber;
        this.holderName = holderName;
        this.balance = initialDeposit;
        this.transactions = new ArrayList<>();
        if (initialDeposit > 0) {
            recordTransaction("OPENING_DEP", initialDeposit);
        }
    }

    public String getAccountNumber() { return accountNumber; }
    public String getHolderName() { return holderName; }

    @Override
    public double getBalance() { return balance; }

    protected void recordTransaction(String type, double amount) {
        transactions.add(new Transaction(type, amount, this.balance));
    }

    @Override
    public void deposit(double amount) {
        if (amount <= 0) {
            System.out.println("Deposit amount must be positive.");
            return;
        }
        balance += amount;
        recordTransaction("DEPOSIT", amount);
        System.out.printf("Deposited Rs. %.2f successfully. Current Balance: Rs. %.2f%n", amount, balance);
    }

    @Override
    public void printTransactionHistory() {
        System.out.println("\n--- Transaction History for " + holderName + " (" + accountNumber + ") ---");
        if (transactions.isEmpty()) {
            System.out.println("No transactions yet.");
            return;
        }
        for (Transaction t : transactions) {
            System.out.println(t);
        }
    }

    // Polymorphic method to be overridden by subclasses
    public abstract String getAccountType();

    @Override
    public String toString() {
        return String.format("[%s] A/C: %s | Holder: %s | Balance: Rs. %.2f",
                getAccountType(), accountNumber, holderName, balance);
    }
}

// Subclass 1: Inheritance & Method Overriding
class SavingsAccount extends BankAccount {
    private static final double MIN_BALANCE = 500.0;
    private final double interestRate;

    public SavingsAccount(String accountNumber, String holderName, double initialDeposit, double interestRate) {
        super(accountNumber, holderName, initialDeposit);
        this.interestRate = interestRate;
    }

    @Override
    public void withdraw(double amount) throws InsufficientBalanceException {
        if (amount <= 0) {
            throw new InsufficientBalanceException("Withdrawal amount must be greater than zero.");
        }
        if (balance - amount < MIN_BALANCE) {
            throw new InsufficientBalanceException(
                    String.format("Minimum balance of Rs. %.2f must be maintained.", MIN_BALANCE));
        }
        balance -= amount;
        recordTransaction("WITHDRAW", amount);
        System.out.printf("Withdrew Rs. %.2f successfully. Remaining Balance: Rs. %.2f%n", amount, balance);
    }

    public void applyAnnualInterest() {
        double interest = balance * (interestRate / 100.0);
        balance += interest;
        recordTransaction("INTEREST", interest);
        System.out.printf("Interest of Rs. %.2f added at %.1f%% rate.%n", interest, interestRate);
    }

    @Override
    public String getAccountType() {
        return "SAVINGS";
    }
}

// Subclass 2: Inheritance & Method Overriding (Overdraft feature)
class CurrentAccount extends BankAccount {
    private final double overdraftLimit;

    public CurrentAccount(String accountNumber, String holderName, double initialDeposit, double overdraftLimit) {
        super(accountNumber, holderName, initialDeposit);
        this.overdraftLimit = overdraftLimit;
    }

    @Override
    public void withdraw(double amount) throws InsufficientBalanceException {
        if (amount <= 0) {
            throw new InsufficientBalanceException("Withdrawal amount must be greater than zero.");
        }
        if (balance + overdraftLimit < amount) {
            throw new InsufficientBalanceException(
                    String.format("Exceeds overdraft limit of Rs. %.2f.", overdraftLimit));
        }
        balance -= amount;
        recordTransaction("WITHDRAW", amount);
        System.out.printf("Withdrew Rs. %.2f successfully. Remaining Balance: Rs. %.2f%n", amount, balance);
    }

    @Override
    public String getAccountType() {
        return "CURRENT";
    }
}

public class BankingManagementSystem {
    private static final Map<String, BankAccount> accounts = new HashMap<>();
    private static final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        while (true) {
            System.out.println("\n=== Java Banking Management System ===");
            System.out.println("1. Open Savings Account");
            System.out.println("2. Open Current Account");
            System.out.println("3. Deposit Money");
            System.out.println("4. Withdraw Money");
            System.out.println("5. Check Balance & Account Info");
            System.out.println("6. View Transaction History");
            System.out.println("7. Apply Interest (Savings Accounts)");
            System.out.println("8. Exit");
            System.out.print("Select option: ");

            try {
                int choice = Integer.parseInt(scanner.nextLine().trim());
                switch (choice) {
                    case 1: createAccount(true); break;
                    case 2: createAccount(false); break;
                    case 3: handleDeposit(); break;
                    case 4: handleWithdraw(); break;
                    case 5: checkBalance(); break;
                    case 6: viewHistory(); break;
                    case 7: applyInterest(); break;
                    case 8:
                        System.out.println("Thank you for using Java Banking Management System!");
                        return;
                    default:
                        System.out.println("Invalid choice. Enter 1-8.");
                }
            } catch (NumberFormatException e) {
                System.out.println("Error: Enter a valid numeric input.");
            } catch (InsufficientBalanceException e) {
                System.out.println("Transaction Failed: " + e.getMessage());
            }
        }
    }

    private static void createAccount(boolean isSavings) {
        System.out.print("Enter Account Number: ");
        String accNo = scanner.nextLine().trim();
        if (accounts.containsKey(accNo)) {
            System.out.println("Account number already exists.");
            return;
        }
        System.out.print("Enter Account Holder Name: ");
        String name = scanner.nextLine().trim();
        System.out.print("Enter Initial Deposit (Rs.): ");
        double deposit = Double.parseDouble(scanner.nextLine().trim());

        BankAccount account = isSavings
                ? new SavingsAccount(accNo, name, deposit, 4.5)
                : new CurrentAccount(accNo, name, deposit, 10000.0);

        accounts.put(accNo, account);
        System.out.println("Account created successfully! -> " + account);
    }

    private static BankAccount findAccount() {
        System.out.print("Enter Account Number: ");
        String accNo = scanner.nextLine().trim();
        BankAccount acc = accounts.get(accNo);
        if (acc == null) {
            System.out.println("Account not found.");
        }
        return acc;
    }

    private static void handleDeposit() {
        BankAccount acc = findAccount();
        if (acc != null) {
            System.out.print("Enter Deposit Amount (Rs.): ");
            acc.deposit(Double.parseDouble(scanner.nextLine().trim()));
        }
    }

    private static void handleWithdraw() throws InsufficientBalanceException {
        BankAccount acc = findAccount();
        if (acc != null) {
            System.out.print("Enter Withdrawal Amount (Rs.): ");
            acc.withdraw(Double.parseDouble(scanner.nextLine().trim()));
        }
    }

    private static void checkBalance() {
        BankAccount acc = findAccount();
        if (acc != null) {
            System.out.println(acc);
        }
    }

    private static void viewHistory() {
        BankAccount acc = findAccount();
        if (acc != null) {
            acc.printTransactionHistory();
        }
    }

    private static void applyInterest() {
        BankAccount acc = findAccount();
        if (acc instanceof SavingsAccount) {
            ((SavingsAccount) acc).applyAnnualInterest();
        } else if (acc != null) {
            System.out.println("Interest calculation applies only to Savings Accounts.");
        }
    }
}
