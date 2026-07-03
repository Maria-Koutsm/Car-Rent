package gui;

import api.Employee;
import api.EmployeeManager;
import java.awt.*;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

/**
 * Κλάση MenuEmployee: Υπεύθυνη για το γραφικό περιβάλλον διαχείρισης χρηστών/υπαλλήλων.
 * Παρέχει λειτουργίες προβολής, εγγραφής νέου χρήστη και διαγραφής.
 * @author Μαρία Κουτσμανή
 */
public class MenuEmployee {

    // Πεδία Κλάσης
    private JFrame frame; // Το παράθυρο της εφαρμογής
    private JTable table; // Το στοιχείο του πίνακα στην οθόνη
    private DefaultTableModel tableModel; // Το μοντέλο που κρατάει τα δεδομένα του πίνακα
    private EmployeeManager empManager = EmployeeManager.getInstance(); // Διαχειριστής της λίστας υπαλλήλων
    /**
     * Δημιουργεί το κύριο παράθυρο διαχείρισης χρηστών.
     */
    public void showMenu() {
        // Φόρτωση των δεδομένων των υπαλλήλων από το αρχείο
        empManager.load();

        frame = new JFrame("Διαχείριση Χρηστών"); // Δημιουργία παραθύρου με τίτλο
        frame.setSize(700, 450); // Ορισμός διαστάσεων
        frame.setLocationRelativeTo(null); // Κεντράρισμα παραθύρου
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE); // Κλείσιμο του παραθύρου

