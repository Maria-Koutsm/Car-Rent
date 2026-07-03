package api;

/** Διαχιρίζεται τους υπαλλήλους της εγαρμογής
 *  Επεκτείνει την {@link Manager} για αντικείμενα {@link Employee}
 *  Διαβάζει το αρχείο "users.csv" που περιέχει τα στοιχεία των χρηστών,
 *  αναλύει κάθε γραμμή του αρχείου και δημιουργεί αντικείμενα Employee
 *  Επίσης,υποστηρίζει την διαγραφή και την προσθήκη υπαλλήλων
 * @author  Μαρία Κουτσμανή
 */
public class EmployeeManager extends Manager<Employee> {

    /**
     * Το μοναδικό στατικό στιγμιότυπο της κλάσης EmployeeManager για να διασφαλίσει
     * ότι υπάρχει μόνο ένας διαχειριστής υπαλλήλων σε όλη την εφαρμογή.
     */
    private static EmployeeManager instance;

    /**
     * Δημιουργεί έναν EmployeeManager φορτώνοντας τα στοιχεία των υπαλλήλων από το αρχείο users.csv
     */
    private EmployeeManager() {
        super("Files/users.csv");
        load(); // Φορτώνει τα δεδομένα μια φορά όταν ξεκινάει η εφαρμογή
    }

    /**
     * Παρέχει πρόσβαση στο μοναδικό στιγμιότυπο της κλάσης EmployeeManager.
     * Αν το στιγμιότυπο δεν έχει δημιουργηθεί ακόμα το αρχικοποιεί
     * καλώντας τον constructor. Διαφορετικά επιστρέφει το ήδη υπάρχον αντικείμενο από τη μνήμη.
     * @return τον μοναδικο EmployeeManager της εφαρμογής
     */
    public static EmployeeManager getInstance() {
        if (instance == null) {
            instance = new EmployeeManager();
        }
        return instance;
    }
    /**
     * Μετατρέπει μια γραμμή κειμένου από το αρχείο CSV σε αντικείμενο Employee
     * @param line Η γραμμή από το αρχείο σε μορφή: name,surname,username,email,password
     * @return το αντικείμενο Employee
     */
    @Override
    protected Employee parse(String line) {

        String[] parts = line.split(","); // Δημιουργούμε ένα πίνακα από String με βάση το κόμμα αφού τα στοιχεία του αρχε΄πιου διαχωρίζονται με βάση αυτό
        if (parts.length != 5) {
            System.err.println("Λανθασμένος αριθμός πεδίων στη γραμμή " + line);
            return null;
        }
        // Τα δεδομένα του αρχείου είναι αποθηκευμένα με την μορφή: name,surname,username,email,password
        String name = parts[0].trim(); // Στη στήλη 0 είναι αποθηκευμένο το όνομα
        String surname = parts[1].trim(); // Στη στήλη 1 είναι αποθηκευμένο το επίθετο
        String username = parts[2].trim(); // Στη στήλη 2 είναι αποθηκευμένο το username
        String email = parts[3].trim(); // Στη στήλη 3 είναι αποθηκευμένο το email
        String password = parts[4].trim(); // Στη στήλη 4 είναι αποθηκευμένο το password
        // Δημιουργεί το αντικείμενο Εmployee
        Employee newEmployee = new Employee(name, surname, username, email, password);
        return newEmployee; // Επιστρέφει το αντικείμενο
    }

    /**
     * Μετατρέπει ένα αντικείμενο Employee σε μορφή γραμμής αρχείου CSV για αποθήκευση
     * @param emp Ο υπάλληλος προς μετατροπή
     * @return Μια συμβολοσειρά σε μορφή που αποθηκεύονται τα στοιχεία στο αρχείο csv
     */
    @Override
    protected String serialize(Employee emp) {
        return emp.getName() + "," + emp.getSurname() + "," + emp.getUsername() + "," + emp.getEmail() + "," +emp.getPassword();
    }

    /**
     * Δημιουργεί ένα μοναδικό ακέραιο αναγνωριστικό για κάθε υπάλληλο
     * Επειδή η κλάση Manager έχει σχεδιαστεί να διαχειρίζεται οντότητες με
     * αριθμητικό ID, αλλά οι υπάλληλοι αναγνωρίζονται από το username τους που είναι String
     * χρησιμοποιούμε το hashCode του String για να παράγουμε έναν μοναδικό ακέραιο.
     * @param emp Ο υπάλληλος από τον οποίο θα παραχθεί το ID
     * @return Η ακέραια τιμή που αντιστοιχεί στο username του υπαλλήλου
     */
    @Override
    protected int extractId(Employee emp) {
        String username = emp.getUsername(); //  Παίρνουμε το μοναδικό ονόμα του χρήστη
        int generatedId = username.hashCode(); // Μετατροπή του String σε έναν μοναδικό ακέραιο αριθμό
        return generatedId;
    }

