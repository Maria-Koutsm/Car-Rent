package api;

/**
 * Αναπαριστά έναν πελάτη της εταιρίας ενοικίασης αυτοκινήτων.
 * Αυτή η κλάση επεκτείνει την {@link Person} και περιλαμβάνει πληροφορίες
 * σχετικές με τον πελάτη όπως το ΑΦΜ και το τηλέφωνό του.
 * @author Παναγιώτα Πανώρα
 */
public class Customer extends Person {

    /** Το ΑΦΜ του πελάτη*/
    private int afm;
    /** Ο αριθμός τηλεφώνου του πελάτη*/
    private String phone;

    /**
     * Κατασκευάζει ένα νέο αντικείμενο Customer.
     * @param afm Το ΑΦΜ του πελάτη.
     * @param name Το όνομα του πελάτη.
     * @param surname Το επώνυμο του πελάτη.
     * @param phone Ο αριθμός τηλεφώνου του πελάτη.
     * @param email Η διεύθυνση email του πελάτη.
     */
    public Customer(int afm, String name, String surname, String phone, String email) {
        super(name, surname, email);
        this.afm = afm;
        this.phone = phone;
    }
    /**
     * Επιστρέφει το ΑΦΜ του πελάτη
     * @return το ΑΦΜ του πελάτη
     */
    public int getAfm() {
        return afm;
    }

    /**
     * Επιστρέφει τον αριθμό τηλεφώνου του πελάτη
     * @return ο αριθμός τηλεφώνου του πελάτη
     */
    public String getPhone() {
        return phone;
    }
    /**
     * Ορίζει το ΑΦΜ του πελάτη.
     * @param afm Το νέο ΑΦΜ.
     */
    public void setAfm(int afm) {
        this.afm = afm;
    }

    /**
     * Ορίζει τον αριθμό τηλεφώνου του πελάτη.
     * @param phone Το νέο τηλέφωνο.
     */
    public void setPhone(String phone) {
        this.phone = phone;
    }

    /**
     * Επιστρέφει μια αναπαράσταση του αντικειμένου Customer σε μορφή String.
     * @return Ένα String με το ΑΦΜ και το ονοματεπώνυμο του πελάτη.
     */
    @Override
    public String toString() {
        return getAfm() + " - " + getSurname() + " " + getName();
    }
}