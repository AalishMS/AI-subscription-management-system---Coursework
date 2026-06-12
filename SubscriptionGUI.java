import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.util.ArrayList;
import java.util.Collections;
import javax.swing.table.DefaultTableModel;

public class SubscriptionGUI extends JFrame implements ActionListener {
    
    // main in-memory storage for every created plan object
    private ArrayList<AIModel> plansList;
    
    private JTextField personalModelNameField;
    private JTextField personalPriceField;
    private JTextField personalParameterCountField;
    private JTextField personalContextWindowField;
    private JTextField personalPromptTextField;
    private JTextField personalExpectedOutputTokensField;
    private JTextField personalIndexField;
    private JTextField personalAvailableTokensField;
    private JTextField personalPurchaseTokensField;
    
    private JTextField proModelNameField;
    private JTextField proPriceField;
    private JTextField proParameterCountField;
    private JTextField proContextWindowField;
    private JTextField proPromptTextField;
    private JTextField proExpectedOutputTokensField;
    private JTextField proTeamMemberNameField;
    private JTextField proIndexField;
    private JTextField proTeamSlotsField;
    
    private JTextArea outputArea;
    private JTable plansTable;
    private DefaultTableModel plansTableModel;
    
    private JButton addPlanButton;
    private JButton displayAllButton;
    private JButton clearButton;
    private JButton givePromptButton;
    private JButton addTeamMemberButton;
    private JButton removeTeamMemberButton;
    private JButton purchaseTokensButton;
    private JButton checkPlanTypeButton;
    private JButton exportToFileButton;
    private JButton loadFromFileButton;
    private JButton searchPlanButton;
    
    private JToggleButton personalPlanToggle;
    private JToggleButton proPlanToggle;
    
    private JPanel allInputFieldsPanel;
    
