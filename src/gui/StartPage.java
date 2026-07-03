package gui;

import api.CarManager;
import api.CustomerManager;
import api.EmployeeManager;
import api.RentalManager;
import javax.swing.*;
import java.awt.*;

/**
 * Η κλάση StartPage αποτελεί το κεντρικό μενού της εφαρμογής.
 * Είναι υπεύθυνη για την αρχική φόρτωση των δεδομένων και την πρόσβαση
 * στις επιμέρους ενότητες (Αυτοκίνητα, Πελάτες, Προσωπικό, Ενοικιάσεις).
 * @author Μαρία Κουτσμανή
 */
public class StartPage {

    private JFrame frame;

    // Οι Manager oρίζονται ως static ώστε να υπάρχει μόνο ένα αντίγραφο δεδομένων στη μνήμη,για όση ώρα τρέχει η εφαρμογή, ανεξάρτητα από το πόσες φορές ανοιγοκλείνει η StartPage.
    private static CarManager carManager = CarManager.getInstance();
    private static CustomerManager customerManager = CustomerManager.getInstance();
    private static  EmployeeManager employeeManager = EmployeeManager.getInstance();
    // Ο RentalManager χρειάζεται τους άλλους 3 managers για να μπορεί να συνδέσει τις οντότητες
    private static RentalManager rentalManager = new RentalManager(carManager, customerManager, employeeManager);
    // Flag που ελέγχει αν τα δεδομένα έχουν διαβαστεί από τα αρχεία
    private static boolean dataLoaded = false;

    /**
     * Κατασκευάζει το GUI της αρχικής σελίδας και χειρίζεται τη φόρτωση δεδομένων.
     */
    public StartPage() {

        // Φορτώνουμε τα δεδομένων από τα αρχεία
        // Ελέγχουμε αν είναι η πρώτη φορά που τρέχει ο constructor αν είναι, καλούμε τις μεθόδους load() για να διαβάσουμε τα δεδομένα από τα αρχεία.
        if (!dataLoaded) {
            carManager.load();
            customerManager.load();
            employeeManager.load();
            rentalManager.load();
            dataLoaded = true; // Αλλάζουμε το Flag καθώς ότι η φόρτωση των δεδομένων ολοκληρώθηκε
        }

        // Ρύθμισης Κεντρικού Παραθύρου
        frame = new JFrame("Σύστημα Διαχείρισης Ενοικιάσεων"); // Δημιουργία παραθύρου με τίτλο
        frame.setSize(600, 600); // Ορισμός διαστάσεων
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE); // Κλείσιμο της εφαρμογής οταν κλείσει το παράθυρο
        frame.setLocationRelativeTo(null); // Κεντράρισμα παραθύρου


        JPanel panel = new JPanel();
        // Τοποθέτηση κουμπιών στο παράθυρο
        panel.setLayout(new GridLayout(4, 1, 10, 10));
        // Δημιουργία  Κουμπιών
        JButton carButton = new JButton("Διαχείριση Αυτοκινήτων");
        JButton customerButton = new JButton("Διαχείριση Πελατών");
        JButton employeeButton = new JButton("Διαχείριση Προσωπικού");
        JButton rentalButton = new JButton("Διαχείριση Ενοικιάσεων");

        // Λειτουργικότητα Κουμπιών
        // Μετάβαση στο μενού Αυτοκινήτων
        carButton.addActionListener(e -> {
            frame.dispose(); // Κλείσιμο αρχικής σελίδας
            new gui.MenuCar().showMenu(); //Δημιουργεί το παράθυρο για την διαχείριση των αυτοκινήτων
        });
        // Μετάβαση στο μενού Πελατών
        customerButton.addActionListener(e -> {
            frame.dispose(); // Κλείσιμο αρχικής σελίδας
            new gui.MenuCustomer().showMenu(); //Δημιουργεί το παράθυρο για την διαχείριση των πελατών
        });
        // Μετάβαση στο μενού Προσωπικού
        employeeButton.addActionListener(e -> {
            frame.dispose(); // Κλείσιμο αρχικής σελίδας
            new MenuEmployee().showMenu(); //Δημιουργεί το παράθυρο για την διαχείριση των υπαλλήλων
        });
        // Μετάβαση στο μενού Ενοικιάσεων
        // Εδώ περνάμε τους ήδη αρχικοποιημένους managers ως παραμέτρους για να διατηρήσουμε τα ίδια  δεδομένα
        rentalButton.addActionListener(e -> {
            frame.dispose(); // Κλείσιμο αρχικής σελίδας
            new MenuRental(carManager, customerManager, employeeManager, rentalManager).showMenu(); //Δημιουργεί το παράθυρο για την διαχείριση των ενοικιάσεων
        });
        // Προσθήκη των κουμπιών στο παράθυρο
        panel.add(carButton);
        panel.add(customerButton);
        panel.add(employeeButton);
        panel.add(rentalButton);
        frame.add(panel); //Εμφάνιση των κουμπιών
        frame.setVisible(true); // Εμφάνιση του κεντρικού μενού στο χρήστη
    }
}