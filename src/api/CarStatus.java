package api;

/**
 * Αναπαριστά την κατάσταση διαθεσιμότητας ενός αυτοκινήτου στο σύστημα
 * @author Παναγιώτα Πανώρα
 */
public enum CarStatus {
    /**
     * Το αυτοκίνητο είναι διαθέσιμο προς ενοικίαση.
     */
    AVAILABLE("Διαθέσιμο"),
    /**
     * Το αυτοκίνητο είναι προς το παρόν ενοικιασμένο.
     */
    RENTED("Ενοικιασμένο");
    /** Το όνομα στα ελληνικά που θα εμφανίζεται στο GUI*/
    private final String displayName;

    /**
     * Δημιουργεί μια νέα τιμή κατάστασης με το αντίστοιχο όνομα εμφάνισης.
     * @param displayName Το όνομα που θα εμφανίζεται στο GUI
     */
    CarStatus(String displayName) {
        this.displayName = displayName;
    }

    /**
     * Επιστρέφει την ελληνική ονομασία της κατάστασης.
     * @return Η ελληνική ονομασία της κατάστασης για εμφάνιση στο GUI.
     */
    @Override
    public String toString() {
        return displayName;
    }
}