    public SubscriptionGUI() {
        plansList = new ArrayList<AIModel>();
        
        setTitle("AI Subscription Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1100, 1000);
        setMinimumSize(new Dimension(1100, 600));
        
        JPanel mainPanel = new JPanel(new BorderLayout());
        
        // top toggle decides which input card (personal/pro) is visible
        JPanel radioPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        radioPanel.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
        
        personalPlanToggle = new JToggleButton("Personal Plan", true);
        proPlanToggle = new JToggleButton("Pro Plan");
        personalPlanToggle.addItemListener(new ItemListener() {
            public void itemStateChanged(ItemEvent e) {
                updateToggleStyle(personalPlanToggle);
                updateToggleStyle(proPlanToggle);
                updateUIForSelectedPlan();
            }
        });
        proPlanToggle.addItemListener(new ItemListener() {
            public void itemStateChanged(ItemEvent e) {
                updateToggleStyle(personalPlanToggle);
                updateToggleStyle(proPlanToggle);
                updateUIForSelectedPlan();
            }
        });
        ButtonGroup planButtonGroup = new ButtonGroup();
        planButtonGroup.add(personalPlanToggle);
        planButtonGroup.add(proPlanToggle);

        updateToggleStyle(personalPlanToggle);
        updateToggleStyle(proPlanToggle);

        radioPanel.add(new JLabel("Select Plan Type: "));
        radioPanel.add(personalPlanToggle);
        radioPanel.add(proPlanToggle);
        
        // output area is split into:
        // top = structured table, bottom = latest status/error message
        JPanel outputPanel = new JPanel(new BorderLayout());
        outputPanel.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
        outputPanel.add(new JLabel("Output:"), BorderLayout.NORTH);

        initializeTableModel();
        plansTable = new JTable(plansTableModel);
        plansTable.setFillsViewportHeight(true);
        plansTable.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        plansTable.getTableHeader().setReorderingAllowed(false);
        plansTable.setRowHeight(24);
        JScrollPane tableScrollPane = new JScrollPane(plansTable);

        outputArea = new JTextArea(18, 80);
        outputArea.setEditable(false);
        JScrollPane logScrollPane = new JScrollPane(outputArea);

        JSplitPane outputSplitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT, tableScrollPane, logScrollPane);
        outputSplitPane.setResizeWeight(0.65);
        outputSplitPane.setDividerLocation(0.65);
        // maintains 65% to the table model even when resized.
        // run once after layout so split starts at 65% for the table and 35 for the text area
        outputPanel.add(outputSplitPane, BorderLayout.CENTER);
        
        JPanel personalInputPanel = new JPanel(new GridLayout(5, 2, 5, 5));
        personalInputPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        personalModelNameField = new JTextField();
        JPanel personalModelNamePanel = new JPanel(new GridLayout(2, 1, 0, 2));
        personalModelNamePanel.add(new JLabel("Model Name:"));
        personalModelNamePanel.add(personalModelNameField);
        
        personalAvailableTokensField = new JTextField();
        JPanel personalAvailableTokensPanel = new JPanel(new GridLayout(2, 1, 0, 2));
        personalAvailableTokensPanel.add(new JLabel("Available Tokens:"));
        personalAvailableTokensPanel.add(personalAvailableTokensField);
        
        personalPriceField = new JTextField();
        JPanel personalPricePanel = new JPanel(new GridLayout(2, 1, 0, 2));
        personalPricePanel.add(new JLabel("Price (NPR per 1 Lakh tokens):"));
        personalPricePanel.add(personalPriceField);
        
        personalPurchaseTokensField = new JTextField();
        JPanel personalPurchaseTokensPanel = new JPanel(new GridLayout(2, 1, 0, 2));
        personalPurchaseTokensPanel.add(new JLabel("Purchase Tokens:"));
        personalPurchaseTokensPanel.add(personalPurchaseTokensField);
        
        personalParameterCountField = new JTextField();
        JPanel personalParameterCountPanel = new JPanel(new GridLayout(2, 1, 0, 2));
        personalParameterCountPanel.add(new JLabel("Parameter Count (billions):"));
        personalParameterCountPanel.add(personalParameterCountField);
        
        personalExpectedOutputTokensField = new JTextField();
        JPanel personalExpectedOutputPanel = new JPanel(new GridLayout(2, 1, 0, 2));
        personalExpectedOutputPanel.add(new JLabel("Expected Output Tokens:"));
        personalExpectedOutputPanel.add(personalExpectedOutputTokensField);
        
        personalContextWindowField = new JTextField();
        JPanel personalContextWindowPanel = new JPanel(new GridLayout(2, 1, 0, 2));
        personalContextWindowPanel.add(new JLabel("Context Window (tokens):"));
        personalContextWindowPanel.add(personalContextWindowField);
        
        personalPromptTextField = new JTextField();
        personalPromptTextField.setPreferredSize(new Dimension(150, 60));
        JPanel personalPromptPanel = new JPanel(new GridLayout(2, 1, 0, 2));
        personalPromptPanel.add(new JLabel("Prompt Text:"));
        personalPromptPanel.add(personalPromptTextField);
        
        personalIndexField = new JTextField();
        JPanel personalIndexPanel = new JPanel(new GridLayout(2, 1, 0, 2));
        personalIndexPanel.add(new JLabel("Index Number:"));
        personalIndexPanel.add(personalIndexField);
        
        JPanel personalEmptyPanel1 = new JPanel();
        JPanel personalEmptyPanel2 = new JPanel();
        
        personalInputPanel.add(personalModelNamePanel);
        personalInputPanel.add(personalAvailableTokensPanel);
        personalInputPanel.add(personalPricePanel);
        personalInputPanel.add(personalPurchaseTokensPanel);
        personalInputPanel.add(personalParameterCountPanel);
        personalInputPanel.add(personalExpectedOutputPanel);
        personalInputPanel.add(personalContextWindowPanel);
        personalInputPanel.add(personalPromptPanel);
        personalInputPanel.add(personalIndexPanel);
        personalInputPanel.add(personalEmptyPanel1);
        
        JPanel proInputPanel = new JPanel(new GridLayout(5, 2, 5, 5));
        proInputPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        proModelNameField = new JTextField();
        JPanel proModelNamePanel = new JPanel(new GridLayout(2, 1, 0, 2));
        proModelNamePanel.add(new JLabel("Model Name:"));
        proModelNamePanel.add(proModelNameField);
        
        proTeamMemberNameField = new JTextField();
        JPanel proTeamMemberNamePanel = new JPanel(new GridLayout(2, 1, 0, 2));
        proTeamMemberNamePanel.add(new JLabel("Team Member Name:"));
        proTeamMemberNamePanel.add(proTeamMemberNameField);
        
        proPriceField = new JTextField();
        JPanel proPricePanel = new JPanel(new GridLayout(2, 1, 0, 2));
        proPricePanel.add(new JLabel("Price (NPR per 1 Lakh tokens):"));
        proPricePanel.add(proPriceField);
        
        proTeamSlotsField = new JTextField();
        JPanel proTeamSlotsPanel = new JPanel(new GridLayout(2, 1, 0, 2));
        proTeamSlotsPanel.add(new JLabel("Team Slots:"));
        proTeamSlotsPanel.add(proTeamSlotsField);
        
        proParameterCountField = new JTextField();
        JPanel proParameterCountPanel = new JPanel(new GridLayout(2, 1, 0, 2));
        proParameterCountPanel.add(new JLabel("Parameter Count (billions):"));
        proParameterCountPanel.add(proParameterCountField);
        
        proExpectedOutputTokensField = new JTextField();
        JPanel proExpectedOutputPanel = new JPanel(new GridLayout(2, 1, 0, 2));
        proExpectedOutputPanel.add(new JLabel("Expected Output Tokens:"));
        proExpectedOutputPanel.add(proExpectedOutputTokensField);
        
        proContextWindowField = new JTextField();
        JPanel proContextWindowPanel = new JPanel(new GridLayout(2, 1, 0, 2));
        proContextWindowPanel.add(new JLabel("Context Window (tokens):"));
        proContextWindowPanel.add(proContextWindowField);
        
        proPromptTextField = new JTextField();
        proPromptTextField.setPreferredSize(new Dimension(150, 60));
        JPanel proPromptPanel = new JPanel(new GridLayout(2, 1, 0, 2));
        proPromptPanel.add(new JLabel("Prompt Text:"));
        proPromptPanel.add(proPromptTextField);
        
        proIndexField = new JTextField();
        JPanel proIndexPanel = new JPanel(new GridLayout(2, 1, 0, 2));
        proIndexPanel.add(new JLabel("Index Number:"));
        proIndexPanel.add(proIndexField);
        
        JPanel proEmptyPanel1 = new JPanel();
        
        proInputPanel.add(proModelNamePanel);
        proInputPanel.add(proTeamMemberNamePanel);
        proInputPanel.add(proPricePanel);
        proInputPanel.add(proTeamSlotsPanel);
        proInputPanel.add(proParameterCountPanel);
        proInputPanel.add(proExpectedOutputPanel);
        proInputPanel.add(proContextWindowPanel);
        proInputPanel.add(proPromptPanel);
        proInputPanel.add(proIndexPanel);
        proInputPanel.add(proEmptyPanel1);
        
        // card layout lets us switch between personal and pro forms fast
        allInputFieldsPanel = new JPanel(new CardLayout());
        allInputFieldsPanel.add(personalInputPanel, "PERSONAL");
        allInputFieldsPanel.add(proInputPanel, "PRO");
        
        JPanel inputPanel = new JPanel(new BorderLayout());
        inputPanel.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
        inputPanel.add(allInputFieldsPanel, BorderLayout.CENTER);
        
        addPlanButton = new JButton("Add Plan");
        displayAllButton = new JButton("Display All");
        clearButton = new JButton("Clear");
        givePromptButton = new JButton("Give a Prompt");
        addTeamMemberButton = new JButton("Add Team Member");
        removeTeamMemberButton = new JButton("Remove Team Member");
        purchaseTokensButton = new JButton("Purchase Tokens");
        checkPlanTypeButton = new JButton("Check Plan Type");
        exportToFileButton = new JButton("Export to File");
        loadFromFileButton = new JButton("Load From File");
        searchPlanButton = new JButton("Search Plan");
        
        addPlanButton.addActionListener(this);
        displayAllButton.addActionListener(this);
        clearButton.addActionListener(this);
        givePromptButton.addActionListener(this);
        addTeamMemberButton.addActionListener(this);
        removeTeamMemberButton.addActionListener(this);
        purchaseTokensButton.addActionListener(this);
        checkPlanTypeButton.addActionListener(this);
        exportToFileButton.addActionListener(this);
        loadFromFileButton.addActionListener(this);
        searchPlanButton.addActionListener(this);

        // Grouped Layout
        // Main container: 1 row, 3 columns
        JPanel buttonPanel = new JPanel(new GridLayout(1, 3, 8, 0));
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));

        // Group 1: Data & Table
        JPanel dataPanel = new JPanel(new GridLayout(0, 1, 0, 5));
        dataPanel.setBorder(BorderFactory.createTitledBorder("Data & Table"));
        dataPanel.add(loadFromFileButton);
        dataPanel.add(exportToFileButton);
        dataPanel.add(searchPlanButton);
        dataPanel.add(clearButton);

        // Group 2: Core Operations
        JPanel opsPanel = new JPanel(new GridLayout(0, 1, 0, 5));
        opsPanel.setBorder(BorderFactory.createTitledBorder("Core Operations"));
        opsPanel.add(addPlanButton);
        opsPanel.add(purchaseTokensButton);
        opsPanel.add(checkPlanTypeButton);
        opsPanel.add(displayAllButton);

        // Group 3: Model & Team
        JPanel modelPanel = new JPanel(new GridLayout(0, 1, 0, 5));
        modelPanel.setBorder(BorderFactory.createTitledBorder("Model & Team"));
        modelPanel.add(givePromptButton);
        
        // group for Team Management
        JPanel teamPanel = new JPanel(new GridLayout(0, 1, 0, 3));
        teamPanel.setBorder(BorderFactory.createTitledBorder("Team Management"));
        teamPanel.add(addTeamMemberButton);
        teamPanel.add(removeTeamMemberButton);
        
        modelPanel.add(teamPanel);

        // Add the three columns to the main button panel
        buttonPanel.add(dataPanel);
        buttonPanel.add(opsPanel);
        buttonPanel.add(modelPanel);
        
        JPanel centerPanel = new JPanel();
        centerPanel.setLayout(new BoxLayout(centerPanel, BoxLayout.Y_AXIS));
        centerPanel.add(outputPanel);
        centerPanel.add(inputPanel);
        
        mainPanel.add(radioPanel, BorderLayout.NORTH);
        mainPanel.add(centerPanel, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        add(mainPanel);
        
        setLocationRelativeTo(null);
        
        updateUIForSelectedPlan();
        
        setVisible(true);
    }
    
    private void updateUIForSelectedPlan() {
        CardLayout cl = (CardLayout) allInputFieldsPanel.getLayout();

        if (personalPlanToggle.isSelected()) {
            // personal mode: token purchase allowed, team buttons not needed
            cl.show(allInputFieldsPanel, "PERSONAL");
            givePromptButton.setEnabled(true);
            addTeamMemberButton.setEnabled(false);
            removeTeamMemberButton.setEnabled(false);
            purchaseTokensButton.setEnabled(true);
        }
        else {
            // pro mode: team tools on, token purchase off
            cl.show(allInputFieldsPanel, "PRO");
            givePromptButton.setEnabled(true);
            addTeamMemberButton.setEnabled(true);
            removeTeamMemberButton.setEnabled(true);
            purchaseTokensButton.setEnabled(false);
        }
    }

    private void updateToggleStyle(JToggleButton toggle) {
        if (toggle.isSelected()) {
            toggle.setBackground(new Color(0, 120, 215));
            toggle.setForeground(Color.BLACK);
        } else {
            toggle.setBackground(null);
            toggle.setForeground(UIManager.getColor("Button.foreground"));
        }
    }
    
    public int getDisplayNumber() {
        // returns a safe list index, or -1 if user input is invalid
        int displayNumber = -1;
        String input;
        
        if (personalPlanToggle.isSelected()) {
            input = personalIndexField.getText().trim();
        } else {
            input = proIndexField.getText().trim();
        }
        
        try {
            displayNumber = Integer.parseInt(input);
            
            // this blocks negative and out-of-range indices before any action uses them
            if (displayNumber < 0 || displayNumber >= plansList.size()) {
                JOptionPane.showMessageDialog(this, 
                    "Error: Index " + displayNumber + " is out of range.\n" +
                    "Valid range is 0 to " + (plansList.size() - 1),
                    "Invalid Index", 
                    JOptionPane.ERROR_MESSAGE);
                return -1;
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, 
                "Error: Please enter a valid integer for index.",
                "Invalid Input", 
                JOptionPane.ERROR_MESSAGE);
            return -1;
        }
        
        return displayNumber;
    }
    
    public void actionPerformed(ActionEvent e) {
        // central event router: each button goes to its own method
        if (e.getSource() == personalPlanToggle || e.getSource() == proPlanToggle) {
            updateUIForSelectedPlan();
        } else if (e.getSource() == addPlanButton) {
            if (personalPlanToggle.isSelected()) {
                addPersonalPlan();
            } else {
                addProPlan();
            }
        } else if (e.getSource() == displayAllButton) {
            displayAll();
        } else if (e.getSource() == clearButton) {
            clearFields();
        } else if (e.getSource() == givePromptButton) {
            givePrompt();
        } else if (e.getSource() == addTeamMemberButton) {
            addTeamMember();
        } else if (e.getSource() == removeTeamMemberButton) {
            removeTeamMember();
        } else if (e.getSource() == purchaseTokensButton) {
            purchaseTokens();
        } else if (e.getSource() == checkPlanTypeButton) {
            checkPlanType();
        } else if (e.getSource() == exportToFileButton) {
            exportToFile();
        } else if (e.getSource() == loadFromFileButton) {
            loadFromFile();
        } else if (e.getSource() == searchPlanButton) {
            searchPlan();
        }
    }
    
    private void addPersonalPlan() {
        try {
            String modelName = personalModelNameField.getText().trim();
            if (modelName.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                    "Error: Model name cannot be empty.",
                    "Input Error",
                    JOptionPane.ERROR_MESSAGE);
                return;
            }
            double price = Double.parseDouble(personalPriceField.getText().trim());
            int parameterCount = Integer.parseInt(personalParameterCountField.getText().trim());
            int contextWindow = Integer.parseInt(personalContextWindowField.getText().trim());
            int availableTokens = Integer.parseInt(personalAvailableTokensField.getText().trim());
            
            if (price <= 0 || parameterCount <= 0 || contextWindow <= 0 || availableTokens <= 0) {
                JOptionPane.showMessageDialog(this,
                    "Error: All numeric values must be greater than 0.",
                    "Input Error",
                    JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            // create plan object -> store in list -> refresh table view
            PersonalPlan plan = new PersonalPlan(modelName, price, parameterCount, contextWindow, availableTokens);
            plansList.add(plan);

            refreshPlansTable();
            logMessage("Personal Plan added successfully. Total plans in list: " + plansList.size());
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                "Error: Please enter valid numeric values for price, parameter count, context window, and available tokens.",
                "Input Error",
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void addProPlan() {
        try {
            String modelName = proModelNameField.getText().trim();
            if (modelName.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                    "Error: Model name cannot be empty.",
                    "Input Error",
                    JOptionPane.ERROR_MESSAGE);
                return;
            }
            double price = Double.parseDouble(proPriceField.getText().trim());
            int parameterCount = Integer.parseInt(proParameterCountField.getText().trim());
            int contextWindow = Integer.parseInt(proContextWindowField.getText().trim());
            int teamSlots = Integer.parseInt(proTeamSlotsField.getText().trim());
            
            if (price <= 0 || parameterCount <= 0 || contextWindow <= 0 || teamSlots <= 0) {
                JOptionPane.showMessageDialog(this,
                    "Error: All numeric values must be greater than 0.",
                    "Input Error",
                    JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            // same flow as personal add, but pro-specific data
            ProPlan plan = new ProPlan(modelName, price, parameterCount, contextWindow, teamSlots);
            plansList.add(plan);

            refreshPlansTable();
            logMessage("Pro Plan added successfully. Total plans in list: " + plansList.size());
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                "Error: Please enter valid numeric values for price, parameter count, context window, and team slots.",
                "Input Error",
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void displayAll() {
        // table is the main display now, log just confirms what happened
        refreshPlansTable();

        if (plansList.isEmpty()) {
            logMessage("No plans to display.");
            return;
        }

        logMessage("Displayed " + plansList.size() + " plan(s) in the table.");
    }
    
    private void clearFields() {
        // clears only UI inputs/messages; does NOT delete plansList data
        personalModelNameField.setText("");
        personalPriceField.setText("");
        personalParameterCountField.setText("");
        personalContextWindowField.setText("");
        personalAvailableTokensField.setText("");
        personalPurchaseTokensField.setText("");
        personalPromptTextField.setText("");
        personalExpectedOutputTokensField.setText("");
        personalIndexField.setText("");
        
        proModelNameField.setText("");
        proPriceField.setText("");
        proParameterCountField.setText("");
        proContextWindowField.setText("");
        proTeamSlotsField.setText("");
        proPromptTextField.setText("");
        proExpectedOutputTokensField.setText("");
        proTeamMemberNameField.setText("");
        proIndexField.setText("");
        
        outputArea.setText("");
    }
    
    private void givePrompt() {
        int index = getDisplayNumber();
        
        if (index == -1) {
            return;
        }
        
        // fetch the selected object once, then branch by active plan mode
        AIModel model = plansList.get(index);
        
        String promptText;
        int expectedOutputTokens;
        
        if (personalPlanToggle.isSelected()) {
            promptText = personalPromptTextField.getText().trim();
            try {
                expectedOutputTokens = Integer.parseInt(personalExpectedOutputTokensField.getText().trim());
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this,
                    "Error: Please enter a valid number for expected output tokens.",
                    "Input Error",
                    JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (expectedOutputTokens <= 0) {
                JOptionPane.showMessageDialog(this,
                    "Error: Expected output tokens must be greater than 0.",
                    "Input Error",
                    JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            if (model instanceof PersonalPlan) {
                // personal prompt consumes tokens, so table refresh matters here
                PersonalPlan personalPlan = (PersonalPlan) model;
                String result = personalPlan.enterPrompt(promptText, expectedOutputTokens);
                refreshPlansTable();
                logMessage(result);
            } else {
                JOptionPane.showMessageDialog(this,
                    "Error: The plan at this index is not a Personal Plan.",
                    "Wrong Plan Type",
                    JOptionPane.ERROR_MESSAGE);
            }
        } else {
            promptText = proPromptTextField.getText().trim();
            try {
                expectedOutputTokens = Integer.parseInt(proExpectedOutputTokensField.getText().trim());
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this,
                    "Error: Please enter a valid number for expected output tokens.",
                    "Input Error",
                    JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (expectedOutputTokens <= 0) {
                JOptionPane.showMessageDialog(this,
                    "Error: Expected output tokens must be greater than 0.",
                    "Input Error",
                    JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            if (model instanceof ProPlan) {
                // pro prompt validates tokens but does not deduct any
                ProPlan proPlan = (ProPlan) model;
                String result = proPlan.enterPrompt(promptText, expectedOutputTokens);
                refreshPlansTable();
                logMessage(result);
            } else {
                JOptionPane.showMessageDialog(this,
                    "Error: The plan at this index is not a Pro Plan.",
                    "Wrong Plan Type",
                    JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    private void addTeamMember() {
        int index = getDisplayNumber();
        
        if (index == -1) {
            return;
        }
        
        AIModel model = plansList.get(index);
        
        if (!(model instanceof ProPlan)) {
            JOptionPane.showMessageDialog(this,
                "Error: Team collaboration is only available for Pro Plan subscriptions.",
                "Wrong Plan Type",
                JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        String memberName = proTeamMemberNameField.getText().trim();
        
        if (memberName.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "Error: Please enter a team member name.",
                "Input Error",
                JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        // safe cast after instanceof check above
        ProPlan proPlan = (ProPlan) model;
        String result = proPlan.addTeamMember(memberName);

        refreshPlansTable();
        logMessage(result);
    }
    
    private void removeTeamMember() {
        int index = getDisplayNumber();
        
        if (index == -1) {
            return;
        }
        
        AIModel model = plansList.get(index);
        
        if (!(model instanceof ProPlan)) {
            JOptionPane.showMessageDialog(this,
                "Error: Team collaboration is only available for Pro Plan subscriptions.",
                "Wrong Plan Type",
                JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        String memberName = proTeamMemberNameField.getText().trim();
        
        if (memberName.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "Error: Please enter a team member name to remove.",
                "Input Error",
                JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        // safe cast after instanceof check above
        ProPlan proPlan = (ProPlan) model;
        String result = proPlan.removeTeamMember(memberName);

        refreshPlansTable();
        logMessage(result);
    }
    
    private void purchaseTokens() {
        int index = getDisplayNumber();
        
        if (index == -1) {
            return;
        }
        
        AIModel model = plansList.get(index);
        
        if (!(model instanceof PersonalPlan)) {
            JOptionPane.showMessageDialog(this,
                "Error: Token purchase is only available for Personal Plan subscriptions.",
                "Wrong Plan Type",
                JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        String tokensText = personalPurchaseTokensField.getText().trim();
        
        if (tokensText.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "Error: Please enter the number of tokens to purchase.",
                "Input Error",
                JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        int additionalTokens;
        try {
            additionalTokens = Integer.parseInt(tokensText);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                "Error: Please enter a valid integer for tokens to purchase.",
                "Input Error",
                JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        if (additionalTokens <= 0) {
            JOptionPane.showMessageDialog(this,
                "Error: Token amount must be greater than 0.",
                "Input Error",
                JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        // safe cast after instanceof check above
        PersonalPlan personalPlan = (PersonalPlan) model;
        String result = personalPlan.purchaseTokens(additionalTokens);

        refreshPlansTable();
        logMessage(result);
    }

    private void initializeTableModel() {
        // one shared table for both plan types; unused columns stay as "-"
        String[] columns = {
            "Index",
            "Plan Type",
            "Model Name",
            "Price (NPR/1L)",
            "Parameters (B)",
            "Context Window",
            "Available Tokens",
            "Team Slots",
            "Team Members"
        };

        plansTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    private void refreshPlansTable() {
        // rebuild from scratch each time so table always mirrors current list state
        plansTableModel.setRowCount(0);

        for (int i = 0; i < plansList.size(); i++) {
            AIModel plan = plansList.get(i);

            Object[] row = new Object[9];
            row[0] = i;
            row[1] = "Unknown";
            row[2] = plan.getModelName();
            row[3] = plan.getPrice();
            row[4] = plan.getParameterCount();
            row[5] = plan.getContextWindow();
            row[6] = "-";
            row[7] = "-";
            row[8] = "-";

            if (plan instanceof PersonalPlan) {
                // fill personal-specific column only
                PersonalPlan personalPlan = (PersonalPlan) plan;
                row[1] = "Personal";
                row[6] = personalPlan.getAvailableTokens();
            } else if (plan instanceof ProPlan) {
                // fill pro-specific columns only
                ProPlan proPlan = (ProPlan) plan;
                row[1] = "Pro";
                row[7] = proPlan.getTeamSlots();

                if (proPlan.getTeamMembers().isEmpty()) {
                    row[8] = "None";
                } else {
                    row[8] = String.join(", ", proPlan.getTeamMembers());
                }
            }

            plansTableModel.addRow(row);
        }
    }

    private void logMessage(String message) {
        // keeps log simple: show latest result and auto-scroll to the end
        outputArea.setText(message + "\n");
    }
    
    private void checkPlanType() {
        int index = getDisplayNumber();
        
        if (index == -1) {
            return;
        }
        
        AIModel model = plansList.get(index);
        
        if (model instanceof PersonalPlan) {
            JOptionPane.showMessageDialog(this,
                "Plan Type: Personal Plan",
                "Plan Type",
                JOptionPane.INFORMATION_MESSAGE);
        } else if (model instanceof ProPlan) {
            JOptionPane.showMessageDialog(this,
                "Plan Type: Pro Plan",
                "Plan Type",
                JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this,
                "Plan Type: Unknown",
                "Plan Type",
                JOptionPane.WARNING_MESSAGE);
        }
    }
    
    private void exportToFile() {
        try (ObjectOutputStream oos = new ObjectOutputStream(
                new FileOutputStream("plans.dat"))) {
            oos.writeObject(plansList);
            logMessage("Export successful. " + plansList.size() + " plan(s) saved to plans.dat");
        } catch (IOException ex) {
            logMessage("Error exporting file: " + ex.getMessage());
        }
    }

    @SuppressWarnings("unchecked")
    private void loadFromFile() {
        try (ObjectInputStream ois = new ObjectInputStream(
                new FileInputStream("plans.dat"))) {
            plansList = (ArrayList<AIModel>) ois.readObject();
            refreshPlansTable();
            logMessage("Load successful. " + plansList.size() + " plan(s) loaded from plans.dat");
        } catch (FileNotFoundException ex) {
            logMessage("Error: plans.dat not found. Export data first.");
        } catch (Exception ex) {
            logMessage("Error loading file: " + ex.getMessage());
        }
    }
    
    private void searchPlan() {
        if (plansList.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "No plans available. Add plans first.",
                "Search", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        
        String searchName = JOptionPane.showInputDialog(this,
            "Enter model name to search:", "Search Plan", JOptionPane.QUESTION_MESSAGE);
        
        if (searchName == null || searchName.trim().isEmpty()) {
            return;
        }
        
        Collections.sort(plansList, (a, b) -> 
            a.getModelName().compareToIgnoreCase(b.getModelName()));
        refreshPlansTable();
        
        int result = binarySearch(plansList, searchName.trim(), 0, plansList.size() - 1);
        
        if (result != -1) {
            AIModel found = plansList.get(result);
            JOptionPane.showMessageDialog(this,
                "Plan found at index " + result + ":\n" +
                "Model: " + found.getModelName() + "\n" +
                "Type: " + found.getClass().getSimpleName() + "\n",
                "Search Result", JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this,
                "Plan not found: " + searchName,
                "Search Result", JOptionPane.INFORMATION_MESSAGE);
        }
    }
    
    private int binarySearch(ArrayList<AIModel> list, String name, int low, int high) {
        if (low > high) return -1;
        int mid = (low + high) / 2;
        int cmp = list.get(mid).getModelName().compareToIgnoreCase(name);
        if (cmp == 0) return mid;
        else if (cmp > 0) return binarySearch(list, name, low, mid - 1);
        else return binarySearch(list, name, mid + 1, high);
    }
    
    public static void main(String[] args) {

                new SubscriptionGUI();

    }
}
