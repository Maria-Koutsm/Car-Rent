package api;

import java.util.List;

/**
 * Η κλάση CustomerManager διαχείριζεται τους πελάτες
 * Επεκτείνει τη κλάση {@link Manager} για αντικείμενα τύπου {@link Customer}.
 * Υποστηρίζει την επεξεργασία των στοιχείων των πελατών
 * @author Παναγιώτα Πανώρα
 */
public class CustomerManager extends Manager<Customer> {
    /**
     * Το μοναδικό στατικό στιγμιότυπο της κλάσης CustomerManager για να διασφαλίσει
     * ότι υπάρχει μόνο ένας διαχειριστής πελατών σε όλη την εφαρμογή.
     */
    private static CustomerManager instance;

    /**
     * Κατασκευάζει έναν CustomerManager, φορτώνοντας τα δεδομένα των πελατών από το προεπιλεγμένο αρχείο CSV.
     */
    private CustomerManager() {
        super("Files/customers.csv");
        load(); // Φορτώνει τα δεδομένα απο το αρχείο
    }

    /**
     * Παρέχει πρόσβαση στο μοναδικό στιγμιότυπο της κλάσης CustomerManager
     * Αν το στιγμιότυπο δεν έχει δημιουργηθεί ακόμα το αρχικοποιεί
     * καλώντας τον constructor. Διαφορετικά επιστρέφει το ήδη υπάρχον αντικείμενο από τη μνήμη
     * @return τον μοναδικο CustomerManager της εφαρμογής
     */
    public static CustomerManager getInstance() {
        if (instance == null) {
            instance = new CustomerManager();
        }
        return instance;
    }
    /**
     * Μετατρέπει μια γραμμή κειμένου CSV σε αντικείμενο {@link Customer}.
     * Πραγματοποιεί ελέγχους εγκυρότητας για τον αριθμό των πεδίων και τη μορφή των αριθμητικών δεδομένων
     * @param line Η γραμμή κειμένου προς μετατροπή.
     * @return Ένα αντικείμενο Customer ή αλλίως null αν η γραμμή είναι δεν περιέχει σωστά τα στοιχεία.
     */
    @Override
    protected Customer parse(String line) {
        String[] parts = line.split(","); // Διαχωρισμός της γραμμής σε πίνακα με βάση το κόμμα
        // Αν η γραμμή δεν έχει ακριβώς 5 στήλες βγάζουμε σφάλμα
        if (parts.length != 5) {
            System.err.println("Σφάλμα:Λανθασμένος αριθμός πεδίων στη γραμμή:" + line);
            return null;
        }
        // Μετατρέπω τα κειμένα σε κατάλληλους τύπους δεδομένων αφαιρώντας κενά
        try {
            int afm = Integer.parseInt(parts[0].trim()); // Στη στήλη 0 είναι αποθηκευμένο το ΑΦΜ του πελάτη
            String name = parts[1].trim(); // Στη στήλη 1 είναι αποθηκευμένο το όνομα
            String surname = parts[2].trim(); // Στη στήλη 2 είναι αποθηκευμένο το επίθετο
            String phone = parts[3].trim(); // Στη στήλη 3 είναι αποθηκευμένο το τηλέφωνο
            String email = parts[4].trim(); // Στη στήλη 4 είναι αποθηκευμένο το email
            // Δημιουργία και επιστροφή του αντικειμένου Customer
            return new Customer(afm, name, surname, phone, email);

        } catch (NumberFormatException e) {
            // Αν το ΑΦΜ ή το τηλέφωνο περιέχουν μη αριθμητικούς χαρακτήρες
            System.err.println("Σφάλμα ανάλυσης πελάτη: Μη έγκυρη μορφή αριθμού (ΑΦΜ) στη γραμμή: " + line);
            return null;
        } catch (Exception e) {
            // Γενική διαχείριση οποιουδήποτε άλλου σφάλματος
            System.err.println("Άγνωστο σφάλμα κατά την ανάλυση του πελάτη: " + line + " -> " + e.getMessage());
            return null;
        }
    }

