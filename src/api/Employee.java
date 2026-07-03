package api;

/**
 * Αναπαριστά έναν υπάλληλο της εφαρμογής.
 * Η κλάση αυτή επεκτείνει την {@link Person}, προσθέτοντας πληροφορίες
 * του υπαλλήλου όπως το username και το password, οι οποίες επιτρέπουν
 * στον υπάλληλο να έχει πρόσβαση στις λειτουργίες api.Login του συστήματος.
 * @author Μαρία Κουτσμανή
 */

public class Employee extends Person {
    /**
     * το  username του υπαλλήλου με το οποίο κάνει api.Login
     */
    private String username;
    /**
     * Ο κωδικός του υπαλλήλου
     */
    private String password;

    /**
     * Δημιουργεί ένα καινουργιο υαπάλληλο με τα βασικά του στοιχεία
     * @param name Το ονοματεπόνυμο του υπαλλήλου
     * @param surname To επίθετο του υπαλλήλου
     * @param username Το username του υπαλλήλου
     * @param email Το email του υπαλλήλου
     * @param password Ο κωδικός του υπαλλήλου
     */
    public Employee(String name, String surname, String username, String email, String password) {
        super(name, surname, email);
        this.username = username;
        this.password = password;

    }

    /**
     * Επιστρέφει το όνομα του υπαλλήλου
     * @return το όνομα του υπαλλήλου
     */
    public String getName() {
        return name;
    }

    /**
     * Επιστρέφει το επίθετο του υπαλλήλου
     * @return το επίθετο του υπαλλήλου
     */
    public String getSurname() {
        return surname;
    }

    /**
     * Επιστρέφει το email του υπαλλήλου
     * @return το email του υπαλλήλου
     */
    public String getEmail() {
        return email;
    }

    /**
     * Επιστρέφει τον κωδικό του υπαλλήλου
     * @return τον κωδικό του υπαλλήλου
     */
    public String getPassword() {
        return password;
    }

    /**
     * Επιστρέφει το username του υπαλλήλου
     * @return το username του υπαλλήλου
     */
    public String getUsername() {
        return username;
    }
}
