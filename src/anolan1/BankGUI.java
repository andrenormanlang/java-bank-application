package anolan1;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Image;
import java.awt.Insets;
import java.io.IOException;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import javax.swing.DefaultListCellRenderer;
import javax.swing.DefaultListModel;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTabbedPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.filechooser.FileNameExtensionFilter;

/**
 * @author Andre Lang
 * @username anolan-1
 *
 * Main GUI class for the bank system.
 * Uses wrapper objects (CustomerListItem, AccountListItem) in JLists
 * instead of parsing display strings, so the GUI logic is independent
 * of the presentation format.
 */
public class BankGUI extends JFrame {
	private static final Path STORAGE_DIRECTORY = Path.of("data", "anolan1");
	private static final String IMG_PIGGY_BANK = "images/piggy-bank.png";
	private static final String IMG_CASH_OUT = "images/cash-out.png";
	private static final String IMG_SAVE_TRANSACTIONS = "images/save-transactions.png";
	private static final FileNameExtensionFilter BANK_FILE_FILTER = new FileNameExtensionFilter("Bankdata (*.ser)", "ser");
	private static final FileNameExtensionFilter JSON_FILE_FILTER = new FileNameExtensionFilter("JSON-filer (*.json)", "json");
	private static final FileNameExtensionFilter CSV_FILE_FILTER = new FileNameExtensionFilter("CSV-filer (*.csv)", "csv");
	private static final FileNameExtensionFilter TEXT_FILE_FILTER = new FileNameExtensionFilter("Textfiler (*.txt)", "txt");

	private BankLogic bankLogic = new BankLogic();

	private DefaultListModel<CustomerListItem> customerListModel;
	private JList<CustomerListItem> customerList;
	private String selectedPNo = null;

	private CardLayout cardLayout;
	private JPanel cardPanel;

	private JLabel customerInfoLabel;
	private JTextField editNameField;
	private JTextField editSurnameField;

	private DefaultListModel<AccountListItem> accountListModel;
	private JList<AccountListItem> accountList;
	private int selectedAccountId = -1;

	private JTextArea outputArea;
	private JTextField amountField;

	private JTextField newNameField;
	private JTextField newSurnameField;
	private JTextField newPNoField;

	public static void main(String[] args) {
		SwingUtilities.invokeLater(() -> new BankGUI().setVisible(true));
	}

	public BankGUI() {
		super("Bank System – anolan1");
		configureFrame();
		buildMenuBar();
		buildContent();
		refreshCustomerList();
	}

	private void configureFrame() {
		setDefaultCloseOperation(EXIT_ON_CLOSE);
		setSize(980, 660);
		setMinimumSize(new Dimension(720, 520));
		setLocationRelativeTo(null);
	}

	private void buildMenuBar() {
		JMenuBar menuBar = new JMenuBar();
		JMenu fileMenu = new JMenu("Arkiv");
		fileMenu.setMnemonic('A');

		JMenuItem saveBankItem = new JMenuItem("Spara banken (.ser)");
		JMenuItem loadBankItem = new JMenuItem("Ladda bank från fil (.ser)");
		JMenuItem saveJsonItem = new JMenuItem("Spara banken som JSON");
		JMenuItem loadJsonItem = new JMenuItem("Ladda bank från JSON");
		JMenuItem exportCsvItem = new JMenuItem("Exportera konton som CSV");
		JMenuItem saveDbItem = new JMenuItem("Spara banken till databas (HSQLDB)");
		JMenuItem loadDbItem = new JMenuItem("Ladda bank från databas (HSQLDB)");
		JMenuItem saveStatementItem = new JMenuItem("Spara kontoutdrag för valt konto", scaledIcon(IMG_SAVE_TRANSACTIONS, 16, 16));
		JMenuItem openStatementItem = new JMenuItem("Öppna kontoutdrag från fil");

		saveBankItem.addActionListener(e -> saveBankToFile());
		loadBankItem.addActionListener(e -> loadBankFromFile());
		saveJsonItem.addActionListener(e -> saveBankToJson());
		loadJsonItem.addActionListener(e -> loadBankFromJson());
		exportCsvItem.addActionListener(e -> exportAccountsToCsv());
		saveDbItem.addActionListener(e -> saveBankToDatabase());
		loadDbItem.addActionListener(e -> loadBankFromDatabase());
		saveStatementItem.addActionListener(e -> saveStatementToFile());
		openStatementItem.addActionListener(e -> openStatementFromFile());

		fileMenu.add(saveBankItem);
		fileMenu.add(loadBankItem);
		fileMenu.addSeparator();
		fileMenu.add(saveJsonItem);
		fileMenu.add(loadJsonItem);
		fileMenu.add(exportCsvItem);
		fileMenu.addSeparator();
		fileMenu.add(saveDbItem);
		fileMenu.add(loadDbItem);
		fileMenu.addSeparator();
		fileMenu.add(saveStatementItem);
		fileMenu.add(openStatementItem);

		menuBar.add(fileMenu);
		setJMenuBar(menuBar);
	}

