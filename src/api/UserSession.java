package api;

/**
 * Διαχειρίζεται τη συνεδρία του τρέχοντος χρήστη χρησιμοποιώντας το μοτίβο Singleton.
 * Αυτή η κλάση κρατά μια αναφορά στον τρέχοντα συνδεδεμένο {@link Employee},
 * επιτρέποντας καθολική πρόσβαση στα δεδομένα της συνεδρίας του χρήστη.
 * @author Παναγιώτα Πανώρα
 */
public class UserSession {
    /** Το μοναδικό στιγμιότυπο της κλάσης */
    private static UserSession instance;
    /** Ο υπάλληλος που είναι συνδεδεμένος στο σύστημα κατά την τρέχουσα συνεδρία */
    private Employee currentUser;
    /**
     * Ιδιωτικός κατασκευαστής για την αποτροπή δημιουργίας αντικειμένων
     * εκτός της κλάσης
     */
    private UserSession() {
    }

    /**
     * Επιστρέφει το μοναδικό στιγμιότυπο της UserSession, αν δεν υπάρχει ήδη, το δημιουργεί
     * @return Το μοναδικό αντικείμενο
     */
    public static UserSession getInstance() {
        if (instance == null) {
            instance = new UserSession();
        }
        return instance;
    }

    /**
     * Επιστρέφει τον υπάλληλο που είναι συνδεδεμένος αυτή τη στιγμή.
     * @return Ο τρέχων πελάτης ή αλλίως null αν δεν υπάρχει συνδεδεμένος χρήστης.
     */
    public Employee getCurrentUser() {
        return currentUser;
    }

    /**
     * Ορίζει τον τρέχοντα συνδεδεμένο υπάλληλο.
     * @param currentUser Ο πελάτης που θα οριστεί ως ο χρήστης της τρέχουσας συνεδρίας.
     */
    public void setCurrentUser(Employee currentUser) {
        this.currentUser = currentUser;
    }

}