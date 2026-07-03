package gui;

import api.Customer;
import api.CustomerManager;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * Κλάση MenuCustomer: Υπεύθυνη για το γραφικό περιβάλλον διαχείρισης πελατών.
 * Επιτρέπει την προβολή, προσθήκη, ενημέρωση και αναζήτηση πελατών.
 * @author Παναγιώτα Πανώρα
 */
public class MenuCustomer {

    // Βασικά Πεδία
    private JFrame frame;  // Το κύριο παράθυρο της ενότητας
    private JTable table;  // Ο πίνακας εμφάνισης δεδομένων
    private DefaultTableModel tableModel; // Το μοντέλο που ελέγχει τα δεδομένα του πίνακα
    private CustomerManager customerManager = CustomerManager.getInstance(); // Ο manager για τη λογική των δεδομένων
    /**
     * Δημιουργεί και εμφανίζει το κεντρικό παράθυρο διαχείρισης πελατών.
     */
    public void showMenu() {
        // Φόρτωση δεδομένων από τη μόνιμη αποθήκευση στη μνήμη της εφαρμογής
        customerManager.load();

        // Αρχικοποίηση παραθύρου
        frame = new JFrame("Διαχείριση Πελατών");
        frame.setSize(800, 400);
        frame.setLocationRelativeTo(null); // Κεντράρισμα στην οθόνη
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE); // Κλείνει μόνο το τρέχον παράθυρο