	private void buildContent() {
		JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, buildLeftPanel(), buildRightPanel());
		split.setDividerLocation(230);
		split.setResizeWeight(0.0);
		add(split);
	}

	private JPanel buildLeftPanel() {
		JPanel panel = new JPanel(new BorderLayout(4, 6));
		panel.setBorder(new CompoundBorder(new EmptyBorder(8, 8, 8, 4), new TitledBorder("Kunder")));

		customerListModel = new DefaultListModel<>();
		customerList = new JList<>(customerListModel);
		customerList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		customerList.setCellRenderer(new CustomerCellRenderer());
		customerList.addListSelectionListener(e -> {
			if (!e.getValueIsAdjusting()) {
				onCustomerSelected();
			}
		});

		panel.add(new JScrollPane(customerList), BorderLayout.CENTER);

		JButton newCustomerBtn = new JButton("Ny kund");
		newCustomerBtn.addActionListener(e -> {
			customerList.clearSelection();
			showCard("newCustomer");
		});
		panel.add(newCustomerBtn, BorderLayout.SOUTH);

		return panel;
	}

	private JPanel buildRightPanel() {
		cardLayout = new CardLayout();
		cardPanel = new JPanel(cardLayout);

		cardPanel.add(buildWelcomeCard(), "welcome");
		cardPanel.add(buildNewCustomerCard(), "newCustomer");
		cardPanel.add(buildCustomerDetailCard(), "customerDetail");

		cardLayout.show(cardPanel, "welcome");
		return cardPanel;
	}

	private void showCard(String name) {
		cardLayout.show(cardPanel, name);
	}

	private JPanel buildWelcomeCard() { /* unchanged */
		JPanel panel = new JPanel(new GridBagLayout());
		panel.setBackground(new Color(245, 248, 255));

		ImageIcon bigIcon = scaledIcon(IMG_PIGGY_BANK, 96, 96);
		JLabel iconLabel = (bigIcon != null) ? new JLabel(bigIcon) : new JLabel();

		JLabel titleLabel = new JLabel("Välkommen till Bank System");
		titleLabel.setFont(new Font("SansSerif", Font.BOLD, 22));

		JLabel hintLabel = new JLabel("Välj en kund till vänster, eller klicka Ny kund.");
		hintLabel.setFont(new Font("SansSerif", Font.PLAIN, 13));
		hintLabel.setForeground(Color.GRAY);

		GridBagConstraints gbc = new GridBagConstraints();
		gbc.gridx = 0;
		gbc.gridy = 0;
		gbc.insets = new Insets(0, 0, 14, 0);
		panel.add(iconLabel, gbc);
		gbc.gridy = 1;
		gbc.insets = new Insets(0, 0, 8, 0);
		panel.add(titleLabel, gbc);
		gbc.gridy = 2;
		gbc.insets = new Insets(0, 0, 0, 0);
		panel.add(hintLabel, gbc);

		return panel;
	}

	/* ---- Wrapper objects for JList ---- */

	/**
	 * Wrapper for customer list items. Stores personal number and display text.
	 */
	private static class CustomerListItem {
		private final String personalNumber;
		private final String displayText;

		CustomerListItem(String personalNumber, String name, String surname) {
			this.personalNumber = personalNumber;
			this.displayText = name + " " + surname;
		}

		String getPersonalNumber() {
			return personalNumber;
		}

		@Override
		public String toString() {
			return displayText;
		}
	}

	/**
	 * Wrapper for account list items. Stores account ID and display text.
	 */
	private static class AccountListItem {
		private final int accountId;
		private final String displayText;

		AccountListItem(int accountId, String displayText) {
			this.accountId = accountId;
			this.displayText = displayText;
		}

		int getAccountId() {
			return accountId;
		}

		@Override
		public String toString() {
			return displayText;
		}
	}

	/* ---- Cell renderers ---- */

	private static class CustomerCellRenderer extends DefaultListCellRenderer {
		@Override
		public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
			super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
			if (value instanceof CustomerListItem) {
				CustomerListItem item = (CustomerListItem) value;
				setText(item.toString());
				setToolTipText("Personnummer: " + item.getPersonalNumber());
			}
			setBorder(new EmptyBorder(4, 8, 4, 8));
			return this;
		}
	}

	private static class AccountCellRenderer extends DefaultListCellRenderer {
		@Override
		public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
			super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
			if (value instanceof AccountListItem) {
				setText(value.toString());
			}
			setBorder(new EmptyBorder(4, 8, 4, 8));
			return this;
		}
	}

	/* ---- Remaining UI building methods (unchanged from original) ---- */

	private JPanel buildNewCustomerCard() {
		JPanel outer = new JPanel(new GridBagLayout());
		outer.setBorder(new EmptyBorder(20, 20, 20, 20));

		JPanel form = new JPanel(new GridBagLayout());
		form.setBorder(new TitledBorder("Skapa ny kund"));
		GridBagConstraints gbc = new GridBagConstraints();
		gbc.insets = new Insets(6, 8, 6, 8);
		gbc.fill = GridBagConstraints.HORIZONTAL;
		gbc.anchor = GridBagConstraints.WEST;

		newNameField = new JTextField(20);
		newSurnameField = new JTextField(20);
		newPNoField = new JTextField(20);

		addFormRow(form, gbc, 0, "Förnamn:", newNameField);
		addFormRow(form, gbc, 1, "Efternamn:", newSurnameField);
		addFormRow(form, gbc, 2, "Personnummer:", newPNoField);

		JButton createBtn = new JButton("Skapa kund");
		createBtn.addActionListener(e -> createCustomer());
		gbc.gridx = 0;
		gbc.gridy = 3;
		gbc.gridwidth = 2;
		gbc.anchor = GridBagConstraints.CENTER;
		form.add(createBtn, gbc);

		outer.add(form);
		return outer;
	}

	private JPanel buildCustomerDetailCard() {
		JPanel panel = new JPanel(new BorderLayout(8, 8));
		panel.setBorder(new EmptyBorder(10, 10, 10, 10));

		customerInfoLabel = new JLabel(" ");
		customerInfoLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
		customerInfoLabel.setBorder(new EmptyBorder(0, 2, 6, 0));
		panel.add(customerInfoLabel, BorderLayout.NORTH);

		JTabbedPane tabs = new JTabbedPane();
		tabs.addTab("Kundinfo", buildInfoTab());
		tabs.addTab("Konton", buildAccountsTab());
		panel.add(tabs, BorderLayout.CENTER);

		outputArea = new JTextArea(5, 40);
		outputArea.setEditable(false);
		outputArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
		JScrollPane outputScroll = new JScrollPane(outputArea);
		outputScroll.setBorder(new TitledBorder("Utdata / Meddelanden"));
		outputScroll.setPreferredSize(new Dimension(0, 130));
		panel.add(outputScroll, BorderLayout.SOUTH);

		return panel;
	}

	private JPanel buildInfoTab() {
		JPanel panel = new JPanel(new GridBagLayout());
		panel.setBorder(new EmptyBorder(14, 14, 14, 14));
		GridBagConstraints gbc = new GridBagConstraints();
		gbc.insets = new Insets(6, 8, 6, 8);
		gbc.fill = GridBagConstraints.HORIZONTAL;
		gbc.anchor = GridBagConstraints.WEST;

		editNameField = new JTextField(18);
		editSurnameField = new JTextField(18);

		addFormRow(panel, gbc, 0, "Nytt förnamn:", editNameField);
		addFormRow(panel, gbc, 1, "Nytt efternamn:", editSurnameField);

		JButton changeNameBtn = new JButton("Byt namn");
		JButton deleteCustomerBtn = new JButton("Ta bort kund");
		deleteCustomerBtn.setForeground(new Color(180, 0, 0));

		changeNameBtn.addActionListener(e -> changeCustomerName());
		deleteCustomerBtn.addActionListener(e -> deleteCustomer());

		JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
		btnRow.add(changeNameBtn);
		btnRow.add(deleteCustomerBtn);

		gbc.gridx = 0;
		gbc.gridy = 2;
		gbc.gridwidth = 2;
		panel.add(btnRow, gbc);

		return panel;
	}

	private JPanel buildAccountsTab() {
		JPanel panel = new JPanel(new BorderLayout(10, 10));
		panel.setBorder(new EmptyBorder(10, 10, 10, 10));

		accountListModel = new DefaultListModel<>();
		accountList = new JList<>(accountListModel);
		accountList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		accountList.setCellRenderer(new AccountCellRenderer());
		accountList.addListSelectionListener(e -> {
			if (!e.getValueIsAdjusting()) {
				onAccountSelected();
			}
		});
		JScrollPane accScroll = new JScrollPane(accountList);
		accScroll.setBorder(new TitledBorder("Konton"));
		panel.add(accScroll, BorderLayout.CENTER);

		panel.add(buildAccountOpsPanel(), BorderLayout.EAST);
		panel.add(buildCreateAccountPanel(), BorderLayout.SOUTH);

		return panel;
	}

	private JPanel buildAccountOpsPanel() {
		JPanel panel = new JPanel(new GridBagLayout());
		panel.setBorder(new TitledBorder("Kontoåtgärder"));
		panel.setPreferredSize(new Dimension(210, 0));
		GridBagConstraints gbc = new GridBagConstraints();
		gbc.insets = new Insets(5, 7, 5, 7);
		gbc.fill = GridBagConstraints.HORIZONTAL;

		amountField = new JTextField(10);
		addFormRow(panel, gbc, 0, "Belopp (kr):", amountField);

		JButton depositBtn = iconTextButton("Sätt in", IMG_PIGGY_BANK);
		JButton withdrawBtn = iconTextButton("Ta ut", IMG_CASH_OUT);
		JButton transBtn = new JButton("Visa transaktioner");
		JButton closeAccBtn = new JButton("Avsluta konto");
		closeAccBtn.setForeground(new Color(180, 0, 0));

		depositBtn.addActionListener(e -> doDeposit());
		withdrawBtn.addActionListener(e -> doWithdraw());
		transBtn.addActionListener(e -> showTransactions());
		closeAccBtn.addActionListener(e -> closeAccount());

		gbc.gridx = 0;
		gbc.gridwidth = 2;
		gbc.gridy = 1;
		panel.add(depositBtn, gbc);
		gbc.gridy = 2;
		panel.add(withdrawBtn, gbc);
		gbc.gridy = 3;
		panel.add(transBtn, gbc);
		gbc.gridy = 4;
		panel.add(closeAccBtn, gbc);

		return panel;
	}

	private JPanel buildCreateAccountPanel() {
		JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
		panel.setBorder(new TitledBorder("Skapa nytt konto"));

		JButton savingsBtn = new JButton("Sparkonto");
		JButton creditBtn = new JButton("Kreditkonto");
		savingsBtn.addActionListener(e -> createSavingsAccount());
		creditBtn.addActionListener(e -> createCreditAccount());

		panel.add(savingsBtn);
		panel.add(creditBtn);
		return panel;
	}

	/* ---- Event handlers with object-based selection ---- */

	private void onCustomerSelected() {
		CustomerListItem item = customerList.getSelectedValue();
		if (item == null) {
			return;
		}
		selectedPNo = item.getPersonalNumber();
		refreshCustomerDetail();
		showCard("customerDetail");
	}

	private void onAccountSelected() {
		AccountListItem item = accountList.getSelectedValue();
		if (item == null) {
			selectedAccountId = -1;
			return;
		}
		selectedAccountId = item.getAccountId();
	}

	private void refreshCustomerDetail() {
		if (selectedPNo == null) {
			return;
		}
		List<String> info = bankLogic.getCustomer(selectedPNo);
		if (info == null) {
			return;
		}
		customerInfoLabel.setText(info.get(0));
		refreshAccountList();
	}

	private void refreshAccountList() {
		accountListModel.clear();
		selectedAccountId = -1;
		if (selectedPNo == null) {
			return;
		}
		List<String> info = bankLogic.getCustomer(selectedPNo);
		if (info == null) {
			return;
		}
		// Skip index 0 which is customer info line; indexes 1..n are account lines
		for (int i = 1; i < info.size(); i++) {
			String accountLine = info.get(i);
			// Extract account ID from the line: format "accountId rest..."
			int accountId = Integer.parseInt(accountLine.split(" ")[0]);
			accountListModel.addElement(new AccountListItem(accountId, accountLine));
		}
	}

	private void refreshCustomerList() {
		customerListModel.clear();
		for (String s : bankLogic.getAllCustomers()) {
			// s format: "personalNumber name surname"
			String[] parts = s.split(" ", 3);
			if (parts.length >= 3) {
				customerListModel.addElement(new CustomerListItem(parts[0], parts[1], parts[2]));
			}
		}
	}

	private void createCustomer() {
		String name = newNameField.getText().trim();
		String surname = newSurnameField.getText().trim();
		String pNo = newPNoField.getText().trim();
		if (name.isEmpty() || surname.isEmpty() || pNo.isEmpty()) {
			showError("Alla fält måste fyllas i.");
			return;
		}
		if (bankLogic.createCustomer(name, surname, pNo)) {
			newNameField.setText("");
			newSurnameField.setText("");
			newPNoField.setText("");
			refreshCustomerList();
			JOptionPane.showMessageDialog(this, "Kund " + name + " " + surname + " skapad.", "Kund skapad", JOptionPane.INFORMATION_MESSAGE);
		} else {
			showError("En kund med personnummer " + pNo + " finns redan.");
		}
	}

	private void changeCustomerName() {
		if (selectedPNo == null) {
			return;
		}
		String name = editNameField.getText().trim();
		String surname = editSurnameField.getText().trim();
		if (name.isEmpty() && surname.isEmpty()) {
			showError("Ange minst ett nytt namn.");
			return;
		}
		if (bankLogic.changeCustomerName(name, surname, selectedPNo)) {
			editNameField.setText("");
			editSurnameField.setText("");
			refreshCustomerList();
			refreshCustomerDetail();
			appendOutput("✔ Kundnamn uppdaterat.");
		} else {
			showError("Kunde inte uppdatera namn.");
		}
	}

	private void deleteCustomer() {
		if (selectedPNo == null) {
			return;
		}
		int choice = JOptionPane.showConfirmDialog(this, "Ta bort kunden? Alla konton avslutas.", "Bekräfta borttagning", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
		if (choice != JOptionPane.YES_OPTION) {
			return;
		}
		List<String> result = bankLogic.deleteCustomer(selectedPNo);
		if (result != null) {
			StringBuilder sb = new StringBuilder("Kund borttagen:\n");
			for (String line : result) {
				sb.append(line).append('\n');
			}
			selectedPNo = null;
			selectedAccountId = -1;
			refreshCustomerList();
			refreshAccountList();
			customerInfoLabel.setText(" ");
			showCard("welcome");
			JOptionPane.showMessageDialog(this, sb.toString(), "Kund borttagen", JOptionPane.INFORMATION_MESSAGE);
		} else {
			showError("Kunden kunde inte tas bort.");
		}
	}

	private void createSavingsAccount() {
		if (selectedPNo == null) {
			return;
		}
		int id = bankLogic.createSavingsAccount(selectedPNo);
		if (id != -1) {
			refreshAccountList();
			appendOutput("✔ Sparkonto skapat. Kontonummer: " + id + ".");
		} else {
			showError("Kunde inte skapa sparkonto.");
		}
	}

	private void createCreditAccount() {
		if (selectedPNo == null) {
			return;
		}
		int id = bankLogic.createCreditAccount(selectedPNo);
		if (id != -1) {
			refreshAccountList();
			appendOutput("✔ Kreditkonto skapat. Kontonummer: " + id + ".");
		} else {
			showError("Kunde inte skapa kreditkonto.");
		}
	}

	private void doDeposit() {
		if (!checkAccountSelected()) {
			return;
		}
		int amount = parseAmount();
		if (amount <= 0) {
			return;
		}
		if (bankLogic.deposit(selectedPNo, selectedAccountId, amount)) {
			refreshAccountList();
			appendOutput("✔ Insättning: " + amount + " kr på konto " + selectedAccountId + ".");
			amountField.setText("");
		} else {
			showError("Insättningen misslyckades.");
		}
	}

	private void doWithdraw() {
		if (!checkAccountSelected()) {
			return;
		}
		int amount = parseAmount();
		if (amount <= 0) {
			return;
		}
		if (bankLogic.withdraw(selectedPNo, selectedAccountId, amount)) {
			refreshAccountList();
			appendOutput("✔ Uttag: " + amount + " kr från konto " + selectedAccountId + ".");
			amountField.setText("");
		} else {
			showError("Uttaget misslyckades. Kontrollera saldo och gräns.");
		}
	}

	private void showTransactions() {
		if (!checkAccountSelected()) {
			return;
		}
		List<String> trans = bankLogic.getTransactions(selectedPNo, selectedAccountId);
		if (trans == null || trans.isEmpty()) {
			appendOutput("Inga transaktioner för konto " + selectedAccountId + ".");
			return;
		}
		StringBuilder sb = new StringBuilder("── Transaktioner för konto " + selectedAccountId + " ──\n");
		for (String t : trans) {
			sb.append(t).append('\n');
		}
		appendOutput(sb.toString());
	}

	private void closeAccount() {
		if (!checkAccountSelected()) {
			return;
		}
		int choice = JOptionPane.showConfirmDialog(this, "Avsluta konto " + selectedAccountId + "?\nRänta beräknas och visas.", "Bekräfta kontoavstängning", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
		if (choice != JOptionPane.YES_OPTION) {
			return;
		}
		String result = bankLogic.closeAccount(selectedPNo, selectedAccountId);
		if (result != null) {
			selectedAccountId = -1;
			refreshAccountList();
			JOptionPane.showMessageDialog(this, "Konto avslutat:\n" + result, "Kontostängning", JOptionPane.INFORMATION_MESSAGE);
			appendOutput("✔ Konto avslutat:\n" + result);
		} else {
			showError("Kontot kunde inte avslutas.");
		}
	}

	/* ---- File / DB / JSON / CSV persistence ---- */

	private void saveBankToFile() {
		try {
			Path file = chooseFileForSaving("Spara banken till fil", "bank.ser", BANK_FILE_FILTER, "ser");
			if (file == null) {
				return;
			}
			bankLogic.saveToFile(file);
			appendOutput("✔ Banken sparades till " + file + ".");
			showInfo("Banken sparades till\n" + file);
		} catch (IOException ex) {
			showError("Kunde inte spara banken: " + ex.getMessage());
		}
	}

	private void loadBankFromFile() {
		try {
			Path file = chooseFileForOpening("Ladda bank från fil", BANK_FILE_FILTER);
			if (file == null) {
				return;
			}
			bankLogic = BankLogic.loadFromFile(file);
			clearSelectionAfterReload();
			refreshCustomerList();
			showCard("welcome");
			appendOutput("✔ Banken laddades från " + file + ".");
			showInfo("Banken laddades från\n" + file);
		} catch (IOException | ClassNotFoundException ex) {
			showError("Kunde inte läsa bankfilen: " + ex.getMessage());
		}
	}

	private void saveBankToDatabase() {
		try {
			bankLogic.saveToDatabase();
			appendOutput("✔ Banken sparades till databas (data/anolan1/bank).");
			showInfo("Banken sparades till databasen.");
		} catch (Exception ex) {
			String msg = ex.getMessage();
			if (msg != null && (msg.contains("Driver") || msg.contains("driver"))) {
				msg = "HSQLDB-drivrutinen hittades inte. Kontrollera att hsqldb.jar finns i klassökvägen.";
			} else if (msg != null && (msg.contains("connect") || msg.contains("Connection refused"))) {
				msg = "Kunde inte ansluta till databasen. Databasefilerna kan vara låsta av en annan process.";
			}
			showError("Kunde inte spara till databas: " + msg);
			appendOutput("✗ Databasfel: " + ex.toString());
		}
	}

	private void loadBankFromDatabase() {
		try {
			bankLogic.loadFromDatabase();
			clearSelectionAfterReload();
			refreshCustomerList();
			showCard("welcome");
			appendOutput("✔ Banken laddades från databas (data/anolan1/bank).");
			showInfo("Banken laddades från databasen.");
		} catch (Exception ex) {
			String msg = ex.getMessage();
			if (msg == null) {
				msg = "Okänt fel.";
			} else if (msg.contains("Driver") || msg.contains("driver")) {
				msg = "HSQLDB-drivrutinen hittades inte. Kontrollera att hsqldb.jar finns i klassökvägen.";
			} else if (msg.contains("connect") || msg.contains("Connection refused") || msg.contains("låst") || msg.contains("lock")) {
				msg = "Kunde inte ansluta till databasen. Databasefilerna kan vara låsta av en annan process.\nTa bort data/anolan1/bank.lck om det finns.";
			} else if (msg.contains("ingen bankdata")) {
				msg = "Databasen innehåller ingen bankdata. Spara först till databasen.";
			}
			showError("Kunde inte ladda från databas: " + msg);
			appendOutput("✗ Databasfel: " + ex.toString());
		}
	}

	private void saveBankToJson() {
		try {
			Path file = chooseFileForSaving("Spara banken som JSON", "bank.json", JSON_FILE_FILTER, "json");
			if (file == null) {
				return;
			}
			bankLogic.saveToJson(file);
			appendOutput("✔ Banken sparades som JSON till " + file + ".");
			showInfo("Banken sparades som JSON till\n" + file);
		} catch (Exception ex) {
			showError("Kunde inte spara som JSON: " + ex.getMessage());
			appendOutput("✗ JSON-fel: " + ex.toString());
		}
	}

	private void loadBankFromJson() {
		try {
			Path file = chooseFileForOpening("Ladda bank från JSON", JSON_FILE_FILTER);
			if (file == null) {
				return;
			}
			bankLogic = BankLogic.loadFromJson(file);
			clearSelectionAfterReload();
			refreshCustomerList();
			showCard("welcome");
			appendOutput("✔ Banken laddades från JSON " + file + ".");
			showInfo("Banken laddades från JSON\n" + file);
		} catch (Exception ex) {
			showError("Kunde inte ladda JSON: " + ex.getMessage());
			appendOutput("✗ JSON-fel: " + ex.toString());
		}
	}

	private void exportAccountsToCsv() {
		if (bankLogic.getAllCustomers().isEmpty()) {
			showError("Det finns inga kunder att exportera.");
			return;
		}
		try {
			Path file = chooseFileForSaving("Exportera konton som CSV", "bank_accounts.csv", CSV_FILE_FILTER, "csv");
			if (file == null) {
				return;
			}
			bankLogic.exportAllAccountsToCsv(file);
			appendOutput("✔ Konton exporterade som CSV till " + file + ".");
			showInfo("Konton exporterade som CSV till\n" + file);
		} catch (Exception ex) {
			showError("Kunde inte exportera CSV: " + ex.getMessage());
			appendOutput("✗ CSV-fel: " + ex.toString());
		}
	}

	/* ---- Statement operations ---- */

	private void saveStatementToFile() {
		if (!checkAccountSelected()) {
			return;
		}
		try {
			Path file = chooseFileForSaving("Spara kontoutdrag", "konto-" + selectedAccountId + ".txt", TEXT_FILE_FILTER, "txt");
			if (file == null) {
				return;
			}
			String statement = bankLogic.getTransactionStatement(selectedPNo, selectedAccountId);
			if (statement == null) {
				showError("Kontoutdraget kunde inte skapas.");
				return;
			}
			Files.writeString(file, statement, StandardCharsets.UTF_8);
			appendOutput("✔ Kontoutdrag sparat till " + file + ".");
			showInfo("Kontoutdrag sparat till\n" + file);
		} catch (IOException ex) {
			showError("Kunde inte spara kontoutdraget: " + ex.getMessage());
		}
	}

	private void openStatementFromFile() {
		try {
			Path file = chooseFileForOpening("Öppna kontoutdrag", TEXT_FILE_FILTER);
			if (file == null) {
				return;
			}
			String content = Files.readString(file, StandardCharsets.UTF_8);
			showTextDialog("Kontoutdrag", content);
		} catch (IOException ex) {
			showError("Kunde inte läsa textfilen: " + ex.getMessage());
		}
	}

	/* ---- Utility helpers ---- */

	private int parseAmount() {
		try {
			int val = Integer.parseInt(amountField.getText().trim());
			if (val <= 0) {
				throw new NumberFormatException();
			}
			return val;
		} catch (NumberFormatException ex) {
			showError("Ange ett positivt heltal som belopp.");
			return -1;
		}
	}

	private boolean checkAccountSelected() {
		if (selectedAccountId == -1) {
			showError("Välj ett konto i listan.");
			return false;
		}
		return true;
	}

	private void appendOutput(String text) {
		outputArea.append(text + "\n");
		outputArea.setCaretPosition(outputArea.getDocument().getLength());
	}

	private void showInfo(String message) {
		JOptionPane.showMessageDialog(this, message, "Information", JOptionPane.INFORMATION_MESSAGE);
	}

	private void showError(String msg) {
		JOptionPane.showMessageDialog(this, msg, "Fel", JOptionPane.ERROR_MESSAGE);
	}

	private Path chooseFileForSaving(String title, String defaultFileName, FileNameExtensionFilter filter, String extension) throws IOException {
		Path dataDir = ensureStorageDirectory();
		JFileChooser chooser = new JFileChooser(dataDir.toFile());
		chooser.setDialogTitle(title);
		chooser.setAcceptAllFileFilterUsed(false);
		chooser.setFileFilter(filter);
		chooser.setSelectedFile(dataDir.resolve(defaultFileName).toFile());
		int result = chooser.showSaveDialog(this);
		if (result != JFileChooser.APPROVE_OPTION) {
			return null;
		}
		Path file = ensureExtension(chooser.getSelectedFile().toPath(), extension);
		if (Files.exists(file) && !confirmOverwrite(file)) {
			return null;
		}
		return file;
	}

	private Path chooseFileForOpening(String title, FileNameExtensionFilter filter) throws IOException {
		Path dataDir = ensureStorageDirectory();
		JFileChooser chooser = new JFileChooser(dataDir.toFile());
		chooser.setDialogTitle(title);
		chooser.setAcceptAllFileFilterUsed(false);
		chooser.setFileFilter(filter);
		int result = chooser.showOpenDialog(this);
		if (result != JFileChooser.APPROVE_OPTION) {
			return null;
		}
		return chooser.getSelectedFile().toPath();
	}

	private Path ensureExtension(Path file, String extension) {
		String name = file.getFileName().toString();
		if (name.toLowerCase().endsWith("." + extension.toLowerCase())) {
			return file;
		}
		return file.resolveSibling(name + "." + extension);
	}

	private boolean confirmOverwrite(Path file) {
		int choice = JOptionPane.showConfirmDialog(this, "Filen finns redan. Vill du skriva över den?\n" + file, "Skriv över fil", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
		return choice == JOptionPane.YES_OPTION;
	}

	private Path ensureStorageDirectory() throws IOException {
		Files.createDirectories(STORAGE_DIRECTORY);
		return STORAGE_DIRECTORY;
	}

	private void clearSelectionAfterReload() {
		selectedPNo = null;
		selectedAccountId = -1;
		customerList.clearSelection();
		accountList.clearSelection();
		accountListModel.clear();
		customerInfoLabel.setText(" ");
		outputArea.setText("");
	}

	private void showTextDialog(String title, String content) {
		JTextArea textArea = new JTextArea(content, 24, 70);
		textArea.setEditable(false);
		textArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
		textArea.setCaretPosition(0);
		JScrollPane scrollPane = new JScrollPane(textArea);
		JOptionPane.showMessageDialog(this, scrollPane, title, JOptionPane.INFORMATION_MESSAGE);
	}

	private void addFormRow(JPanel panel, GridBagConstraints gbc, int row, String labelText, JComponent field) {
		gbc.gridwidth = 1;
		gbc.gridx = 0;
		gbc.gridy = row;
		panel.add(new JLabel(labelText), gbc);
		gbc.gridx = 1;
		panel.add(field, gbc);
	}

	private ImageIcon scaledIcon(String resourcePath, int w, int h) {
		URL url = getClass().getResource(resourcePath);
		if (url == null) {
			return null;
		}
		ImageIcon raw = new ImageIcon(url);
		Image scaled = raw.getImage().getScaledInstance(w, h, Image.SCALE_SMOOTH);
		return new ImageIcon(scaled);
	}

	private JButton iconTextButton(String text, String iconPath) {
		ImageIcon icon = scaledIcon(iconPath, 16, 16);
		return (icon != null) ? new JButton(text, icon) : new JButton(text);
	}
}