    /**
     * Μετατρέπει ένα αντικείμενο {@link Customer} σε συμβολοσειρά προκειμένου να αποθηκευτεί στο αρχείο
     * @param c Το αντικείμενο του πελάτη προς αποθήκευση στο αρχείο
     * @return Μια συμβολοσειρά με τα πεδία του πελάτη διαχωρισμένα με κόμμα
     */
    @Override
    protected String serialize(Customer c) {
        // Μετατροπή του αντικειμένου σε μία γραμμή κειμένου, χωρίζοντας τα πεδία με κόμμα
        return String.join(",",
                String.valueOf(c.getAfm()),
                c.getName(),
                c.getSurname(),
                c.getPhone(),
                c.getEmail());
    }

    /**
     * Επιστρέφει το ΑΦΜ του πελάτη το οποίο λειτουργεί ως το μοναδικό αναγνωριστικό
     * @param c Το αντικείμενο του πελάτη
     * @return Το ΑΦΜ του πελάτη
     */
    @Override
    protected int extractId(Customer c) {
        return c.getAfm();
    }

    /**
     * Επιστρέφει την κεφαλίδα για το αρχείο των πελατών
     * @return Η συμβολοσειρά της κεφαλίδας
     */
    @Override
    protected String getHeader() {
        return "AFM,Name,Surname,Phone,Email";
    }

    /**
     * Εισάγει έναν νέο πελάτη στο σύστημα
     * Ελέγχει αν το ΑΦΜ είναι μοναδικό πριν την προσθήκη και ενημερώνει το αρχείο
     * @param c Το αντικείμενο του πελάτη προς προσθήκη.
     * @throws IllegalArgumentException εάν το ΑΦΜ υπάρχει ήδη καταχωρημένο.
     */
    public void addCustomer(Customer c) {
        // Έλεγχος αν υπάρχει ήδη πελάτης με το ίδιο ΑΦΜ πριν την προσθήκη
        if (getById(c.getAfm()) != null) {
            throw new IllegalArgumentException("Πελάτης με ΑΦΜ " + c.getAfm() + " υπάρχει ήδη.");
        }
        // Προσθήκη του πελάτη στην μνήμη
        super.add(c.getAfm(), c);
        saveAll();// Αποθηκευση των αλλαγων στα αρχείο των πελατών
    }

    /**
     * Ενημερώνει τα στοιχεία ενός ήδη υπάρχοντος πελάτη.
     * @param c Το αντικείμενο με τα νέα στοιχεία
     * @throws IllegalArgumentException εάν ο πελάτης δεν βρεθεί στη βάση δεδομένων.
     */
    public void updateCustomer(Customer c) {
        // Έλεγχος αν ο πελάτης που θέλουμε να αλλάξουμε υπάρχει
        if (getById(c.getAfm()) == null) {
            throw new IllegalArgumentException("Σφάλμα: Ο πελάτης που προσπαθείτε να ενημερώσετε δεν υπάρχει.");
        }
        super.update(c.getAfm(), c); // Ενημέρωση των στοιχείων του
        saveAll(); // Αποθηκευση των αλλαγων στα αρχείο των πελατών
    }

    /**
     * Αναζητά πελάτες με βάση ένα συνδυασμό κριτηρίων.
     * Κάθε κριτήριο που είναι null αγνοείται.
     * @param afm Το ΑΦΜ προς αναζήτηση.
     * @param name Το όνομα προς αναζήτηση.
     * @param surname Το επίθετο προς αναζήτηση
     * @param phone Ο αριθμός τηλεφώνου προς αναζήτηση.
     * @return Μια λίστα με τους πελάτες που πληρούν όλα τα κριτήρια
     */
    public List<Customer> searchCustomers(Integer afm, String name, String surname, String phone) {
        // Επιστρέφει μια λίστα με βάση τα κριτήρια που δόθηκαν
        return search(c ->
                // Για name/surname χρησιμοποιούμε contains και μετατροπή σε πεζά για ευκολότερη αναζήτηση
                (afm == null || c.getAfm() == afm) &&
                        (name == null || c.getName().toLowerCase().contains(name.toLowerCase())) &&
                        (surname == null || c.getSurname().toLowerCase().contains(surname.toLowerCase())) &&
                        (phone == null || c.getPhone().contains(phone))
        );
    }
}