        // Ορισμός επικεφαλίδων πίνακα και απενεργοποίηση απευθείας επεξεργασίας κελιών
        String[] columns = {"ΑΦΜ", "Όνομα", "Επώνυμο", "Τηλέφωνο", "Email"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Απενεργοποίηση επεξεργασίας των κελιών απευθείας στον πίνακα, για να μην μπορεί ο χρήστης να αλλάξει τα κελιά
            }
        };
        table = new JTable(tableModel);
        // Αρχικό γέμισμα του πίνακα με τους υπάρχοντες πελάτες
        loadCustomers();

        // Τοποθέτηση πίνακα σε ScrollPane για δυνατότητα κύλισης
        JScrollPane scrollPane = new JScrollPane(table);
        frame.add(scrollPane, BorderLayout.CENTER);

        // Δημιουργία Πάνελ Κουμπιών
        JPanel panel = new JPanel();
        JButton backButton = new JButton("Αρχική σελίδα");
        JButton addButton = new JButton("Προσθήκη");
        JButton updateButton = new JButton("Ενημέρωση");
        JButton searchButton = new JButton("Αναζήτηση");

        panel.add(backButton);
        panel.add(addButton);
        panel.add(updateButton);
        panel.add(searchButton);

        frame.add(panel, BorderLayout.SOUTH);

        // Σύνδεση Λειτουργιών με Κουμπιά
        addButton.addActionListener(e -> addCustomerDialog());
        updateButton.addActionListener(e -> updateCustomerDialog());
        searchButton.addActionListener(e -> searchCustomerDialog());

        // Κλείσιμο παραθύρου και επιστροφή στην αρχική σελίδα
        backButton.addActionListener(e -> {
            frame.dispose();
            new StartPage();
        });

        frame.setVisible(true);
    }

    /**
     * Καθαρίζει τον πίνακα και τον γεμίζει με όλα τα δεδομένα από τον Manager.
     */
    private void loadCustomers() {
        tableModel.setRowCount(0); // Καθαρισμός γραμμών πίνακα
        List<Customer> all = customerManager.getAll(); // Λήψη λίστας πελατών
        for (Customer c : all) {
            // Προσθήκη κάθε πελάτη ως νέα γραμμή στο μοντέλο του πίνακα
            tableModel.addRow(new Object[]{c.getAfm(), c.getName(), c.getSurname(), c.getPhone(), c.getEmail()});
        }
    }

    /**
     * Δημιουργεί ένα αναδυόμενο παράθυρο για την εισαγωγή νέου πελάτη.
     */
    private void addCustomerDialog() {
        JDialog dialog = new JDialog(frame, "Προσθήκη Πελάτη", true);
        dialog.setLayout(new GridBagLayout()); // Χρήση πλέγματος για ακριβή στοίχιση
        dialog.setSize(500, 500);
        dialog.setLocationRelativeTo(frame);

        // Ρυθμίσεις GridBagLayout (περιθώρια και γέμισμα)
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Πεδία Κειμένου
        JTextField afmField = new JTextField(15);
        JTextField nameField = new JTextField(15);
        JTextField surnameField = new JTextField(15);
        JTextField phoneField = new JTextField(15);
        JTextField emailField = new JTextField(15);

        //  Ετικέτες και Μηνύματα Σφάλματος
        JLabel afmLabel = new JLabel("ΑΦΜ:");
        JLabel nameLabel = new JLabel("Όνομα:");
        JLabel surnameLabel = new JLabel("Επώνυμο:");
        JLabel phoneLabel = new JLabel("Τηλέφωνο:");
        JLabel emailLabel = new JLabel("Email:");

        // Χρώμα σφαλμάτων (Κόκκινο)
        Color errorColor = new Color(200, 0, 0);
        JLabel afmErrorLabel = new JLabel(" ");
        afmErrorLabel.setForeground(errorColor);
        JLabel nameErrorLabel = new JLabel(" ");
        nameErrorLabel.setForeground(errorColor);
        JLabel surnameErrorLabel = new JLabel(" ");
        surnameErrorLabel.setForeground(errorColor);
        JLabel phoneErrorLabel = new JLabel(" ");
        phoneErrorLabel.setForeground(errorColor);
        JLabel emailErrorLabel = new JLabel(" ");
        emailErrorLabel.setForeground(errorColor);
        JLabel generalErrorLabel = new JLabel(" ");
        generalErrorLabel.setForeground(errorColor);

        // Τοποθέτηση Στοιχείων στο Πλέγμα
        int y = 0;
        // Σειρά ΑΦΜ
        gbc.gridx = 0; gbc.gridy = y; dialog.add(afmLabel, gbc);
        gbc.gridx = 1; gbc.gridy = y++; dialog.add(afmField, gbc);
        gbc.gridx = 1; gbc.gridy = y++; dialog.add(afmErrorLabel, gbc);

        // Σειρά Όνομα
        gbc.gridx = 0; gbc.gridy = y; dialog.add(nameLabel, gbc);
        gbc.gridx = 1; gbc.gridy = y++; dialog.add(nameField, gbc);
        gbc.gridx = 1; gbc.gridy = y++; dialog.add(nameErrorLabel, gbc);

        // Σειρά Επώνυμο
        gbc.gridx = 0; gbc.gridy = y; dialog.add(surnameLabel, gbc);
        gbc.gridx = 1; gbc.gridy = y++; dialog.add(surnameField, gbc);
        gbc.gridx = 1; gbc.gridy = y++; dialog.add(surnameErrorLabel, gbc);

        // Σειρά Τηλέφωνο
        gbc.gridx = 0; gbc.gridy = y; dialog.add(phoneLabel, gbc);
        gbc.gridx = 1; gbc.gridy = y++; dialog.add(phoneField, gbc);
        gbc.gridx = 1; gbc.gridy = y++; dialog.add(phoneErrorLabel, gbc);

        // Σειρά Email
        gbc.gridx = 0; gbc.gridy = y; dialog.add(emailLabel, gbc);
        gbc.gridx = 1; gbc.gridy = y++; dialog.add(emailField, gbc);
        gbc.gridx = 1; gbc.gridy = y++; dialog.add(emailErrorLabel, gbc);

        //Κουμπιά ελέγχου διαλόγου
        JButton okButton = new JButton("OK");
        JButton cancelButton = new JButton("Άκυρο");
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.add(cancelButton);
        buttonPanel.add(okButton);

        // Προσθήκη γενικού σφάλματος και πάνελ κουμπιών
        gbc.gridx = 0; gbc.gridy = y; gbc.gridwidth = 2; dialog.add(generalErrorLabel, gbc);
        gbc.gridy++;
        gbc.gridx = 0; gbc.gridy = y + 1; gbc.gridwidth = 2; dialog.add(buttonPanel, gbc);

        // Λειτουργικότητα κουμπιού Άκυρο
        cancelButton.addActionListener(e -> dialog.dispose());

        // Λειτουργικότητα κουμπιού OK (Επικύρωση και Αποθήκευση)
        okButton.addActionListener(e -> {
            boolean isValid = true;

            // Καθαρισμός προηγούμενων σφαλμάτων
            afmErrorLabel.setText(" ");
            nameErrorLabel.setText(" ");
            surnameErrorLabel.setText(" ");
            phoneErrorLabel.setText(" ");
            emailErrorLabel.setText(" ");

            // Έλεγχος ΑΦΜ (Αριθμός και κενό)
            String afmText = afmField.getText().trim();
            int afm = -1;
            if (afmText.isEmpty()) { isValid = false; afmErrorLabel.setText("Το ΑΦΜ είναι υποχρεωτικό."); }
            else if (!afmText.matches("\\d+")) { isValid = false; afmErrorLabel.setText("Το ΑΦΜ πρέπει να είναι αριθμός."); }
            else if (afmText.length() != 9) { isValid = false; afmErrorLabel.setText("Το ΑΦΜ πρέπει να έχει 9 ψηφία."); }
            else {
                try {
                    afm = Integer.parseInt(afmText);
                    if (afm < 0) { isValid = false; afmErrorLabel.setText("Το ΑΦΜ δεν μπορεί να είναι αρνητικό."); }
                } catch (NumberFormatException ex) {
                    // This should not happen due to the regex check, but as a fallback
                    isValid = false; afmErrorLabel.setText("Το ΑΦΜ δεν είναι έγκυρος αριθμός.");
                }
            }

            // Έλεγχος Όνομα
            String nameText = nameField.getText().trim();
            if (nameText.isEmpty()) { isValid = false; nameErrorLabel.setText("Το όνομα είναι υποχρεωτικό."); }
            else if (nameText.length() > 50) { isValid = false; nameErrorLabel.setText("Το όνομα πρέπει να είναι έως 50 χαρακτήρες."); }

            // Έλεγχος Επώνυμο
            String surnameText = surnameField.getText().trim();
            if (surnameText.isEmpty()) { isValid = false; surnameErrorLabel.setText("Το επώνυμο είναι υποχρεωτικό."); }
            else if (surnameText.length() > 50) { isValid = false; surnameErrorLabel.setText("Το επώνυμο πρέπει να είναι έως 50 χαρακτήρες."); }

            // Έλεγχος Τηλέφωνο (Αριθμός και κενό)
            String phoneText = phoneField.getText().trim();
            if (phoneText.isEmpty()) { isValid = false; phoneErrorLabel.setText("Το τηλέφωνο είναι υποχρεωτικό."); }
            else if (!phoneText.matches("\\d+")) { isValid = false; phoneErrorLabel.setText("Το τηλέφωνο πρέπει να είναι αριθμός."); }
            else if (phoneText.length() > 14) { isValid = false; phoneErrorLabel.setText("Το τηλέφωνο πρέπει να είναι έως 14 χαρακτήρες."); }


            // Έλεγχος Email
            String emailText = emailField.getText().trim();
            if (emailText.isEmpty()) { isValid = false; emailErrorLabel.setText("Το email είναι υποχρεωτικό."); }
            else if (emailText.length() > 50) { isValid = false; emailErrorLabel.setText("Το email πρέπει να είναι έως 50 χαρακτήρες."); }

            // Αν όλα τα πεδία είναι σωστά, γίνεται η προσθήκη
            if (isValid) {
                try {
                    Customer c = new Customer(afm, nameText, surnameText, phoneText, emailText);
                    customerManager.addCustomer(c);
                    loadCustomers(); // Ανανέωση πίνακα
                    dialog.dispose();
                } catch (IllegalArgumentException ex) {
                    // Σφάλμα από το Business Logic (π.χ. αν το ΑΦΜ υπάρχει ήδη)
                    generalErrorLabel.setText(ex.getMessage());
                }
            }
        });
        dialog.setVisible(true);
    }

    /**
     * Ενημερώνει τα στοιχεία του επιλεγμένου πελάτη.
     */
    private void updateCustomerDialog() {
        // Λήψη επιλεγμένης γραμμής
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(frame, "Παρακαλώ επιλέξτε έναν πελάτη από τον πίνακα.", "Προσοχή", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Λήψη ΑΦΜ από τον πίνακα
        int afm = (int) tableModel.getValueAt(selectedRow, 0);
        Customer oldCustomer = customerManager.getById(afm);

        JDialog dialog = new JDialog(frame, "Ενημέρωση Πελάτη", true);
        dialog.setLayout(new GridBagLayout());
        dialog.setSize(500, 500);
        dialog.setLocationRelativeTo(frame);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Πεδία Κειμένου
        JTextField nameField = new JTextField(oldCustomer.getName(), 15);
        JTextField surnameField = new JTextField(oldCustomer.getSurname(), 15);
        JTextField phoneField = new JTextField(String.valueOf(oldCustomer.getPhone()), 15);
        JTextField emailField = new JTextField(oldCustomer.getEmail(), 15);

        // Ετικέτες και Μηνύματα Σφάλματος
        JLabel nameLabel = new JLabel("Όνομα:");
        JLabel surnameLabel = new JLabel("Επώνυμο:");
        JLabel phoneLabel = new JLabel("Τηλέφωνο:");
        JLabel emailLabel = new JLabel("Email:");

        Color errorColor = new Color(200, 0, 0);
        JLabel nameErrorLabel = new JLabel(" ");
        nameErrorLabel.setForeground(errorColor);
        JLabel surnameErrorLabel = new JLabel(" ");
        surnameErrorLabel.setForeground(errorColor);
        JLabel phoneErrorLabel = new JLabel(" ");
        phoneErrorLabel.setForeground(errorColor);
        JLabel emailErrorLabel = new JLabel(" ");
        emailErrorLabel.setForeground(errorColor);

        // Τοποθέτηση Στοιχείων στο Πλέγμα
        int y = 0;
        gbc.gridx = 0; gbc.gridy = y; dialog.add(nameLabel, gbc);
        gbc.gridx = 1; gbc.gridy = y++; dialog.add(nameField, gbc);
        gbc.gridx = 1; gbc.gridy = y++; dialog.add(nameErrorLabel, gbc);

        gbc.gridx = 0; gbc.gridy = y; dialog.add(surnameLabel, gbc);
        gbc.gridx = 1; gbc.gridy = y++; dialog.add(surnameField, gbc);
        gbc.gridx = 1; gbc.gridy = y++; dialog.add(surnameErrorLabel, gbc);

        gbc.gridx = 0; gbc.gridy = y; dialog.add(phoneLabel, gbc);
        gbc.gridx = 1; gbc.gridy = y++; dialog.add(phoneField, gbc);
        gbc.gridx = 1; gbc.gridy = y++; dialog.add(phoneErrorLabel, gbc);

        gbc.gridx = 0; gbc.gridy = y; dialog.add(emailLabel, gbc);
        gbc.gridx = 1; gbc.gridy = y++; dialog.add(emailField, gbc);
        gbc.gridx = 1; gbc.gridy = y++; dialog.add(emailErrorLabel, gbc);

        JButton okButton = new JButton("OK");
        JButton cancelButton = new JButton("Άκυρο");
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.add(cancelButton);
        buttonPanel.add(okButton);

        gbc.gridx = 0; gbc.gridy = y; gbc.gridwidth = 2; dialog.add(buttonPanel, gbc);

        cancelButton.addActionListener(e -> dialog.dispose());

        okButton.addActionListener(e -> {
            boolean isValid = true;

            nameErrorLabel.setText(" ");
            surnameErrorLabel.setText(" ");
            phoneErrorLabel.setText(" ");
            emailErrorLabel.setText(" ");

            String nameText = nameField.getText().trim();
            if (nameText.isEmpty()) { isValid = false; nameErrorLabel.setText("Το όνομα είναι υποχρεωτικό."); }
            else if (nameText.length() > 50) { isValid = false; nameErrorLabel.setText("Το όνομα πρέπει να είναι έως 50 χαρακτήρες."); }

            String surnameText = surnameField.getText().trim();
            if (surnameText.isEmpty()) { isValid = false; surnameErrorLabel.setText("Το επώνυμο είναι υποχρεωτικό."); }
            else if (surnameText.length() > 50) { isValid = false; surnameErrorLabel.setText("Το επώνυμο πρέπει να είναι έως 50 χαρακτήρες."); }

            String phoneText = phoneField.getText().trim();
            if (phoneText.isEmpty()) { isValid = false; phoneErrorLabel.setText("Το τηλέφωνο είναι υποχρεωτικό."); }
            else if (!phoneText.matches("\\d+")) { isValid = false; phoneErrorLabel.setText("Το τηλέφωνο πρέπει να είναι αριθμός."); }
            else if (phoneText.length() > 14) { isValid = false; phoneErrorLabel.setText("Το τηλέφωνο πρέπει να είναι έως 14 χαρακτήρες."); }

            String emailText = emailField.getText().trim();
            if (emailText.isEmpty()) { isValid = false; emailErrorLabel.setText("Το email είναι υποχρεωτικό."); }
            else if (emailText.length() > 50) { isValid = false; emailErrorLabel.setText("Το email πρέπει να είναι έως 50 χαρακτήρες."); }

            if (isValid) {
                Customer newC = new Customer(afm, nameText, surnameText, phoneText, emailText);
                customerManager.updateCustomer(newC);
                loadCustomers();
                dialog.dispose();
            }
        });
        dialog.setVisible(true);
    }

    /**
     * Αναζήτηση πελατών με βάση πολλαπλά κριτήρια.
     */
    private void searchCustomerDialog() {
        JTextField afmField = new JTextField();
        JTextField nameField = new JTextField();
        JTextField surnameField = new JTextField();
        JTextField phoneField = new JTextField();

        Object[] message = { "ΑΦΜ:", afmField, "Όνομα:", nameField, "Επώνυμο:", surnameField, "Τηλέφωνο:", phoneField };
        int option = JOptionPane.showConfirmDialog(frame, message, "Αναζήτηση Πελάτη", JOptionPane.OK_CANCEL_OPTION);

        if (option == JOptionPane.OK_OPTION) {
            try {
                // Αν το πεδίο είναι κενό στέλνουμε null, αλλιώς την τιμή
                Integer afm = afmField.getText().trim().isEmpty() ? null : Integer.parseInt(afmField.getText().trim());
                String name = nameField.getText().trim().isEmpty() ? null : nameField.getText().trim();
                String surname = surnameField.getText().trim().isEmpty() ? null : surnameField.getText().trim();
                String phone = phoneField.getText().trim().isEmpty() ? null : phoneField.getText().trim();
                // Εκτέλεση αναζήτησης και ενημέρωση του πίνακα με τα αποτελέσματα
                List<Customer> results = customerManager.searchCustomers(afm, name, surname, phone);
                tableModel.setRowCount(0);
                for (Customer c : results) {
                    tableModel.addRow(new Object[]{c.getAfm(), c.getName(), c.getSurname(), c.getPhone(), c.getEmail()});
                }
                JOptionPane.showMessageDialog(frame, results.size() + " πελάτες βρέθηκαν!");
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(frame, "Το ΑΦΜ πρέπει να είναι αριθμός.", "Σφάλμα", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}