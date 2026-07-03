package gui;

import api.*;
import java.awt.*;
import java.awt.event.FocusEvent;
import java.awt.event.FocusListener;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

/**
 * Διαχειρίζεται το GUI για τις ενοικιάσεις αυτοκινήτων.
 * Συνδυάζει δεδομένα από CarManager, CustomerManager και EmployeeManager.
 * @author Μαρία Κουτσμανή, Παναγιώτα Πανώρα
 */
public class MenuRental {

    // Στοιχεία GUI
    private JFrame frame; // Το παράθυρο της εφαρμογής
    private JTable table; // Ο πίνακας εμφάνισης δεδομένων
    private DefaultTableModel tableModel; // Το μοντέλο που κρατάει τα δεδομένα του πίνακα

    // Διαχειριστές Δεδομένων,χρησιμοποιούμε managers των κλάσεων για να έχουμε πρόσβαση στα δεδομένα
    private CarManager carManager;
    private CustomerManager customerManager;
    private EmployeeManager employeeManager;
    private RentalManager rentalManager;

    /**
     * Constructor της κλάσης.
     * Δέχεται τους ήδη υπάρχοντες managers για να διασφαλιστεί η συνοχή των δεδομένων.
     */
    public MenuRental(CarManager carMgr, CustomerManager custMgr, EmployeeManager empMgr, RentalManager rentMgr) {
        this.carManager = carMgr;
        this.customerManager = custMgr;
        this.employeeManager = empMgr;
        this.rentalManager = rentMgr;
    }

    /**
     * Κατασκευάζει το κεντρικό παράθυρο ενοικιάσεων.
     */
    public void showMenu() {
        frame = new JFrame("Διαχείριση Ενοικιάσεων"); // Δημιουργία παραθύρου με τίτλο
        frame.setSize(1100, 500); // Μεγαλύτερο πλάτος για να χωράνε οι ημερομηνίες
        frame.setLocationRelativeTo(null); // Κεντράρισμα παραθύρου
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE); // Κλείσιμο του παραθύρου

