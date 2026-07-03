import gui.LoginGUI;

/**
 * Ειναι υπεύθυνη για τη έναρξη της εφαρμογής
 * @author Μαρία Κουτσμανή
 */
public class Main {
    /**
     * Δημιουργεί ένα νέο αντικείμενο qui.LoginGUI και το κάνει ορατό στον χρήστη.
     * @param args Πίνακας από Strings που περιέχει τα ορίσματα της γραμμής εντολών
     */
    public static void main(String[] args) {

        new LoginGUI().setVisible(true); // Ανοίγει την αρχική σελίδα login του προγράμματος
    }
}