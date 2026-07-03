package api;

import java.io.*;
import java.util.*;
import java.util.function.Predicate;

/**
 * Μια αφηρημένη κλάση που παρέχει τη βασική λογική για τη διαχείριση
 * οντοτήτων και την αποθήκευσή τους σε αρχείο.
 * @param <T> Ο τύπος του αντικειμένου που διαχειρίζεται ο Manager
 * @author Παναγιώτα Πανώρα,Μαρία Κουτσμανή
 */
abstract class Manager<T> {
    /** Το Map που κρατάει τα δεδομένα στη μνήμη με κλειδί το ID τους. */
    protected final Map<Integer, T> entities = new LinkedHashMap<>();
    /** Το αρχείο στο οποίο αποθηκεύονται τα δεδομένα. */
    protected final File file;

    /**
     *Δημιουργεί έναν νέο Manager.
     * @param fileName το όνομα του αρχείου
     */
    public Manager(String fileName) {
        this.file = new File(fileName);
    }

    /**
     * Μετατρέπει μια γραμμή κειμένου από το αρχείο σε αντικείμενο τύπου T.
     * @param line Η γραμμή κειμένου προς μετατροπή.
     * @return Το αντικείμενο που δημιουργήθηκε.
     */
    protected abstract T parse(String line);

    /**
     * Μετατρέπει ένα αντικείμενο σε String μορφή για αποθήκευση στο αρχείο.
     * @param obj Το αντικείμενο για μετατροπή
     * @return Η συμβολοσειρά που θα γραφτεί στο αρχείο.
     */
    protected abstract String serialize(T obj);

    /**
     * Εξάγει το μοναδικό αναγνωριστικό από το αντικείμενο.
     * @param obj Το αντικείμενο.
     * @return Το ΙD του αντικειμένου.
     */
    protected abstract int extractId(T obj);

    /**
     * Επιστρέφει την κεφαλίδα που θα μπει στην πρώτη γραμμή του αρχείου.
     * @return Το string της κεφαλίδας.
     */
    protected abstract String getHeader();

    /**
     * Διαβάζει το αρχείο γραμμή-γραμμή και γεμίζει το entities Map
     * προσπερνώντας την πρώτη γραμμή που ειναι η επικεφαλίδα.
     */
    private void loadFromFile() {
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            br.readLine(); // Αγνοεί την επικεφαλίδα
            //Διαβάζει το αρχείο γραμμή γραμμή
            String line;
            while ((line = br.readLine()) != null) {
                // Αν η γραμμή είναι κενή την αγνοούμε
                if (line.trim().isEmpty())
                    continue;
                T obj = parse(line);// Μετατροπή της γραμμής σε αντικείμενο
                if (obj != null) { // Αν το αντικειμενο δημιουργηθεί σωστά μεσω της parse το αποθηκεύει στο Map
                    entities.put(extractId(obj), obj);
                }
            }
        } catch (Exception e) {
            // Εκτύπωση σφάλματος σε περίπτωση αποτυχίας ανάγνωσης
            System.err.println("Σφάλμα φόρτωσης αρχείου " + file.getName() + ": " + e.getMessage());
        }
    }

    /**
     * Φορτώνει τα δεδομένα αν το αρχείο υπάρχει
     */
    public void load() {
        if (file.exists()) {
            entities.clear();// Καθαρίζω την μνήμη πριν την φόρτωση για αποφυγεί διπλοεγγραφών
            loadFromFile(); //Κλήση της μεθόδου για ανάγνωση από το αρχείο
        }
    }
    /**
     * Προσθέτει ένα νέο αντικείμενο και το αποθηκεύει στο αρχείο.
     * @param id Το μοναδικό ID.
     * @param obj Το αντικείμενο προς προσθήκη.
     */
    public void add(int id, T obj) {
        entities.put(id, obj); //Προσθήκη αντικειμένου στο Map
        saveAll(); //Ενημέρωση του αρχείου
    }

    /**
     * Ενημερώνει ένα υπάρχον αντικείμενο.
     * @param id Το ID του αντικειμένου που θέλουμε να αλλάξουμε.
     * @param obj Το νέο αντικείμενο.
     * @throws IllegalArgumentException Αν το ID δεν βρεθεί στο σύστημα.
     */
    public void update(int id, T obj) {
        // Έλεγχος αν υπάρχει ήδη το κλειδί
        if (!entities.containsKey(id))
            throw new IllegalArgumentException("Το" + id + " δεν υπάρχει!");

        entities.put(id, obj); // Ενημέρωση της τιμής στο Map
        saveAll(); //Ενημέρωση του αρχείου
    }

    /**
     * Αναζητά ένα αντικείμενο με βάση το ID του.
     * @param id Το ID προς αναζήτηση.
     * @return Το αντικείμενο αν βρεθεί αλλιώς null.
     */
    public T getById(int id) {
        return entities.get(id);
    }

    /**
     * Επιστρέφει όλα τα αποθηκευμένα αντικείμενα σε μια λίστα.
     * @return Λίστα με όλα τα αντικείμενα.
     */
    public List<T> getAll() {

        return new ArrayList<>(entities.values());
    }

    /**
     * Αναζητά αντικείμενα που ικανοποιούν μια συγκεκριμένη συνθήκη.
     * @param condition Η συνθήκη που πρέπει να ικανοποιείται.
     * @return Λίστα με τα αντικείμενα που βρέθηκαν.
     */
    public List<T> search(Predicate<T> condition) {
        List<T> result = new ArrayList<>();
        // Διάσχιση όλων των αντικειμένων
        for (T obj : entities.values()) {
            // Αν το αντικείμενο ικανοποιεί τη συνθήκη το προσθέτουμε στη λίστα
            if (condition.test(obj)) {
                result.add(obj);
            }
        }
        return result;// Επιστρέφει την λίστα των αντικειμένων
    }
    /**
     * Αποθηκεύει όλα τα τρέχοντα δεδομένα της μνήμης στο αρχείο, αντικαθιστώντας τα παλιά δεδομένα
     */
    public void saveAll() {
        try (PrintWriter pw = new PrintWriter(new FileWriter(file))) {
            pw.println(getHeader());// Γραφει την επικεφαλίδα του αρχείου
            // Διαχίζω το Map και χρησιμοποίηεί τη serialize που όρισαμε για να γράψει τα δεδομενα στο αρχείο
            for (T o : entities.values()) {
                pw.println(serialize(o));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}