        // Ορισμός στηλών πίνακα
        String[] columns = {"ID Ενοικίασης", "ID Αυτοκινήτου", "ΑΦΜ Πελάτη", "Ημ/νία Έναρξης", "Ημ/νία Λήξης", "Υπάλληλος", "Κατάσταση"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; //Απενεργοποίηση επεξεργασίας των κελιών απευθείας στον πίνακα, για να μην μπορεί ο χρήστης να αλλάξει τα κελιά
            }
        };
        table = new JTable(tableModel);
        loadRentals(); // Γεμίζουμε τον πίνακα με τα δεδομένα
        // Προσθήκη scrollbar στον πίνακα και τοποθέτηση στο κέντροο
        JScrollPane scrollPane = new JScrollPane(table);
        frame.add(scrollPane, BorderLayout.CENTER);

        // Δημιουργία Κουμπιών
        JPanel panel = new JPanel();
        JButton backButton = new JButton("Αρχική Σελίδα");
        JButton addButton = new JButton("Νέα Ενοικίαση");
        JButton returnButton = new JButton("Επιστροφή Αυτοκινήτου");
        JButton searchCustomerButton = new JButton("Αναζήτηση ανά Πελάτη");
        JButton searchCarButton = new JButton("Αναζήτηση ανά Αυτοκίνητο");
        // Προσθήκη των κουμπιών στο πάνελ
        panel.add(backButton);
        panel.add(addButton);
        panel.add(returnButton);
        panel.add(searchCustomerButton);
        panel.add(searchCarButton);
        frame.add(panel, BorderLayout.SOUTH); // Τοποθέτηση του πάνελ στο κάτω μέρος του παραθύρου

        // Λειτουργικότητα Κουμπιών
        addButton.addActionListener(e -> addRentalDialog()); // Άνοιγμα διαλόγου για δημιουργεία νεας ενοικίασης
        returnButton.addActionListener(e -> returnCarDialog()); // Άνοιγμα διαλόγου επιστροφή αυτοκινήτου
        searchCustomerButton.addActionListener(e -> searchByCustomerDialog()); // Άνοιγμα διαλόγου για αναζήτηση ενοικίασης με βάση τον πελάτη
        searchCarButton.addActionListener(e -> searchByCarDialog()); // Άνοιγμα διαλόγου για αναζήτηση ενοικίασης με βάση το αυτοκίνητο
        // Κλείσιμο παραθύρου και επιστροφή στην αρχική σελίδα
        backButton.addActionListener(e -> {
            frame.dispose();
            new gui.StartPage();
        });
        frame.setVisible(true);// Εμφάνιση του παραθύρου στον χρήστη
    }

    /**
     * Μεταφέρει τη λίστα ενοικιάσεων από τον Manager στο GUI.
     */
    private void loadRentals() {
        tableModel.setRowCount(0); // Καθαρισμός γραμμών
        List<Rental> allRentals = rentalManager.getAll(); // Παίρνουμε την λίστα των υπαλλήλων μεσω του Manager
        for (Rental r : allRentals) {
            // Προσθέτω κάθε υπαλλήλο ως νέα γραμμή στον πίνακα
            tableModel.addRow(new Object[]{
                    r.getRentalId(),
                    r.getCar().getId(),
                    r.getCustomer().getAfm(),
                    r.getStartDate(),
                    r.getFinishDate(),
                    r.getEmployee().getUsername(),
                    r.getStatus().toString()
            });
        }
    }

    /**
     * Διάλογος για τη δημιουργία νέας ενοικίασης.
     * Περιλαμβάνει σύνθετο έλεγχο ημερομηνιών και διαθεσιμότητας.
     */
    private void addRentalDialog() {
        JDialog dialog = new JDialog(frame, "Προσθήκη Νέας Ενοικίασης", true);
        dialog.setLayout(new GridBagLayout());
        dialog.setSize(500, 500);
        dialog.setLocationRelativeTo(frame);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;  // Δυνατότητα επέκτασης στοιχείων οριζόντια

        // Πεδία εισαγωγής
        JTextField carIdField = new JTextField(15);
        JTextField customerAfmField = new JTextField(15);
        // Popup Menus για την αυτόματη συμπλήρωση
        JPopupMenu carPopup = new JPopupMenu();
        JPopupMenu customerPopup = new JPopupMenu();
        carPopup.setFocusable(false);
        customerPopup.setFocusable(false);

        // Βοηθητικό κείμενο "ΗΗ-ΜΜ-ΕΕΕΕ" που εξαφανίζεται όταν κάνεις κλικ
        String datePlaceholder = "ΗΗ-ΜΜ-ΕΕΕΕ";
        JTextField startDateField = new JTextField(datePlaceholder, 15);
        JTextField endDateField = new JTextField(datePlaceholder, 15);
        addPlaceholderFunctionality(startDateField, datePlaceholder);
        addPlaceholderFunctionality(endDateField, datePlaceholder);
        //Δημιουργεία Label
        JLabel carIdLabel = new JLabel("ID Αυτοκινήτου:");
        JLabel customerAfmLabel = new JLabel("ΑΦΜ Πελάτη:");
        JLabel startDateLabel = new JLabel("Ημ/νία Έναρξης:");
        JLabel endDateLabel = new JLabel("Ημ/νία Λήξης:");
        // Error Labels για ανατροφοδότηση στον χρήστη
        Color errorColor = new Color(200, 0, 0);
        JLabel carIdErrorLabel = new JLabel(" "); carIdErrorLabel.setForeground(errorColor);
        JLabel customerErrorLabel = new JLabel(" "); customerErrorLabel.setForeground(errorColor);
        JLabel startDateErrorLabel = new JLabel(" "); startDateErrorLabel.setForeground(errorColor);
        JLabel endDateErrorLabel = new JLabel(" "); endDateErrorLabel.setForeground(errorColor);
        JLabel generalErrorLabel = new JLabel(" "); generalErrorLabel.setForeground(errorColor);
        // Ενεργοποίηση αυτόματων προτάσεων καθώς πληκτρολογεί ο χρήστης
        addSuggestionFunctionality(carIdField, carPopup, this::getCarSuggestions);
        addSuggestionFunctionality(customerAfmField, customerPopup, this::getCustomerSuggestions);

        // Τοποθέτηση Στοιχείων στο Layout
        int y = 0;
        gbc.gridx = 0; gbc.gridy = y; dialog.add(carIdLabel, gbc);
        gbc.gridx = 1; gbc.gridy = y++; dialog.add(carIdField, gbc);
        gbc.gridx = 1; gbc.gridy = y++; dialog.add(carIdErrorLabel, gbc);

        gbc.gridx = 0; gbc.gridy = y; dialog.add(customerAfmLabel, gbc);
        gbc.gridx = 1; gbc.gridy = y++; dialog.add(customerAfmField, gbc);
        gbc.gridx = 1; gbc.gridy = y++; dialog.add(customerErrorLabel, gbc);

        gbc.gridx = 0; gbc.gridy = y; dialog.add(startDateLabel, gbc);
        gbc.gridx = 1; gbc.gridy = y++; dialog.add(startDateField, gbc);
        gbc.gridx = 1; gbc.gridy = y++; dialog.add(startDateErrorLabel, gbc);

        gbc.gridx = 0; gbc.gridy = y; dialog.add(endDateLabel, gbc);
        gbc.gridx = 1; gbc.gridy = y++; dialog.add(endDateField, gbc);
        gbc.gridx = 1; gbc.gridy = y++; dialog.add(endDateErrorLabel, gbc);

        // Δημιουργεία κουμπιών Διαλόγου
        JButton okButton = new JButton("OK");
        JButton cancelButton = new JButton("Άκυρο");
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        //Προσθήκη κουμπιων διαλόγου
        buttonPanel.add(cancelButton);
        buttonPanel.add(okButton);

        gbc.gridx = 0; gbc.gridy = y; gbc.gridwidth = 2; dialog.add(generalErrorLabel, gbc);
        gbc.gridy++;
        gbc.gridx = 0; gbc.gridy = y + 1; gbc.gridwidth = 2; dialog.add(buttonPanel, gbc);

        cancelButton.addActionListener(e -> dialog.dispose());

        // Επεξεργασία δεδομένων κατά το πάτημα του OK
        okButton.addActionListener(e -> {
            // Επαναφορά μηνυμάτων σφάλματος
            carIdErrorLabel.setText(" ");
            customerErrorLabel.setText(" ");
            startDateErrorLabel.setText(" ");
            endDateErrorLabel.setText(" ");
            generalErrorLabel.setText(" ");
            boolean isValid = true;

            // Έλεγχος ID Αυτοκινήτου
            int carId = -1;
            String carIdText = carIdField.getText().trim();
            if (carIdText.isEmpty()) {
                carIdErrorLabel.setText("Το ID αυτοκινήτου είναι υποχρεωτικό.");
                isValid = false;
            } else if (!carIdText.matches("\\d+")) {
                carIdErrorLabel.setText("Το ID αυτοκινήτου πρέπει να είναι αριθμός.");
                isValid = false;
            } else if (carIdText.length() > 10) {
                carIdErrorLabel.setText("Το ID αυτοκινήτου πρέπει να έχει έως 10 ψηφία.");
                isValid = false;
            } else {
                try {
                    carId = Integer.parseInt(carIdText);
                } catch (NumberFormatException ex) {
                    carIdErrorLabel.setText("Το ID αυτοκινήτου δεν είναι έγκυρος αριθμός.");
                    isValid = false;
                }
            }

            // Έλεγχος ΑΦΜ Πελάτη
            int customerAfm = -1;
            String customerAfmText = customerAfmField.getText().trim();
            if (customerAfmText.isEmpty()) {
                customerErrorLabel.setText("Το ΑΦΜ πελάτη είναι υποχρεωτικό.");
                isValid = false;
            } else if (!customerAfmText.matches("\\d+")) {
                customerErrorLabel.setText("Το ΑΦΜ πελάτη πρέπει να είναι αριθμός.");
                isValid = false;
            } else if (customerAfmText.length() != 9) {
                customerErrorLabel.setText("Το ΑΦΜ πελάτη πρέπει να έχει 9 ψηφία.");
                isValid = false;
            } else {
                try {
                    customerAfm = Integer.parseInt(customerAfmText);
                } catch (NumberFormatException ex) {
                    customerErrorLabel.setText("Το ΑΦΜ πελάτη δεν είναι έγκυρος αριθμός.");
                    isValid = false;
                }
            }

            // Έλεγχος Ημερομηνιών
            String startDateStr = startDateField.getText().trim();
            String endDateStr = endDateField.getText().trim();
            LocalDate startDate = null;
            LocalDate endDate = null;
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("d-M-yyyy");

            // Έναρξη
            if (startDateStr.isEmpty() || startDateStr.equals(datePlaceholder)) {
                startDateErrorLabel.setText("Η ημερομηνία έναρξης είναι υποχρεωτική.");
                isValid = false;
            } else {
                try {
                    startDate = LocalDate.parse(startDateStr, formatter);
                } catch (java.time.format.DateTimeParseException ex) {
                    startDateErrorLabel.setText("Λάθος μορφή ημερομηνίας (ΗΗ-ΜΜ-ΕΕΕΕ).");
                    isValid = false;
                }
            }

            // Λήξη
            if (endDateStr.isEmpty() || endDateStr.equals(datePlaceholder)) {
                endDateErrorLabel.setText("Η ημερομηνία λήξης είναι υποχρεωτική.");
                isValid = false;
            } else {
                try {
                    endDate = LocalDate.parse(endDateStr, formatter);
                } catch (java.time.format.DateTimeParseException ex) {
                    endDateErrorLabel.setText("Λάθος μορφή ημερομηνίας (ΗΗ-ΜΜ-ΕΕΕΕ).");
                    isValid = false;
                }
            }
            // Λογικοί έλεγχοι ημερομηνιών
            if (startDate != null && endDate != null) {
                if (endDate.isBefore(startDate)) {
                    endDateErrorLabel.setText("Η ημ/νία λήξης δεν μπορεί να είναι πριν την έναρξη.");
                    isValid = false;
                }
                if (startDate.isBefore(LocalDate.now())) {
                    startDateErrorLabel.setText("Η ημ/νία έναρξης δεν μπορεί να είναι στο παρελθόν.");
                    isValid = false;
                }
            }
            //Έλεγχος Διαθεσιμότητας
            if (isValid) {
                try {
                    Car car = carManager.getById(carId);
                    if (car == null) {
                        carIdErrorLabel.setText("Δεν βρέθηκε αυτοκίνητο με αυτό το ID.");
                        isValid = false;
                    } else if (car.getStatus() != CarStatus.AVAILABLE) {
                        carIdErrorLabel.setText("Το αυτοκίνητο δεν είναι διαθέσιμο.");
                        isValid = false;
                    }
                    Customer customer = customerManager.getById(customerAfm);
                    if (customer == null) {
                        customerErrorLabel.setText("Δεν βρέθηκε πελάτης με αυτό το ΑΦΜ.");
                        isValid = false;
                    }
                    // Λήψη συνδεδεμένου υπαλλήλου από το UserSession,ο οποίος κάνει την εγγραφή
                    Employee employee = UserSession.getInstance().getCurrentUser();
                    if (employee == null) {
                        generalErrorLabel.setText("Δεν υπάρχει συνδεδεμένος χρήστης. Παρακαλώ συνδεθείτε.");
                        isValid = false;
                    }

                    // Οριστική καταχώρηση ενοικίασης, αν όλα τα δεδομένα είναι σωστά
                    if (isValid) {
                        rentalManager.rentCar(car, customer, startDateStr, endDateStr, employee);
                        loadRentals();
                        JOptionPane.showMessageDialog(frame, "Η ενοικίαση προστέθηκε με επιτυχία.");
                        dialog.dispose();
                    }
                } catch (Exception ex) {
                    generalErrorLabel.setText("Προέκυψε ένα μη αναμενόμενο σφάλμα: " + ex.getMessage());
                }
            }
            if (!isValid && generalErrorLabel.getText().trim().isEmpty()) {
                generalErrorLabel.setText("Παρακαλώ διορθώστε τα επισημασμένα σφάλματα.");
            }
        });
        dialog.setVisible(true);
    }

    /**
     * Διαδικασία επιστροφής ενός αυτοκινήτου.
     * Αλλάζει την κατάσταση της ενοικίασης σε OLD και του αυτοκινήτου σε AVAILABLE.
     */
    private void returnCarDialog() {
        int selectedRow = table.getSelectedRow(); // Παίρνουμε την επιλεγμένη γραμμή από τον πίνακα
        // Ελεγχος αν εχει επιλεγει κάποια γραμμή
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(frame, "Παρακαλώ επιλέξτε μια ενοικίαση από τον πίνακα.", "Προσοχή", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int rentalId = (int) tableModel.getValueAt(selectedRow, 0);
        Rental rental = rentalManager.getById(rentalId);
        if (rental == null) {
            JOptionPane.showMessageDialog(frame, "Η ενοικίαση δεν βρέθηκε.", "Σφάλμα", JOptionPane.ERROR_MESSAGE);
            return;
        }
        // Έλεγχος αν έχει ήδη ολοκληρωθεί
        if (rental.getStatus() == RentalStatus.OLD) {
            JOptionPane.showMessageDialog(frame, "Αυτή η ενοικίαση έχει ήδη ολοκληρωθεί.", "Προσοχή", JOptionPane.WARNING_MESSAGE);
            return;
        }
        // Διάλογος για τον ορισμό πραγματικής ημερομηνίας επιστροφής
        JDialog returnDateDialog = new JDialog(frame, "Ορισμός Ημερομηνίας Επιστροφής", true);
        returnDateDialog.setLayout(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JTextField returnDateField = new JTextField(rental.getFinishDate(), 15);
        JLabel dateErrorLabel = new JLabel(" ");
        dateErrorLabel.setForeground(new Color(200, 0, 0));

        gbc.gridx = 0; gbc.gridy = 0; returnDateDialog.add(new JLabel("Ημερομηνία Επιστροφής (ΗΗ-ΜΜ-ΕΕΕΕ):"), gbc);
        gbc.gridx = 1; gbc.gridy = 0; returnDateDialog.add(returnDateField, gbc);
        gbc.gridx = 1; gbc.gridy = 1; returnDateDialog.add(dateErrorLabel, gbc);

        JButton okButton = new JButton("OK");
        JButton cancelButton = new JButton("Άκυρο");

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.add(cancelButton);
        buttonPanel.add(okButton);

        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 2; returnDateDialog.add(buttonPanel, gbc);
        cancelButton.addActionListener(e -> returnDateDialog.dispose());
        okButton.addActionListener(e -> {
            dateErrorLabel.setText(" ");
            String newFinishDateStr = returnDateField.getText().trim();

            //Έλεγχος αν η ημερομηνία έχει τη μορφή 1-2 ψηφία, παύλα, 1-2 ψηφία, παύλα, 4 ψηφία
            if (!newFinishDateStr.matches("^\\d{1,2}-\\d{1,2}-\\d{4}$")) {
                dateErrorLabel.setText("Λάθος μορφή ημερομηνίας. Χρησιμοποιήστε ΗΗ-ΜΜ-ΕΕΕΕ.");
                return;
            }
            try {
                // Κλήση της μεθόδου ολοκλήρωσης από τον Manager
                rentalManager.returnCar(rentalId, newFinishDateStr);
                JOptionPane.showMessageDialog(frame, "Το αυτοκίνητο επιστράφηκε με επιτυχία.\nΗ κατάστασή του είναι πλέον 'Διαθέσιμο'.");
                loadRentals(); // Ανανέωση πίνακα
                returnDateDialog.dispose();
            } catch (Exception ex) {
                dateErrorLabel.setText("Σφάλμα: " + ex.getMessage());
            }
        });
        returnDateDialog.pack();
        returnDateDialog.setLocationRelativeTo(frame);
        returnDateDialog.setVisible(true);
    }

    /**
     *  Αναζήτηση των ενοικιάσεων βάσει του ΑΦΜ του πελάτη.
     */
    private void searchByCustomerDialog() {
        String afmStr = JOptionPane.showInputDialog(frame, "Εισάγετε το ΑΦΜ του πελάτη:");
        if (afmStr != null && !afmStr.isEmpty()) {
            if (afmStr.length() != 9) {
                JOptionPane.showMessageDialog(frame, "Σφάλμα: Το ΑΦΜ πρέπει να έχει 9 ψηφία.");
                return;
            }
            try {
                int afm = Integer.parseInt(afmStr);
                List<Rental> results = rentalManager.getRentalsByCustomer(afm);
                updateTable(results); // Βοηθητική ανανέωση πίνακα
                JOptionPane.showMessageDialog(frame, "Βρέθηκαν " + results.size() + " ενοικιάσεις.");
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(frame, "Σφάλμα: Το ΑΦΜ πρέπει να είναι αριθμός.");
            }
        }
    }

    /**
     *  Αναζήτηση των ενοικιάσεων βάσει του ID του αυτοκινήτου.
     */
    private void searchByCarDialog() {
        String carIdStr = JOptionPane.showInputDialog(frame, "Εισάγετε το ID του αυτοκινήτου:");
        if (carIdStr != null && !carIdStr.isEmpty()) {
            if (carIdStr.length() > 10) {
                JOptionPane.showMessageDialog(frame, "Σφάλμα: Το ID πρέπει να έχει έως 10 ψηφία.");
                return;
            }
            try {
                int carId = Integer.parseInt(carIdStr);
                List<Rental> results = rentalManager.getRentalsByCar(carId);
                updateTable(results);
                JOptionPane.showMessageDialog(frame, "Βρέθηκαν " + results.size() + " ενοικιάσεις.");
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(frame, "Σφάλμα: Το ID πρέπει να είναι αριθμός.");
            }
        }
    }

    /**
     * Βοηθητική μέθοδος για την προβολή λίστας ενοικιάσεων στον πίνακα.
     */
    private void updateTable(List<Rental> list) {
        tableModel.setRowCount(0);
        for (Rental r : list) {
            tableModel.addRow(new Object[]{
                    r.getRentalId(), r.getCar().getId(), r.getCustomer().getAfm(),
                    r.getStartDate(), r.getFinishDate(), r.getEmployee().getUsername(), r.getStatus().toString()
            });
        }
    }

    /**
     * Προσθέτει τη λειτουργία αυτόματων προτάσεων σε ένα πεδίο.
     * Χρησιμοποιεί DocumentListener για να παρακολουθεί την πληκτρολόγηση σε πραγματικό χρόνο.
     */
    private <T> void addSuggestionFunctionality(
            JTextField textField,
            JPopupMenu popup,
            java.util.function.Function<String, java.util.List<T>> suggestionProvider
    ) {
        textField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {

            private void updateSuggestions() {
                // Αν είναι placeholder (γκρι χρώμα), μην δείχνεις προτάσεις
                if (textField.getForeground().equals(Color.GRAY)) {
                    popup.setVisible(false);
                    return;
                }
                String input = textField.getText().trim();
                if (input.isEmpty()) {
                    popup.setVisible(false);
                    return;
                }
                popup.removeAll();
                java.util.List<T> suggestions = suggestionProvider.apply(input);
                if (suggestions.isEmpty()) {
                    popup.setVisible(false);
                    return;
                }
                // Δημιουργία μενού με τις προτάσεις
                for (T suggestion : suggestions) {
                    JMenuItem item = new JMenuItem(suggestion.toString());
                    item.addActionListener(e -> {
                        if (suggestion instanceof Car) {
                            textField.setText(String.valueOf(((Car) suggestion).getId()));
                        } else if (suggestion instanceof Customer) {
                            textField.setText(String.valueOf(((Customer) suggestion).getAfm()));
                        }
                        popup.setVisible(false);
                    });
                    popup.add(item);
                }
                // Εμφάνιση του popup ακριβώς κάτω από το πεδίο κειμένου
                popup.setVisible(false);
                popup.show(textField, 0, textField.getHeight());
                textField.requestFocusInWindow();
            }

            @Override public void insertUpdate(javax.swing.event.DocumentEvent e) { updateSuggestions(); }
            @Override public void removeUpdate(javax.swing.event.DocumentEvent e) { updateSuggestions(); }
            @Override public void changedUpdate(javax.swing.event.DocumentEvent e) { updateSuggestions(); }
        });
    }

    /**
     * Επιστρέφει αυτοκίνητα των οποίων το ID ξεκινάει με την είσοδο του χρήστη.
     */
    private java.util.List<Car> getCarSuggestions(String input) {
        java.util.List<Car> result = new java.util.ArrayList<>();
        for (Car car : carManager.getAllCars()) {
            if (String.valueOf(car.getId()).startsWith(input)) {
                result.add(car);
            }
        }
        return result;
    }

    /**
     * Επιστρέφει πελάτες των οποίων το ΑΦΜ ξεκινάει με την είσοδο του χρήστη.
     */
    private java.util.List<Customer> getCustomerSuggestions(String input) {
        java.util.List<Customer> result = new java.util.ArrayList<>();
        try {
            for (Customer customer : customerManager.getAll()) {
                if (String.valueOf(customer.getAfm()).startsWith(input)) {
                    result.add(customer);
                }
            }
        } catch (Exception ignored) {}
        return result;
    }

    /**
     * Διαχειρίζεται το κείμενο οδηγιών μέσα στα πεδία
     */
    private void addPlaceholderFunctionality(JTextField textField, String placeholder) {
        textField.setForeground(Color.GRAY);
        textField.setText(placeholder);
        textField.addFocusListener(new FocusListener() {
            @Override
            public void focusGained(FocusEvent e) {
                // Καθαρισμός όταν ο χρήστης κάνει κλικ στο πεδίο
                if (textField.getText().equals(placeholder)) {
                    textField.setText("");
                    textField.setForeground(Color.BLACK);
                }
            }
            @Override
            public void focusLost(FocusEvent e) {
                // Επαναφορά placeholder αν το πεδίο έμεινε άδειο
                if (textField.getText().isEmpty()) {
                    textField.setForeground(Color.GRAY);
                    textField.setText(placeholder);
                }
            }
        });
    }
}