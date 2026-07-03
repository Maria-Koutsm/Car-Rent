package gui;

import api.Car;
import api.CarManager;
import api.CarStatus;
import java.awt.*;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

/**
 * Η κλάση MenuCar διαχειρίζεται το κύριο γραφικό περιβάλλον (GUI) για τα αυτοκίνητα.
 * Περιλαμβάνει τον κεντρικό πίνακα προβολής και τις λειτουργίες Προσθήκης, Ενημέρωσης και Αναζήτησης.
 * @author Παναγιώτα Πανώρα
 */
public class MenuCar {

    private JFrame frame;   // Το κύριο παράθυρο της εφαρμογής
    private JTable table;   // Ο πίνακας όπου εμφανίζονται τα αυτοκίνητα
    private DefaultTableModel tableModel;   // Το μοντέλο δεδομένων του πίνακα
    private CarManager carManager = CarManager.getInstance(); // Η κλάση που χειρίζεται τη λογική των δεδομένων
    /**
     * Κατασκευάζει και εμφανίζει το κεντρικό μενού.
     */
    public void showMenu() {
        // Φορτώνει τα υπάρχοντα δεδομένα από τo αρχείο μέσω του manager
        carManager.load();
        // Ρυθμίσεις παραθύρου (Τίτλος, Μέγεθος, Θέση)
        frame = new JFrame("Διαχείριση Αυτοκινήτων");
        frame.setSize(800, 400);
        frame.setLocationRelativeTo(null); // Τοποθετεί το παράθυρο στο κέντρο της οθόνης
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE); // Κλείνει μόνο αυτό το παράθυρο, όχι όλη την εφαρμογή

        // Δημιουργία Μοντέλου Πίνακα
        // Ορίζουμε τις κεφαλίδες των στηλών και αρχικό αριθμό γραμμών 0
        tableModel = new DefaultTableModel(new String[]{"ID","Πινακίδα","Μάρκα","Τύπος","Μοντέλο","Έτος","Χρώμα","Κατάσταση"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                // Επιστρέφει false για να μην μπορεί ο χρήστης να κάνει double-click και να αλλάξει τιμές απευθείας στον πίνακα
                return false;
            }
        };
        table = new JTable(tableModel); // Σύνδεση του μοντέλου με το GUI component του πίνακα
        // Αρχική φόρτωση των δεδομένων στον πίνακα
        loadCars();
        // Τοποθέτηση του πίνακα σε JScrollPane ώστε αν τα δεδομένα είναι πολλά να εμφανίζονται μπάρες κύλισης
        JScrollPane scrollPane = new JScrollPane(table);
        frame.add(scrollPane, BorderLayout.CENTER); // Ο πίνακας καταλαμβάνει το κεντρικό μέρος του παραθύρου

        // Δημιουργία Πάνελ για τα κουμπιά ελέγχου (στο κάτω μέρος)
        JPanel panel = new JPanel();
        JButton backButton = new JButton("Αρχική Σελίδα");
        JButton addButton = new JButton("Προσθήκη");
        JButton updateButton = new JButton("Ενημέρωση");
        JButton searchButton = new JButton("Αναζήτηση");

        // Προσθήκη των κουμπιών στο πάνελ
        panel.add(backButton);
        panel.add(addButton);
        panel.add(updateButton);
        panel.add(searchButton);

        // Τοποθέτηση του πάνελ στο νότιο μέρος του BorderLayout
        frame.add(panel, BorderLayout.SOUTH);
        //Ανταπόκριση Κουμπιών
        // Άνοιγμα διαλόγου προσθήκης
        addButton.addActionListener(e -> addCarDialog());
        // Άνοιγμα διαλόγου ενημέρωσης
        updateButton.addActionListener(e -> updateCarDialog());
        // Άνοιγμα διαλόγου αναζήτησης
        searchButton.addActionListener(e -> searchCarDialog());