        // Ορισμός των στηλών του πίνακα
        String[] columns = {"Όνομα", "Επώνυμο", "Username", "Email"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Απενεργοποίηση επεξεργασίας των κελιών απευθείας στον πίνακα, για να μην μπορεί ο χρήστης να αλλάξει τα κελιά
            }
        };
        table = new JTable(tableModel);
        // Φόρτωση των υπαλλήλων στον πίνακα
        loadEmployees();
        // Προσθήκη scrollbar στον πίνακα και τοποθέτηση στο κέντροο
        frame.add(new JScrollPane(table), BorderLayout.CENTER);
        // Δημιουργία Κουμπιών
        JPanel panel = new JPanel();
        JButton backButton = new JButton("Αρχική σελίδα");
        JButton addButton = new JButton("Προσθήκη Χρήστη");
        JButton deleteButton = new JButton("Διαγραφή Χρήστη");
        JButton logoutButton = new JButton("Αποσύνδεση");

        // Κάνω κόκκινο χρώμα το κουμπί της αποσυνδεσης
        logoutButton.setBackground(new Color(255, 102, 102));
        // Προσθήκη των κουμπιών στο πάνελ
        panel.add(backButton);
        panel.add(addButton);
        panel.add(deleteButton);
        panel.add(logoutButton);
        frame.add(panel, BorderLayout.SOUTH); // Τοποθέτηση του πάνελ στο κάτω μέρος του παραθύρου

        // Λειτουργικότητα Κουμπιών
        // Άνοιγμα διαλόγου για εγγραφή νέου υπαλλήλου
        addButton.addActionListener(e -> addEmployeeDialog());
        // Διαγραφή του επιλεγμένου υπαλλήλου από τον πίνακα
        deleteButton.addActionListener(e -> deleteSelectedEmployee());
        // Κλείσιμο τρέχοντος παραθύρου και επιστροφή στο Login για αποσύνδεση χρήστη
        logoutButton.addActionListener(e -> {
            frame.dispose(); // Κλείσιμο τρέχοντος παραθύρου
            new gui.LoginGUI().setVisible(true); // επιστροφή στο παράθυρο login
        });

        // Επιστροφή στην Αρχική Σελίδα του συστήματος
        backButton.addActionListener(e -> {
            frame.dispose(); // Κλείσιμο τρέχοντος παραθύρου
            new gui.StartPage(); //Επιστρρογή στην αρχική σελίδα
        });
        frame.setVisible(true); // Εμφάνιση του παραθύρου στον χρήστη
    }

    /**
     * Ενημερώνει τα δεδομένα του πίνακα από τη λίστα του Manager.
     */
    private void loadEmployees() {
        tableModel.setRowCount(0); // Καθαρισμός γραμμών
        List<Employee> all = empManager.getAll(); // Παίρνουμε την λίστα των υπαλλήλων μεσω του Manager
        for(Employee emp : all) {
            // Προσθέτω κάθε υπαλλήλο ως νέα γραμμή στον πίνακα
            tableModel.addRow(new Object[]{
                    emp.getName(), emp.getSurname(), emp.getUsername(), emp.getEmail()
            });
        }
    }

    /**
     * Διάλογος για την εγγραφή ενός νέου υπαλλήλου στο σύστημα.
     */
    private void addEmployeeDialog() {
        JDialog dialog = new JDialog(frame, "Εγγραφή Νέου Χρήστη", true);
        dialog.setLayout(new GridBagLayout()); // Χρήση πλέγματος για τη στοίχιση της φόρμας
        dialog.setSize(500, 500);
        dialog.setLocationRelativeTo(frame);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL; // Δυνατότητα επέκτασης στοιχείων οριζόντια

        // Πεδία εισαγωγής
        JTextField nameField = new JTextField(15);
        JTextField surnameField = new JTextField(15);
        JTextField usernameField = new JTextField(15);
        JTextField emailField = new JTextField(15);
        // Χρήση JPasswordField για την απόκρυψη του κωδικού κατά την πληκτρολόγηση
        JPasswordField passwordField = new JPasswordField(15);
        //Δημιουργεία Label
        JLabel nameLabel = new JLabel("Όνομα:");
        JLabel surnameLabel = new JLabel("Επώνυμο:");
        JLabel usernameLabel = new JLabel("Username:");
        JLabel emailLabel = new JLabel("Email:");
        JLabel passwordLabel = new JLabel("Κωδικός:");

        // Error Labels για ανατροφοδότηση στον χρήστη
        Color errorColor = new Color(200, 0, 0); // Κάνω το χρώμα του κόκκινο
        JLabel nameErrorLabel = new JLabel(" ");
        nameErrorLabel.setForeground(errorColor);
        JLabel surnameErrorLabel = new JLabel(" ");
        surnameErrorLabel.setForeground(errorColor);
        JLabel usernameErrorLabel = new JLabel(" ");
        usernameErrorLabel.setForeground(errorColor);
        JLabel emailErrorLabel = new JLabel(" ");
        emailErrorLabel.setForeground(errorColor);
        JLabel passwordErrorLabel = new JLabel(" ");
        passwordErrorLabel.setForeground(errorColor);
        JLabel generalErrorLabel = new JLabel(" ");
        generalErrorLabel.setForeground(errorColor);

        // Τοποθέτηση Στοιχείων στο Layout
        int y = 0;
        gbc.gridx = 0; gbc.gridy = y; dialog.add(nameLabel, gbc);
        gbc.gridx = 1; gbc.gridy = y++; dialog.add(nameField, gbc);
        gbc.gridx = 1; gbc.gridy = y++; dialog.add(nameErrorLabel, gbc);

        gbc.gridx = 0; gbc.gridy = y; dialog.add(surnameLabel, gbc);
        gbc.gridx = 1; gbc.gridy = y++; dialog.add(surnameField, gbc);
        gbc.gridx = 1; gbc.gridy = y++; dialog.add(surnameErrorLabel, gbc);

        gbc.gridx = 0; gbc.gridy = y; dialog.add(usernameLabel, gbc);
        gbc.gridx = 1; gbc.gridy = y++; dialog.add(usernameField, gbc);
        gbc.gridx = 1; gbc.gridy = y++; dialog.add(usernameErrorLabel, gbc);

        gbc.gridx = 0; gbc.gridy = y; dialog.add(emailLabel, gbc);
        gbc.gridx = 1; gbc.gridy = y++; dialog.add(emailField, gbc);
        gbc.gridx = 1; gbc.gridy = y++; dialog.add(emailErrorLabel, gbc);

        gbc.gridx = 0; gbc.gridy = y; dialog.add(passwordLabel, gbc);
        gbc.gridx = 1; gbc.gridy = y++; dialog.add(passwordField, gbc);
        gbc.gridx = 1; gbc.gridy = y++; dialog.add(passwordErrorLabel, gbc);

        //Δημιουργεία κουμπιών Διαλόγου
        JButton okButton = new JButton("OK");
        JButton cancelButton = new JButton("Άκυρο");

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        // Προσθήκη κουμπιών διαλόγου
        buttonPanel.add(cancelButton);
        buttonPanel.add(okButton);

        gbc.gridx = 0; gbc.gridy = y; gbc.gridwidth = 2; dialog.add(generalErrorLabel, gbc);
        gbc.gridy++;
        gbc.gridx = 0; gbc.gridy = y + 1; gbc.gridwidth = 2; dialog.add(buttonPanel, gbc);

        // Κλείσιμο διαλόγου
        cancelButton.addActionListener(e -> dialog.dispose());

        // Επεξεργασία δεδομένων κατά το πάτημα του OK
        okButton.addActionListener(e -> {
            // Επαναφορά μηνυμάτων σφάλματος
            nameErrorLabel.setText(" ");
            surnameErrorLabel.setText(" ");
            usernameErrorLabel.setText(" ");
            emailErrorLabel.setText(" ");
            passwordErrorLabel.setText(" ");
            generalErrorLabel.setText(" ");

            boolean isValid = true;

            // Έλεγχος Πεδίων
            String name = nameField.getText().trim();
            //Ελεγχος αν υπάρχει το όνομα
            if (name.isEmpty()) {
                isValid = false; nameErrorLabel.setText("Το όνομα είναι υποχρεωτικό.");
            } else if (name.length() > 50) {
                isValid = false; nameErrorLabel.setText("Το όνομα πρέπει να έχει έως 50 χαρακτήρες.");
            }

            String surname = surnameField.getText().trim();
            //Ελεγχος αν υπάρχει το επίθετο
            if (surname.isEmpty()) {
                isValid = false; surnameErrorLabel.setText("Το επώνυμο είναι υποχρεωτικό.");
            } else if (surname.length() > 50) {
                isValid = false; surnameErrorLabel.setText("Το επώνυμο πρέπει να έχει έως 50 χαρακτήρες.");
            }

            String username = usernameField.getText().trim();
            //Ελεγχος αν υπάρχει το username
            if (username.isEmpty()) {
                isValid = false; usernameErrorLabel.setText("Το username είναι υποχρεωτικό.");
            } else if (username.length() > 30) {
                isValid = false; usernameErrorLabel.setText("Το username πρέπει να έχει έως 30 χαρακτήρες.");
            }

            String email = emailField.getText().trim();
            //Ελεγχος αν υπάρχει το email
            if (email.isEmpty()) {
                isValid = false; emailErrorLabel.setText("Το email είναι υποχρεωτικό.");
            } else if (email.length() > 50) {
                isValid = false; emailErrorLabel.setText("Το email πρέπει να έχει έως 50 χαρακτήρες.");
            }

            // Μετατροπή char[] σε String για τον κωδικό
            String password = new String(passwordField.getPassword());
            //Ελεγχος αν υπάρχει o κωδικός
            if (password.isEmpty()) {
                isValid = false; passwordErrorLabel.setText("Ο κωδικός είναι υποχρεωτικός.");
            } else if (password.length() > 50) {
                isValid = false; passwordErrorLabel.setText("Ο κωδικός πρέπει να έχει έως 50 χαρακτήρες.");
            }

            // Αν όλα τα στοιχεία είναι έγκυρα, κάνω εγγραφής
            if (isValid) {
                try {
                    Employee newEmp = new Employee(name, surname, username, email, password);
                    empManager.addEmployee(newEmp); // Αποθήκευση υπαλλήλου
                    loadEmployees(); // Ανανέωση πίνακα στο κύριο παράθυρο
                    dialog.dispose(); //Κλείσιμο παραθύρου
                } catch (IllegalArgumentException ex) {
                    generalErrorLabel.setText(ex.getMessage()); // Σφάλμα πχ το username υπάρχει ήδη
                }
            }
        });
        dialog.setVisible(true);
    }

    /**
     * Διαγράφει τον επιλεγμένο υπάλληλο αφού ζητήσει επιβεβαίωση.
     */
    private void deleteSelectedEmployee() {
        // Εύρεση της επιλεγμένης γραμμής από τον πίνακα
        int row = table.getSelectedRow();

        if (row != -1) { // Αν row == -1 σημαίνει ότι δεν έχει επιλεγεί τίποτα
            // // Παίρνουμε το username από τη στήλη 2
            String username = (String) tableModel.getValueAt(row, 2);

            // Εμφάνιση παραθύρου επιβεβαίωσης
            int confirm = JOptionPane.showConfirmDialog(frame,
                    "Διαγραφή του χρήστη " + username + ";",
                    "Επιβεβαίωση",
                    JOptionPane.YES_NO_OPTION);

            if (confirm == JOptionPane.YES_OPTION) {
                // Κλήση της μεθόδου διαγραφής μέσω του Manager
                empManager.deleteByUsername(username);
                loadEmployees(); // Ανανέωση πίνακα μετά τη διαγραφή
            }
        } else {
            // Αν δεν υπάρχει επιλογή γραμμής, ενημερώνω τον χρήστη
            JOptionPane.showMessageDialog(frame, "Παρακαλώ επιλέξτε έναν χρήστη από τον πίνακα.");
        }
    }
}