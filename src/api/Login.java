package api;

/**
 * Υλοποιεί την διαδικασία Login των υπαλλήλων στην εφαρμογή
 * χρησιμοποιώντας τον EmployeeManager για την επαλήθευση των στοιχείων.
 * @author Μαρία Κουτσμανή
 */
public class Login {

    /**
     * Ελέγχει αν τα στοιχεία του χρήστη είναι σωστά χρησιμοποιώντας τον EmployeeManager.
     * @param username Το όνομα χρήστη προς έλεγχο
     * @param password Ο κωδικός πρόσβασης προς έλεγχο
     * @return true αν ο συνδυασμός είναι σωστός, αλλιώς false
     */
    public static boolean validateUser(String username, String password) {
        EmployeeManager manager = EmployeeManager.getInstance(); // Παίρνουμε τον κοινό Manager που περιέχει όλους τους υπαλλήλους
        Employee emp = manager.getByUsername(username);// Αναζητούμε τον υπάλληλο στη μνήμη του Manager
        // Αν ο υπάλληλος υπάρχει, συγκρίνουμε τον κωδικό του
        if (emp != null) {
            return emp.getPassword().equals(password);
        }
        return false; // Ο χρήστης δεν βρέθηκε
    }
}