        // Επιστροφή στην προηγούμενη οθόνη
        backButton.addActionListener(e -> {
            frame.dispose(); // Καταστροφή του τρέχοντος παραθύρου
            new StartPage(); // Δημιουργία και εμφάνιση της αρχικής σελίδας
        });

        frame.setVisible(true); // Εμφάνιση παραθύρου στο χρήστη
    }

    /**
     * Καθαρίζει τον πίνακα και τον ξαναγεμίζει με την τρέχουσα λίστα αυτοκινήτων από τον CarManager.
     */
    private void loadCars() {
        tableModel.setRowCount(0); // Διαγραφή όλων των υπαρχουσών γραμμών από το GUI
        List<Car> all = carManager.getAll(); // Λήψη της λίστας από το αρχείο
        for(Car c: all) {
            // Προσθήκη κάθε αυτοκινήτου ως νέα γραμμή στον πίνακα
            tableModel.addRow(new Object[]{
                    c.getId(), c.getPlate(), c.getBrand(), c.getType(),
                    c.getModel(), c.getYear(), c.getColor(), c.getStatus()
            });
        }
    }

    /**
     * Δημιουργεί ένα αναδυόμενο παράθυρο (JDialog) για την εισαγωγή νέου αυτοκινήτου.
     */
    private void addCarDialog() {
        // modal = true: Ο χρήστης δεν μπορεί να πατήσει στο πίσω παράθυρο μέχρι να κλείσει αυτό
        JDialog dialog = new JDialog(frame, "Προσθήκη Αυτοκινήτου", true);
        dialog.setLayout(new GridBagLayout()); // Ευέλικτο layout για στοίχιση σε πλέγμα
        dialog.setSize(500, 600);
        dialog.setLocationRelativeTo(frame);

        // Ρυθμίσεις για την τοποθέτηση των στοιχείων (Labels/Fields) στο πλέγμα
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5); // Εσωτερικό περιθώριο (padding) 5 pixels
        gbc.fill = GridBagConstraints.HORIZONTAL; // Τα στοιχεία επεκτείνονται οριζόντια

        // Δημιουργία Πεδίων Εισαγωγής
        JTextField idField = new JTextField(15);
        JTextField plateField = new JTextField(15);
        JTextField brandField = new JTextField(15);
        JTextField typeField = new JTextField(15);
        JTextField modelField = new JTextField(15);
        JTextField yearField = new JTextField(15);
        JTextField colorField = new JTextField(15);

        // Dropdown menu για την κατάσταση (Διαθέσιμο, Νοικιασμένο κλπ)
        JComboBox<CarStatus> statusCombo = new JComboBox<>(CarStatus.values());
        statusCombo.setSelectedItem(CarStatus.AVAILABLE);

        // Δημιουργία Ετικετών (Labels)
        JLabel idLabel = new JLabel("ID:");
        JLabel plateLabel = new JLabel("Πινακίδα:");
        JLabel brandLabel = new JLabel("Μάρκα:");
        JLabel typeLabel = new JLabel("Τύπος:");
        JLabel modelLabel = new JLabel("Μοντέλο:");
        JLabel yearLabel = new JLabel("Έτος:");
        JLabel colorLabel = new JLabel("Χρώμα:");
        JLabel statusLabel = new JLabel("Κατάσταση:");

        //  Ετικέτες Σφαλμάτων (Error Labels)
        // Χρησιμοποιούνται για να εμφανίζουν κόκκινα μηνύματα ακριβώς κάτω από κάθε πεδίο
        Color errorColor = new Color(200, 0, 0);
        JLabel idErrorLabel = new JLabel(" "); // Αρχικά κενό space για να διατηρείται ο χώρος στο layout
        idErrorLabel.setForeground(errorColor);
        JLabel plateErrorLabel = new JLabel(" ");
        plateErrorLabel.setForeground(errorColor);
        JLabel brandErrorLabel = new JLabel(" ");
        brandErrorLabel.setForeground(errorColor);
        JLabel typeErrorLabel = new JLabel(" ");
        typeErrorLabel.setForeground(errorColor);
        JLabel modelErrorLabel = new JLabel(" ");
        modelErrorLabel.setForeground(errorColor);
        JLabel yearErrorLabel = new JLabel(" ");
        yearErrorLabel.setForeground(errorColor);
        JLabel colorErrorLabel = new JLabel(" ");
        colorErrorLabel.setForeground(errorColor);
        JLabel statusErrorLabel = new JLabel(" ");
        statusErrorLabel.setForeground(errorColor);
        JLabel generalErrorLabel = new JLabel(" ");
        generalErrorLabel.setForeground(errorColor);

        //  Τοποθέτηση Στοιχείων στο Layout (Gridx = στήλη, Gridy = γραμμή)
        int y = 0;
        // Τοποθέτηση ID
        gbc.gridx = 0; gbc.gridy = y; dialog.add(idLabel, gbc);
        gbc.gridx = 1; gbc.gridy = y++; dialog.add(idField, gbc);
        gbc.gridx = 1; gbc.gridy = y++; dialog.add(idErrorLabel, gbc);

        // Τοποθέτηση Πινακίδας
        gbc.gridx = 0; gbc.gridy = y; dialog.add(plateLabel, gbc);
        gbc.gridx = 1; gbc.gridy = y++; dialog.add(plateField, gbc);
        gbc.gridx = 1; gbc.gridy = y++; dialog.add(plateErrorLabel, gbc);

        // Τοποθέτηση Μάρκας
        gbc.gridx = 0; gbc.gridy = y; dialog.add(brandLabel, gbc);
        gbc.gridx = 1; gbc.gridy = y++; dialog.add(brandField, gbc);
        gbc.gridx = 1; gbc.gridy = y++; dialog.add(brandErrorLabel, gbc);

        // Τοποθέτηση Τύπου
        gbc.gridx = 0; gbc.gridy = y; dialog.add(typeLabel, gbc);
        gbc.gridx = 1; gbc.gridy = y++; dialog.add(typeField, gbc);
        gbc.gridx = 1; gbc.gridy = y++; dialog.add(typeErrorLabel, gbc);

        // Τοποθέτηση Μοντέλου
        gbc.gridx = 0; gbc.gridy = y; dialog.add(modelLabel, gbc);
        gbc.gridx = 1; gbc.gridy = y++; dialog.add(modelField, gbc);
        gbc.gridx = 1; gbc.gridy = y++; dialog.add(modelErrorLabel, gbc);

        // Τοποθέτηση Έτους
        gbc.gridx = 0; gbc.gridy = y; dialog.add(yearLabel, gbc);
        gbc.gridx = 1; gbc.gridy = y++; dialog.add(yearField, gbc);
        gbc.gridx = 1; gbc.gridy = y++; dialog.add(yearErrorLabel, gbc);

        // Τοποθέτηση Χρώματος
        gbc.gridx = 0; gbc.gridy = y; dialog.add(colorLabel, gbc);
        gbc.gridx = 1; gbc.gridy = y++; dialog.add(colorField, gbc);
        gbc.gridx = 1; gbc.gridy = y++; dialog.add(colorErrorLabel, gbc);

        // Τοποθέτηση Κατάστασης
        gbc.gridx = 0; gbc.gridy = y; dialog.add(statusLabel, gbc);
        gbc.gridx = 1; gbc.gridy = y++; dialog.add(statusCombo, gbc);
        gbc.gridx = 1; gbc.gridy = y++; dialog.add(statusErrorLabel, gbc);

        // Κουμπιά Διαλόγου
        JButton okButton = new JButton("OK");
        JButton cancelButton = new JButton("Άκυρο");

        // Πάνελ για οριζόντια στοίχιση των κουμπιών στο κάτω δεξιά μέρος
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.add(cancelButton);
        buttonPanel.add(okButton);

        // Προσθήκη γενικού σφάλματος και των κουμπιών στο τέλος του πλέγματος
        gbc.gridx = 0; gbc.gridy = y; gbc.gridwidth = 2; dialog.add(generalErrorLabel, gbc);
        gbc.gridy++;
        gbc.gridx = 0; gbc.gridy = y+1; gbc.gridwidth = 2; dialog.add(buttonPanel, gbc);

        // Κλείσιμο διαλόγου χωρίς ενέργεια
        cancelButton.addActionListener(e -> dialog.dispose());

        // Κεντρική λογική επικύρωσης και αποθήκευσης
        okButton.addActionListener(e -> {
            // Καθαρισμός προηγούμενων μηνυμάτων σφάλματος
            idErrorLabel.setText(" ");
            plateErrorLabel.setText(" ");
            brandErrorLabel.setText(" ");
            typeErrorLabel.setText(" ");
            modelErrorLabel.setText(" ");
            yearErrorLabel.setText(" ");
            colorErrorLabel.setText(" ");
            statusErrorLabel.setText(" ");
            generalErrorLabel.setText(" ");

            boolean isValid = true; // Flag που καθορίζει αν επιτρέπεται η αποθήκευση

            // Έλεγχος ID (πρέπει να είναι ακέραιος και θετικός)
            int id = -1;
            String idText = idField.getText().trim();
            if (idText.isEmpty()) {
                idErrorLabel.setText("Το ID είναι υποχρεωτικό.");
                isValid = false;
            } else if (!idText.matches("\\d+")) {
                idErrorLabel.setText("Το ID πρέπει να είναι αριθμός.");
                isValid = false;
            } else if (idText.length() > 10) {
                idErrorLabel.setText("Το ID πρέπει να έχει έως 10 ψηφία.");
                isValid = false;
            } else {
                try {
                    id = Integer.parseInt(idText);
                    if (id < 0) {
                        idErrorLabel.setText("Το ID δεν μπορεί να είναι αρνητικό.");
                        isValid = false;
                    }
                } catch (NumberFormatException ex) {
                    idErrorLabel.setText("Το ID δεν είναι έγκυρος αριθμός.");
                    isValid = false;
                }
            }

            // Έλεγχος Πινακίδας
            String plateText = plateField.getText().trim();
            if (plateText.isEmpty()) {
                plateErrorLabel.setText("Η πινακίδα είναι υποχρεωτική.");
                isValid = false;
            } else if (plateText.length() > 10) {
                plateErrorLabel.setText("Η πινακίδα πρέπει να έχει έως 10 χαρακτήρες.");
                isValid = false;
            }
            // Έλεγχος Μάρκας
            String brandText = brandField.getText().trim();
            if (brandText.isEmpty()) {
                brandErrorLabel.setText("Η μάρκα είναι υποχρεωτική.");
                isValid = false;
            } else if (brandText.length() > 50) {
                brandErrorLabel.setText("Η μάρκα πρέπει να έχει έως 50 χαρακτήρες.");
                isValid = false;
            }
            // Έλεγχος Τύπου
            String typeText = typeField.getText().trim();
            if (typeText.isEmpty()) {
                typeErrorLabel.setText("Ο τύπος είναι υποχρεωτικός.");
                isValid = false;
            } else if (typeText.length() > 50) {
                typeErrorLabel.setText("Ο τύπος πρέπει να έχει έως 50 χαρακτήρες.");
                isValid = false;
            }
            // Έλεγχος Μοντέλου
            String modelText = modelField.getText().trim();
            if (modelText.isEmpty()) {
                modelErrorLabel.setText("Το μοντέλο είναι υποχρεωτικό.");
                isValid = false;
            } else if (modelText.length() > 50) {
                modelErrorLabel.setText("Το μοντέλο πρέπει να έχει έως 50 χαρακτήρες.");
                isValid = false;
            }
            // Έλεγχος Έτους (πρέπει να είναι αριθμός)
            int year = -1;
            String yearText = yearField.getText().trim();
            if (yearText.isEmpty()) {
                yearErrorLabel.setText("Το έτος είναι υποχρεωτικό.");
                isValid = false;
            } else if (!yearText.matches("\\d+")) {
                yearErrorLabel.setText("Το έτος πρέπει να είναι αριθμός.");
                isValid = false;
            } else if (yearText.length() != 4) {
                yearErrorLabel.setText("Το έτος πρέπει να έχει 4 ψηφία.");
                isValid = false;
            } else {
                try {
                    year = Integer.parseInt(yearText);
                    if (year < 0) {
                        yearErrorLabel.setText("Το έτος δεν μπορεί να είναι αρνητικό.");
                        isValid = false;
                    }
                } catch (NumberFormatException ex) {
                    yearErrorLabel.setText("Το έτος δεν είναι έγκυρος αριθμός.");
                    isValid = false;
                }
            }
            // Έλεγχος Χρώματος
            String colorText = colorField.getText().trim();
            if (colorText.isEmpty()) {
                colorErrorLabel.setText("Το χρώμα είναι υποχρεωτικό.");
                isValid = false;
            } else if (colorText.length() > 30) {
                colorErrorLabel.setText("Το χρώμα πρέπει να έχει έως 30 χαρακτήρες.");
                isValid = false;
            }
            // Έλεγχος Κατάστασης (αν έχει επιλεγεί κάτι από το ComboBox)
            CarStatus status = (CarStatus) statusCombo.getSelectedItem();
            // Αν όλοι οι έλεγχοι πέρασαν, δημιουργούμε το αντικείμενο
            if (isValid) {
                try {
                    Car c = new Car(id, plateText, brandText, typeText, modelText, year, colorText, status);
                    carManager.addCar(c); // Προσπάθεια προσθήκης στη λίστα

                    loadCars(); // Ανανέωση του κεντρικού πίνακα
                    JOptionPane.showMessageDialog(frame, "Το αυτοκίνητο προστέθηκε με επιτυχία!");
                    dialog.dispose(); // Κλείσιμο του διαλόγου

                } catch (IllegalArgumentException ex) {
                    // Πιάνει σφάλματα λογικής (π.χ. αν το ID υπάρχει ήδη)
                    generalErrorLabel.setText(ex.getMessage());
                } catch (Exception ex) {
                    generalErrorLabel.setText("Άγνωστο σφάλμα: " + ex.getMessage());
                }
            }
        });

        dialog.setVisible(true);
    }

    /**
     * Δημιουργεί διάλογο για την τροποποίηση των στοιχείων ενός επιλεγμένου αυτοκινήτου.
     */
    private void updateCarDialog() {
        // Έλεγχος αν ο χρήστης έχει επιλέξει κάποια γραμμή στον πίνακα
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(frame, "Επιλέξτε ένα αυτοκίνητο από τον πίνακα.", "Προσοχή", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Ανάκτηση του ID από την πρώτη στήλη (column 0) της επιλεγμένης γραμμής
        int id = (int) tableModel.getValueAt(selectedRow, 0);
        Car oldCar = carManager.getById(id); // Εύρεση του αντικειμένου στη μνήμη

        JDialog dialog = new JDialog(frame, "Ενημέρωση Αυτοκινήτου", true);
        dialog.setLayout(new GridBagLayout());
        dialog.setSize(500, 600);
        dialog.setLocationRelativeTo(frame);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Προσυμπλήρωση των Πεδίων με τα τρέχοντα στοιχεία
        JTextField plateField = new JTextField(oldCar.getPlate(), 15);
        JTextField brandField = new JTextField(oldCar.getBrand(), 15);
        JTextField typeField = new JTextField(oldCar.getType(), 15);
        JTextField modelField = new JTextField(oldCar.getModel(), 15);
        JTextField yearField = new JTextField(String.valueOf(oldCar.getYear()), 15);
        JTextField colorField = new JTextField(oldCar.getColor(), 15);
        JComboBox<CarStatus> statusCombo = new JComboBox<>(CarStatus.values());
        statusCombo.setSelectedItem(oldCar.getStatus());

        // Το ID δεν αλλάζει, οπότε το δείχνουμε μόνο ως κείμενο
        JLabel idLabel = new JLabel("ID: " + id);
        JLabel plateLabel = new JLabel("Πινακίδα:");
        JLabel brandLabel = new JLabel("Μάρκα:");
        JLabel typeLabel = new JLabel("Τύπος:");
        JLabel modelLabel = new JLabel("Μοντέλο:");
        JLabel yearLabel = new JLabel("Έτος:");
        JLabel colorLabel = new JLabel("Χρώμα:");
        JLabel statusLabel = new JLabel("Κατάσταση:");

        // Error Labels (ίδια λογική με την Προσθήκη)
        Color errorColor = new Color(200, 0, 0);
        JLabel plateErrorLabel = new JLabel(" ");
        plateErrorLabel.setForeground(errorColor);
        JLabel brandErrorLabel = new JLabel(" ");
        brandErrorLabel.setForeground(errorColor);
        JLabel typeErrorLabel = new JLabel(" ");
        typeErrorLabel.setForeground(errorColor);
        JLabel modelErrorLabel = new JLabel(" ");
        modelErrorLabel.setForeground(errorColor);
        JLabel yearErrorLabel = new JLabel(" ");
        yearErrorLabel.setForeground(errorColor);
        JLabel colorErrorLabel = new JLabel(" ");
        colorErrorLabel.setForeground(errorColor);
        JLabel statusErrorLabel = new JLabel(" ");
        statusErrorLabel.setForeground(errorColor);
        JLabel generalErrorLabel = new JLabel(" ");
        generalErrorLabel.setForeground(errorColor);

        // Τοποθέτηση στο πλέγμα
        int y = 0;
        gbc.gridx = 0; gbc.gridy = y++; gbc.gridwidth = 2; dialog.add(idLabel, gbc);
        gbc.gridwidth = 1;

        gbc.gridx = 0; gbc.gridy = y; dialog.add(plateLabel, gbc);
        gbc.gridx = 1; gbc.gridy = y++; dialog.add(plateField, gbc);
        gbc.gridx = 1; gbc.gridy = y++; dialog.add(plateErrorLabel, gbc);

        gbc.gridx = 0; gbc.gridy = y; dialog.add(brandLabel, gbc);
        gbc.gridx = 1; gbc.gridy = y++; dialog.add(brandField, gbc);
        gbc.gridx = 1; gbc.gridy = y++; dialog.add(brandErrorLabel, gbc);

        gbc.gridx = 0; gbc.gridy = y; dialog.add(typeLabel, gbc);
        gbc.gridx = 1; gbc.gridy = y++; dialog.add(typeField, gbc);
        gbc.gridx = 1; gbc.gridy = y++; dialog.add(typeErrorLabel, gbc);

        gbc.gridx = 0; gbc.gridy = y; dialog.add(modelLabel, gbc);
        gbc.gridx = 1; gbc.gridy = y++; dialog.add(modelField, gbc);
        gbc.gridx = 1; gbc.gridy = y++; dialog.add(modelErrorLabel, gbc);

        gbc.gridx = 0; gbc.gridy = y; dialog.add(yearLabel, gbc);
        gbc.gridx = 1; gbc.gridy = y++; dialog.add(yearField, gbc);
        gbc.gridx = 1; gbc.gridy = y++; dialog.add(yearErrorLabel, gbc);

        gbc.gridx = 0; gbc.gridy = y; dialog.add(colorLabel, gbc);
        gbc.gridx = 1; gbc.gridy = y++; dialog.add(colorField, gbc);
        gbc.gridx = 1; gbc.gridy = y++; dialog.add(colorErrorLabel, gbc);

        gbc.gridx = 0; gbc.gridy = y; dialog.add(statusLabel, gbc);
        gbc.gridx = 1; gbc.gridy = y++; dialog.add(statusCombo, gbc);
        gbc.gridx = 1; gbc.gridy = y++; dialog.add(statusErrorLabel, gbc);

        JButton okButton = new JButton("OK");
        JButton cancelButton = new JButton("Άκυρο");

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.add(cancelButton);
        buttonPanel.add(okButton);

        gbc.gridx = 0; gbc.gridy = y; gbc.gridwidth = 2; dialog.add(generalErrorLabel, gbc);
        gbc.gridy++;
        gbc.gridx = 0; gbc.gridy = y + 1; gbc.gridwidth = 2; dialog.add(buttonPanel, gbc);

        cancelButton.addActionListener(e -> dialog.dispose());

        okButton.addActionListener(e -> {
            // Επαναφορά σφαλμάτων και έλεγχος - Παρόμοιο με την addCarDialog
            plateErrorLabel.setText(" ");
            brandErrorLabel.setText(" ");
            typeErrorLabel.setText(" ");
            modelErrorLabel.setText(" ");
            yearErrorLabel.setText(" ");
            colorErrorLabel.setText(" ");
            statusErrorLabel.setText(" ");
            generalErrorLabel.setText(" ");

            boolean isValid = true;

            String plateText = plateField.getText().trim();
            if (plateText.isEmpty()) { plateErrorLabel.setText("Η πινακίδα είναι υποχρεωτική."); isValid = false; }
            else if (plateText.length() > 10) { plateErrorLabel.setText("Η πινακίδα πρέπει να έχει έως 10 χαρακτήρες."); isValid = false; }

            String brandText = brandField.getText().trim();
            if (brandText.isEmpty()) { brandErrorLabel.setText("Η μάρκα είναι υποχρεωτική."); isValid = false; }
            else if (brandText.length() > 50) { brandErrorLabel.setText("Η μάρκα πρέπει να έχει έως 50 χαρακτήρες."); isValid = false; }

            String typeText = typeField.getText().trim();
            if (typeText.isEmpty()) { typeErrorLabel.setText("Ο τύπος είναι υποχρεωτικός."); isValid = false; }
            else if (typeText.length() > 50) { typeErrorLabel.setText("Ο τύπος πρέπει να έχει έως 50 χαρακτήρες."); isValid = false; }

            String modelText = modelField.getText().trim();
            if (modelText.isEmpty()) { modelErrorLabel.setText("Το μοντέλο είναι υποχρεωτικό."); isValid = false; }
            else if (modelText.length() > 50) { modelErrorLabel.setText("Το μοντέλο πρέπει να έχει έως 50 χαρακτήρες."); isValid = false; }

            int year = -1;
            String yearText = yearField.getText().trim();
            if (yearText.isEmpty()) {
                yearErrorLabel.setText("Το έτος είναι υποχρεωτικό.");
                isValid = false;
            } else if (!yearText.matches("\\d+")) {
                yearErrorLabel.setText("Το έτος πρέπει να είναι αριθμός.");
                isValid = false;
            } else if (yearText.length() != 4) {
                yearErrorLabel.setText("Το έτος πρέπει να έχει 4 ψηφία.");
                isValid = false;
            } else {
                try {
                    year = Integer.parseInt(yearText);
                    if (year < 0) {
                        yearErrorLabel.setText("Το έτος δεν μπορεί να είναι αρνητικό.");
                        isValid = false;
                    }
                } catch (NumberFormatException ex) {
                    yearErrorLabel.setText("Το έτος δεν είναι έγκυρος αριθμός.");
                    isValid = false;
                }
            }

            String colorText = colorField.getText().trim();
            if (colorText.isEmpty()) { colorErrorLabel.setText("Το χρώμα είναι υποχρεωτικό."); isValid = false; }
            else if (colorText.length() > 30) { colorErrorLabel.setText("Το χρώμα πρέπει να έχει έως 30 χαρακτήρες."); isValid = false; }

            CarStatus status = (CarStatus) statusCombo.getSelectedItem();

            if (isValid) {
                try {
                    // Δημιουργία νέου αντικειμένου με τα ίδια ID αλλά νέα στοιχεία
                    Car newCar = new Car(id, plateText, brandText, typeText, modelText, year, colorText, status);
                    carManager.updateCar(newCar); // Ενημέρωση στη λίστα/αρχείο

                    loadCars(); // Φόρτωση των αλλαγών στον πίνακα
                    JOptionPane.showMessageDialog(frame, "Το αυτοκίνητο ενημερώθηκε!");
                    dialog.dispose();

                } catch (Exception ex) {
                    generalErrorLabel.setText("Σφάλμα: " + ex.getMessage());
                }
            }
        });

        dialog.setVisible(true);
    }

    /**
     * Δημιουργεί ένα παράθυρο αναζήτησης με πολλαπλά φίλτρα.
     */
    private void searchCarDialog() {
        // Δημιουργία των πεδίων αναζήτησης
        JTextField plateField = new JTextField();
        JTextField brandField = new JTextField();
        JTextField modelField = new JTextField();
        JTextField colorField = new JTextField();
        JComboBox<CarStatus> statusCombo = new JComboBox<>(CarStatus.values());
        statusCombo.insertItemAt(null, 0);
        statusCombo.setSelectedIndex(0);

        // Το JOptionPane μπορεί να δεχτεί ένα array από objects και να τα εμφανίσει σειριακά
        Object[] message = {
                "Πινακίδα:", plateField,
                "Μάρκα:", brandField,
                "Μοντέλο:", modelField,
                "Χρώμα:", colorField,
                "Κατάσταση:", statusCombo
        };

        // Εμφάνιση παραθύρου με OK/Cancel
        int option = JOptionPane.showConfirmDialog(frame, message, "Αναζήτηση Αυτοκινήτου", JOptionPane.OK_CANCEL_OPTION);

        if(option == JOptionPane.OK_OPTION) {
            // Λήψη τιμών και αφαίρεση κενών διαστημάτων
            String plate = plateField.getText().trim();
            String brand = brandField.getText().trim();
            String model = modelField.getText().trim();
            String color = colorField.getText().trim();

            // Αν το πεδίο είναι άδειο, το στέλνουμε ως null για να μην φιλτραριστεί
            plate = plate.isEmpty() ? null : plate;
            brand = brand.isEmpty() ? null : brand;
            model = model.isEmpty() ? null : model;
            color = color.isEmpty() ? null : color;

            CarStatus status = (CarStatus) statusCombo.getSelectedItem();

            // Κλήση της μεθόδου αναζήτησης του manager που επιστρέφει φιλτραρισμένη λίστα
            List<Car> results = carManager.searchCars(brand, plate, model, color, status);

            // Ενημέρωση του πίνακα ώστε να δείχνει ΜΟΝΟ τα αποτελέσματα της αναζήτησης
            tableModel.setRowCount(0);
            for(Car c : results) {
                tableModel.addRow(new Object[]{
                        c.getId(), c.getPlate(), c.getBrand(), c.getType(),
                        c.getModel(), c.getYear(), c.getColor(), c.getStatus()
                });
            }

            JOptionPane.showMessageDialog(frame, results.size() + " αυτοκίνητα βρέθηκαν!");
        }
    }
}