    /**
     * Βρίσκει έναν υπάλληλο βάσει του ονόματος χρήστη του
     * @param username Το όνομα υπαλλήλου που ψάχνω
     * @return Το αντικείμενο του υπαλλήλου αν βρεθεί, αλλιώς null.
     */
    public Employee getByUsername(String username) {
        // Έλεγχος αν το όνομα που δόθηκε είναι null προκειμένου να επιστρέψει null
        if (username == null) {
            return null;
        }
        // Επανάληψη μέσα σε όλους τους υπαλλήλους που βρίσκονται στο HashMap
        for (Employee e : entities.values()) {
            //Σύγκριση των usernames αν είναι ίδια με αυτό που δόθηκε στην συνάρτηση
            if (e.getUsername().equalsIgnoreCase(username)) {
                return e; // Αν βρεθεί επιστρέφουμε τον πελάτη και σταματάει η μέθοδος
            }
        }
        return null; // Αν τελειώσει η αναζήτηση και δεν βρεθεί ο υπάλληλος, επιστρέφουμε null
    }

    /**
     * Διαγράφει έναν υπάλληλο από τη μνήμη και το αρχείο με βάση το username του
     * @param username Το όνομα χρήστη του υπαλλήλου προς διαγραφή
     */
    public void deleteByUsername(String username) {
        Employee toDelete = getByUsername(username); //Ψαχνει να βρει αν υπάρχει υπάλληλος με αυτο το όνομα για διαγραφή, αν δεν υπάρχει αποθηκεύεται null στην μεταβλητη
        if (toDelete != null) {
            entities.remove(extractId(toDelete));//αν υπάρχει ο υπάλληλος τον διαγράφω
            saveAll(); //ενημερώνω το αρχείο που είναι αποθηκευμένοι οι υπάλληλοι
            System.out.println("Ο χρήστης  " + username + " διαγράφηκε επιτυχώς");
        } else {
            System.out.println("Ο χρήστης'" + username + "δεν βρέθηκε στο σύστημα");
        }
    }
    /**
     * Προσθέτει έναν νέο υπάλληλο
     * @param emp Ο υπάλληλος προς προσθήκη.
     * @throws IllegalArgumentException εάν το αντικείμενο του υπαλλήλου είναι άκυρο ή αν το username/email υπάρχει ήδη.
     */
    public void addEmployee(Employee emp) {
        if (emp == null)//Έλεγχος αν το αντικείμενο υπάρχει στη μνήμη
            throw new IllegalArgumentException("Το αντικείμενο του υπαλλήλου δεν μπορεί να είναι null.");
        if (emp.getName() == null || emp.getName().trim().isEmpty()) //Ελεγχος αν υπάρχει το όνομα
            throw new IllegalArgumentException("Το όνομα είναι υποχρεωτικό.");
        if (emp.getSurname() == null || emp.getSurname().trim().isEmpty()) //Ελεγχος αν υπάρχει το επίθετο
            throw new IllegalArgumentException("Το επώνυμο είναι υποχρεωτικό.");
        if (emp.getUsername() == null || emp.getUsername().trim().isEmpty()) //Ελεγχος αν υπάρχει το username
            throw new IllegalArgumentException("Το username είναι υποχρεωτικό.");
        if (emp.getEmail() == null || emp.getEmail().trim().isEmpty()) // Ελεγχος αν υπάρχει το email
            throw new IllegalArgumentException("Το email είναι υποχρεωτικό.");
        if (emp.getPassword() == null || emp.getPassword().isEmpty()) //Ελεγχος αν υπάρχει o κωδικός
            throw new IllegalArgumentException("Ο κωδικός πρόσβασης είναι υποχρεωτικός.");

        if (getByUsername(emp.getUsername()) != null) { //Ελεγχος αν υπάρχει υπάλληλος με το ίδιο username
            throw new IllegalArgumentException("Το username '" + emp.getUsername() + "' υπάρχει ήδη.");
        }
        for (Employee e : entities.values()) { // Ελεγχος αν το email χρησιμοποιείται ήδη απο άλλον υπάλληλο
            if (e.getEmail().equalsIgnoreCase(emp.getEmail())) {
                throw new IllegalArgumentException("Το email '" + emp.getEmail() + "' υπάρχει ήδη.");
            }
        }
        super.add(extractId(emp), emp); // Προσθήκη του υπαλλήλου
        saveAll(); // Αποθήκευση των αλλαγών στο αρχείο
    }

    /**
     * Επιστρέφει την κεφαλίδα του αρχείου CSV.
     *  @return Η συμβολοσειρά "name,surname,username,email,password".
     */
    @Override
    protected String getHeader() {
        return "name,surname,username,email,password";
    }
}
