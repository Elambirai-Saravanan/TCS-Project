import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.text.DecimalFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class MainGUI extends JFrame {
    
    private Account account = new Account();
    private DecimalFormat currencyFormat = new DecimalFormat("#,##0.00");
    private DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    
    
    private JLabel balanceLabel;
    private JTable transactionTable;
    private DefaultTableModel tableModel;
    private JTextArea reportArea;
    private JTextField incomeAmountField, incomeCategoryField;
    private JTextField expenseAmountField, expenseCategoryField;
    
    public MainGUI() {
        setTitle("Personal Finance Tracker");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        setSize(1200, 800);
        
        
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(new EmptyBorder(10, 10, 10, 10));
        
        
        mainPanel.add(createHeaderPanel(), BorderLayout.NORTH);
        
    
        JSplitPane centerSplitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        centerSplitPane.setLeftComponent(createTransactionPanel());
        centerSplitPane.setRightComponent(createActionPanel());
        centerSplitPane.setDividerLocation(600);
        mainPanel.add(centerSplitPane, BorderLayout.CENTER);
        
        
        mainPanel.add(createReportPanel(), BorderLayout.SOUTH);
        
        add(mainPanel);
        setLocationRelativeTo(null); 
        setVisible(true);
    }
    
    private JPanel createHeaderPanel() {
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBorder(new EmptyBorder(0, 0, 10, 0));
        
        
        JLabel titleLabel = new JLabel("Personal Finance Tracker");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 28));
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        titleLabel.setForeground(new Color(44, 62, 80));
        
      
        JPanel balancePanel = new JPanel();
        balanceLabel = new JLabel("Current Balance: $0.00");
        balanceLabel.setFont(new Font("Arial", Font.BOLD, 24));
        balanceLabel.setForeground(new Color(39, 174, 96));
        balancePanel.add(balanceLabel);
        
       
        JButton refreshBalanceBtn = new JButton("Refresh");
        refreshBalanceBtn.addActionListener(e -> updateBalanceDisplay());
        
        balancePanel.add(refreshBalanceBtn);
        
        headerPanel.add(titleLabel, BorderLayout.NORTH);
        headerPanel.add(balancePanel, BorderLayout.SOUTH);
        
        return headerPanel;
    }
    
    private JPanel createTransactionPanel() {
        JPanel transactionPanel = new JPanel(new BorderLayout(5, 5));
        transactionPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(189, 195, 199), 2),
            "Recent Transactions",
            TitledBorder.LEFT,
            TitledBorder.TOP,
            new Font("Arial", Font.BOLD, 16),
            new Color(44, 62, 80)
        ));
        
        
        String[] columns = {"Type", "Amount", "Category", "Date", "Balance After"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; 
            }
        };
        
        transactionTable = new JTable(tableModel);
        transactionTable.setRowHeight(30);
        transactionTable.setFont(new Font("Arial", Font.PLAIN, 14));
        transactionTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 14));
        
        transactionTable.setDefaultRenderer(Object.class, new TransactionTableCellRenderer());
        
        JScrollPane scrollPane = new JScrollPane(transactionTable);
        scrollPane.setPreferredSize(new Dimension(500, 400));
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        
        JButton refreshBtn = new JButton("Refresh");
        refreshBtn.addActionListener(e -> updateTransactionTable());
        
        JButton clearBtn = new JButton("Clear All");
        clearBtn.setBackground(new Color(231, 76, 60));
        clearBtn.setForeground(Color.WHITE);
        clearBtn.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to clear all transactions?",
                "Confirm Clear",
                JOptionPane.YES_NO_OPTION
            );
            if (confirm == JOptionPane.YES_OPTION) {
                account.clearTransactions();
                updateTransactionTable();
                updateBalanceDisplay();
            }
        });
        
        buttonPanel.add(refreshBtn);
        buttonPanel.add(clearBtn);
        
        transactionPanel.add(scrollPane, BorderLayout.CENTER);
        transactionPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        return transactionPanel;
    }
    
    private JPanel createActionPanel() {
        JPanel actionPanel = new JPanel(new BorderLayout(5, 5));
        actionPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(189, 195, 199), 2),
            "Quick Actions",
            TitledBorder.LEFT,
            TitledBorder.TOP,
            new Font("Arial", Font.BOLD, 16),
            new Color(44, 62, 80)
        ));
        
        JTabbedPane tabbedPane = new JTabbedPane();
        
        tabbedPane.addTab("Add Income", createIncomePanel());
        tabbedPane.addTab("Add Expense", createExpensePanel());
        tabbedPane.addTab("Generate Report", createReportButtonPanel());

        actionPanel.add(tabbedPane, BorderLayout.CENTER);
        
        return actionPanel;
    }
    
    private JPanel createIncomePanel() {
        JPanel incomePanel = new JPanel(new GridBagLayout());
        incomePanel.setBorder(new EmptyBorder(20, 20, 20, 20));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 5, 5, 5);
        

        gbc.gridx = 0;
        gbc.gridy = 0;
        JLabel amountLabel = new JLabel("Amount ($):");
        amountLabel.setFont(new Font("Arial", Font.BOLD, 14));
        incomePanel.add(amountLabel, gbc);
        
        gbc.gridx = 1;
        gbc.gridy = 0;
        incomeAmountField = new JTextField(15);
        incomeAmountField.setFont(new Font("Arial", Font.PLAIN, 14));
        incomePanel.add(incomeAmountField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        JLabel categoryLabel = new JLabel("Category:");
        categoryLabel.setFont(new Font("Arial", Font.BOLD, 14));
        incomePanel.add(categoryLabel, gbc);
        
        gbc.gridx = 1;
        gbc.gridy = 1;
        incomeCategoryField = new JTextField(15);
        incomeCategoryField.setFont(new Font("Arial", Font.PLAIN, 14));
        incomePanel.add(incomeCategoryField, gbc);
        

        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        JButton addIncomeBtn = new JButton("Add Income");
        addIncomeBtn.setBackground(new Color(39, 174, 96));
        addIncomeBtn.setForeground(Color.WHITE);
        addIncomeBtn.setFont(new Font("Arial", Font.BOLD, 14));
        addIncomeBtn.setPreferredSize(new Dimension(150, 40));
        addIncomeBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                addIncome();
            }
        });
        incomePanel.add(addIncomeBtn, gbc);
        

        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 2;
        JLabel quickCatLabel = new JLabel("Quick Categories:");
        quickCatLabel.setFont(new Font("Arial", Font.BOLD, 12));
        incomePanel.add(quickCatLabel, gbc);
        
        JPanel quickCatPanel = new JPanel(new FlowLayout());
        String[] quickCategories = {"Salary", "Bonus", "Gift", "Investment", "Other"};
        for (String category : quickCategories) {
            JButton catBtn = new JButton(category);
            catBtn.addActionListener(e -> incomeCategoryField.setText(category));
            quickCatPanel.add(catBtn);
        }
        
        gbc.gridx = 0;
        gbc.gridy = 4;
        incomePanel.add(quickCatPanel, gbc);
        
        return incomePanel;
    }
    
    private JPanel createExpensePanel() {
        JPanel expensePanel = new JPanel(new GridBagLayout());
        expensePanel.setBorder(new EmptyBorder(20, 20, 20, 20));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 5, 5, 5);
        

        gbc.gridx = 0;
        gbc.gridy = 0;
        JLabel amountLabel = new JLabel("Amount ($):");
        amountLabel.setFont(new Font("Arial", Font.BOLD, 14));
        expensePanel.add(amountLabel, gbc);
        
        gbc.gridx = 1;
        gbc.gridy = 0;
        expenseAmountField = new JTextField(15);
        expenseAmountField.setFont(new Font("Arial", Font.PLAIN, 14));
        expensePanel.add(expenseAmountField, gbc);
        

        gbc.gridx = 0;
        gbc.gridy = 1;
        JLabel categoryLabel = new JLabel("Category:");
        categoryLabel.setFont(new Font("Arial", Font.BOLD, 14));
        expensePanel.add(categoryLabel, gbc);
        
        gbc.gridx = 1;
        gbc.gridy = 1;
        expenseCategoryField = new JTextField(15);
        expenseCategoryField.setFont(new Font("Arial", Font.PLAIN, 14));
        expensePanel.add(expenseCategoryField, gbc);
        
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        JButton addExpenseBtn = new JButton("Add Expense");
        addExpenseBtn.setBackground(new Color(231, 76, 60));
        addExpenseBtn.setForeground(Color.WHITE);
        addExpenseBtn.setFont(new Font("Arial", Font.BOLD, 14));
        addExpenseBtn.setPreferredSize(new Dimension(150, 40));
        addExpenseBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                addExpense();
            }
        });
        expensePanel.add(addExpenseBtn, gbc);

        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 2;
        JLabel quickCatLabel = new JLabel("Quick Categories:");
        quickCatLabel.setFont(new Font("Arial", Font.BOLD, 12));
        expensePanel.add(quickCatLabel, gbc);
        
        JPanel quickCatPanel = new JPanel(new FlowLayout());
        String[] quickCategories = {"Food", "Rent", "Transport", "Shopping", "Entertainment", "Bills", "Other"};
        for (String category : quickCategories) {
            JButton catBtn = new JButton(category);
            catBtn.addActionListener(e -> expenseCategoryField.setText(category));
            quickCatPanel.add(catBtn);
        }
        
        gbc.gridx = 0;
        gbc.gridy = 4;
        expensePanel.add(quickCatPanel, gbc);
        
        return expensePanel;
    }
    
    private JPanel createReportButtonPanel() {
        JPanel reportButtonPanel = new JPanel(new GridBagLayout());
        reportButtonPanel.setBorder(new EmptyBorder(50, 20, 50, 20));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridwidth = GridBagConstraints.REMAINDER;
        gbc.anchor = GridBagConstraints.CENTER;
        gbc.insets = new Insets(10, 10, 10, 10);
        
        JButton generateReportBtn = new JButton("Generate Financial Report");
        generateReportBtn.setBackground(new Color(155, 89, 182));
        generateReportBtn.setForeground(Color.WHITE);
        generateReportBtn.setFont(new Font("Arial", Font.BOLD, 16));
        generateReportBtn.setPreferredSize(new Dimension(250, 50));
        generateReportBtn.addActionListener(e -> generateReport());
        
        reportButtonPanel.add(generateReportBtn, gbc);
        
        JButton summaryBtn = new JButton("Show Summary");
        summaryBtn.setBackground(new Color(52, 152, 219));
        summaryBtn.setForeground(Color.WHITE);
        summaryBtn.setFont(new Font("Arial", Font.BOLD, 14));
        summaryBtn.addActionListener(e -> showSummary());
        
        reportButtonPanel.add(summaryBtn, gbc);
        
        return reportButtonPanel;
    }
    
    private JPanel createReportPanel() {
        JPanel reportPanel = new JPanel(new BorderLayout(5, 5));
        reportPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(189, 195, 199), 2),
            "Financial Report",
            TitledBorder.LEFT,
            TitledBorder.TOP,
            new Font("Arial", Font.BOLD, 16),
            new Color(44, 62, 80)
        ));
        
        reportArea = new JTextArea(5, 50);
        reportArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        reportArea.setEditable(false);
        reportArea.setLineWrap(true);
        reportArea.setWrapStyleWord(true);
        
        JScrollPane scrollPane = new JScrollPane(reportArea);
        scrollPane.setPreferredSize(new Dimension(0, 150));

        JButton copyButton = new JButton("Copy Report");
        copyButton.addActionListener(e -> {
            reportArea.selectAll();
            reportArea.copy();
            JOptionPane.showMessageDialog(this, "Report copied to clipboard!");
        });
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.add(copyButton);
        
        reportPanel.add(scrollPane, BorderLayout.CENTER);
        reportPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        return reportPanel;
    }
    
    private void addIncome() {
        try {
            String amountText = incomeAmountField.getText().trim();
            String category = incomeCategoryField.getText().trim();
            
            if (amountText.isEmpty() || category.isEmpty()) {
                JOptionPane.showMessageDialog(this, 
                    "Please enter both amount and category", 
                    "Input Error", 
                    JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            double amount = Double.parseDouble(amountText);
            
            if (amount <= 0) {
                JOptionPane.showMessageDialog(this, 
                    "Amount must be positive", 
                    "Input Error", 
                    JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            Transaction income = new Income(amount, category, LocalDate.now());
            account.addTransaction(income);
            

            incomeAmountField.setText("");
            incomeCategoryField.setText("");

            updateBalanceDisplay();
            updateTransactionTable();
            
            JOptionPane.showMessageDialog(this, 
                String.format("Income of $%.2f added successfully!", amount),
                "Success",
                JOptionPane.INFORMATION_MESSAGE);
            
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, 
                "Please enter a valid number for amount", 
                "Input Error", 
                JOptionPane.ERROR_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, 
                "Error: " + e.getMessage(), 
                "Error", 
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void addExpense() {
        try {
            String amountText = expenseAmountField.getText().trim();
            String category = expenseCategoryField.getText().trim();
            
            if (amountText.isEmpty() || category.isEmpty()) {
                JOptionPane.showMessageDialog(this, 
                    "Please enter both amount and category", 
                    "Input Error", 
                    JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            double amount = Double.parseDouble(amountText);
            
            if (amount <= 0) {
                JOptionPane.showMessageDialog(this, 
                    "Amount must be positive", 
                    "Input Error", 
                    JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            Transaction expense = new Expense(amount, category, LocalDate.now());
            account.addTransaction(expense);
            

            expenseAmountField.setText("");
            expenseCategoryField.setText("");
            
            updateBalanceDisplay();
            updateTransactionTable();
            
            JOptionPane.showMessageDialog(this, 
                String.format("Expense of $%.2f added successfully!", amount),
                "Success",
                JOptionPane.INFORMATION_MESSAGE);
            
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, 
                "Please enter a valid number for amount", 
                "Input Error", 
                JOptionPane.ERROR_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, 
                "Error: " + e.getMessage(), 
                "Error", 
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void updateBalanceDisplay() {
        double balance = account.getBalance();
        String formattedBalance = currencyFormat.format(balance);
        balanceLabel.setText("Current Balance: $" + formattedBalance);
        
        if (balance < 0) {
            balanceLabel.setForeground(new Color(231, 76, 60)); 
        } else {
            balanceLabel.setForeground(new Color(39, 174, 96)); 
        }
    }
    
    private void updateTransactionTable() {
        tableModel.setRowCount(0);
        
        double runningBalance = 0;
        
        for (Transaction t : account.getTransactions()) {
            String type = (t instanceof Income) ? "INCOME" : "EXPENSE";
            String amount = "$" + currencyFormat.format(t.getAmount());
            String category = t.getCategory();
            String date = t.getDate().format(dateFormatter);
            
           
            if (t instanceof Income) {
                runningBalance += t.getAmount();
            } else {
                runningBalance -= t.getAmount();
            }
            
            String balanceAfter = "$" + currencyFormat.format(runningBalance);
            
            tableModel.addRow(new Object[]{type, amount, category, date, balanceAfter});
        }
    }
    
    private void generateReport() {
        double totalIncome = 0;
        double totalExpense = 0;
        
        for (Transaction t : account.getTransactions()) {
            if (t instanceof Income) {
                totalIncome += t.getAmount();
            } else if (t instanceof Expense) {
                totalExpense += t.getAmount();
            }
        }
        
        double savings = totalIncome - totalExpense;
        double currentBalance = account.getBalance();
        int transactionCount = account.getTransactions().size();
        
        double incomeExpenseRatio = (totalIncome > 0) ? (totalExpense / totalIncome * 100) : 0;
        
        String report = String.format(
            "===========================================\n" +
            "          FINANCIAL REPORT\n" +
            "===========================================\n" +
            "Total Transactions:     %d\n" +
            "Total Income:          $%s\n" +
            "Total Expense:         $%s\n" +
            "Net Savings:           $%s\n" +
            "Current Balance:       $%s\n" +
            "===========================================\n" +
            "Income/Expense Ratio:  %.1f%%\n" +
            "Average Income:        $%s\n" +
            "Average Expense:       $%s\n" +
            "===========================================\n",
            transactionCount,
            currencyFormat.format(totalIncome),
            currencyFormat.format(totalExpense),
            currencyFormat.format(savings),
            currencyFormat.format(currentBalance),
            incomeExpenseRatio,
            currencyFormat.format(transactionCount > 0 ? totalIncome / transactionCount : 0),
            currencyFormat.format(transactionCount > 0 ? totalExpense / transactionCount : 0)
        );
        
        reportArea.setText(report);
    }
    
    private void showSummary() {
        double balance = account.getBalance();
        int transactionCount = account.getTransactions().size();
        
        String summary = String.format(
            "Account Summary:\n" +
            "────────────────\n" +
            "Current Balance: $%s\n" +
            "Total Transactions: %d\n" +
            "Account Status: %s",
            currencyFormat.format(balance),
            transactionCount,
            balance >= 0 ? "Healthy" : "Needs Attention"
        );
        
        JOptionPane.showMessageDialog(this, summary, "Account Summary", JOptionPane.INFORMATION_MESSAGE);
    }

    private class TransactionTableCellRenderer extends javax.swing.table.DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            
            Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            
            if (!isSelected) {
                String type = (String) table.getValueAt(row, 0);
                if ("INCOME".equals(type)) {
                    c.setBackground(new Color(220, 255, 220)); 
                } else {
                    c.setBackground(new Color(255, 220, 220)); 
                }
            }
            
            return c;
        }
    }
    
    public static void main(String[] args) {
       
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                new MainGUI();
            }
        });
    }
}