import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/**
 * A simple GUI Bank Balance application.
 * Allows the user to set an initial balance, deposit funds, withdraw funds,
 * and view their remaining balance before exiting.
 */
public class BankBalanceApp extends JFrame implements ActionListener {
    
    // BankAccount instance to hold our logic/state
    private BankAccount account;

    // GUI Components
    private JTextField amountInput;
    private JLabel statusLabel;
    private JButton setBalanceBtn;
    private JButton depositBtn;
    private JButton withdrawBtn;
    private JButton exitBtn;

    public BankBalanceApp() {
        // Set up the main window (JFrame)
        setTitle("Bank Balance Application");
        setSize(450, 250);
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE); // Handled by Exit button
        setLocationRelativeTo(null); // Center the window on the screen

        // Create the main JPanel with a GridLayout
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new GridLayout(4, 1, 10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // 1. Status/Display Label
        statusLabel = new JLabel("Please enter your initial balance and click 'Set Balance'.", SwingConstants.CENTER);
        statusLabel.setFont(new Font("Arial", Font.BOLD, 12));
        mainPanel.add(statusLabel);

        // 2. Input Field Panel
        JPanel inputPanel = new JPanel(new FlowLayout());
        inputPanel.add(new JLabel("Amount: $"));
        amountInput = new JTextField(15);
        inputPanel.add(amountInput);
        mainPanel.add(inputPanel);

        // 3. Action Buttons Panel
        JPanel buttonPanel = new JPanel(new FlowLayout());
        setBalanceBtn = new JButton("Set Initial Balance");
        depositBtn = new JButton("Deposit");
        withdrawBtn = new JButton("Withdraw");

        // Disable deposit/withdraw until the account is initialized
        depositBtn.setEnabled(false);
        withdrawBtn.setEnabled(false);

        buttonPanel.add(setBalanceBtn);
        buttonPanel.add(depositBtn);
        buttonPanel.add(withdrawBtn);
        mainPanel.add(buttonPanel);

        // 4. Exit Button Panel
        JPanel exitPanel = new JPanel(new FlowLayout());
        exitBtn = new JButton("Exit Application");
        exitPanel.add(exitBtn);
        mainPanel.add(exitPanel);

        // Attach ActionListeners to the buttons
        setBalanceBtn.addActionListener(this);
        depositBtn.addActionListener(this);
        withdrawBtn.addActionListener(this);
        exitBtn.addActionListener(this);

        // Add main panel to the frame
        add(mainPanel);
    }

    /**
     * Handles all button click events.
     */
    @Override
    public void actionPerformed(ActionEvent e) {
        // Handle Exit securely
        if (e.getSource() == exitBtn) {
            String exitMessage = (account != null) 
                ? String.format("Final Remaining Balance: $%.2f\nThank you for banking with us!", account.getBalance())
                : "No account was created.\nThank you for using the app!";
            
            JOptionPane.showMessageDialog(this, exitMessage, "Exiting Application", JOptionPane.INFORMATION_MESSAGE);
            System.exit(0);
        }

        // For all other buttons, we need to read the amount input
        String inputText = amountInput.getText().trim();
        if (inputText.isEmpty()) {
            statusLabel.setText("Error: Please enter a numeric amount.");
            return;
        }

        try {
            double amount = Double.parseDouble(inputText);

            if (amount < 0) {
                statusLabel.setText("Error: Amount cannot be negative.");
                return;
            }

            // Handle specific button logic
            if (e.getSource() == setBalanceBtn) {
                account = new BankAccount(amount);
                
                // Update UI state
                setBalanceBtn.setEnabled(false);
                depositBtn.setEnabled(true);
                withdrawBtn.setEnabled(true);
                
                statusLabel.setText(String.format("Account created. Current Balance: $%.2f", account.getBalance()));
                amountInput.setText("");
                
            } else if (e.getSource() == depositBtn) {
                account.deposit(amount);
                statusLabel.setText(String.format("Successfully deposited $%.2f. Current Balance: $%.2f", amount, account.getBalance()));
                amountInput.setText("");
                
            } else if (e.getSource() == withdrawBtn) {
                boolean success = account.withdraw(amount);
                if (success) {
                    statusLabel.setText(String.format("Successfully withdrew $%.2f. Current Balance: $%.2f", amount, account.getBalance()));
                    amountInput.setText("");
                } else {
                    statusLabel.setText(String.format("Insufficient funds! Your balance is only $%.2f", account.getBalance()));
                }
            }
            
        } catch (NumberFormatException ex) {
            statusLabel.setText("Error: Invalid format. Please enter numbers only.");
        }
    }

    /**
     * Helper class representing a Bank Account
     */
    class BankAccount {
        private double balance;

        public BankAccount(double initialBalance) {
            this.balance = initialBalance;
        }

        public void deposit(double amount) {
            this.balance += amount;
        }

        public boolean withdraw(double amount) {
            if (amount <= this.balance) {
                this.balance -= amount;
                return true;
            }
            return false;
        }

        public double getBalance() {
            return this.balance;
        }
    }

    // Main method to run the application
    public static void main(String[] args) {
        // Run GUI construction on the Event-Dispatching thread for thread safety
        SwingUtilities.invokeLater(() -> {
            BankBalanceApp app = new BankBalanceApp();
            app.setVisible(true);
        });
    }
}