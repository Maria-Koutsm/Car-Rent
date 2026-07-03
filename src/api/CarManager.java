package api;

import java.util.List;

/**
 * Η κλάση CarManager διαχειρίζεται το σύνολο των αυτοκινήτων.
 * Επεκτείνει τη κλάση {@link Manager} για αντικείμενα τύπου {@link Car}.
 * Περιλαμβάνει μεθόδους για τη φόρτωση/αποθήκευση δεδομένων από το αρχείο csv,
 * την προσθήκη, ενημέρωση και αναζήτηση αυτοκινήτων
 * @author Παναγιώτα Πανώρα
 */
public class CarManager extends Manager<Car> {
    /**
     * Το μοναδικό στατικό στιγμιότυπο της κλάσης CarManager για να διασφαλίσει
     * ότι υπάρχει μόνο ένας διαχειριστής αυτοκινήτων σε όλη την εφαρμογή.
     */
    private static CarManager instance;
    /**
     * Κατασκευάζει έναν CarManager, φορτώνοντας δεδομένα αυτοκινήτων από το προεπιλεγμένο αρχείο CSV.
     */
    private CarManager() {
        super("Files/cars.csv");
        load(); // Φορτώνει τα δεδομένα απο το αρχείο
    }

    /**
     * Παρέχει πρόσβαση στο μοναδικό στιγμιότυπο της κλάσης CarManager
     * Αν το στιγμιότυπο δεν έχει δημιουργηθεί ακόμα το αρχικοποιεί
     * καλώντας τον constructor. Διαφορετικά επιστρέφει το ήδη υπάρχον αντικείμενο από τη μνήμη.
     * @return τον μοναδικο CarManager της εφαρμογής
     */
    public static CarManager getInstance() {
        if (instance == null) {
            instance = new CarManager();
        }
        return instance;
    }
    /**
     * Μετατρέπει μια γραμμή κειμένου από το αρχείο CSV σε αντικείμενο {@link Car}
     * Η μέθοδος ελέγχει για κενές γραμμές, κεφαλίδες και λάθος μορφοποίηση δεδομένων,προκειμένου να σημιουργήση σωστά το αντικείμενο
     * @param line Η γραμμή κειμένου για επεξεργασία.
     * @return Ένα αντικείμενο Car ή αλλίως null εάν η γραμμή είναι άκυρη ή είναι η κεφαλίδα
     */
    @Override
    protected Car parse(String line) {
        // Αν η γραμμή ξεκινά με "id" είναι η κεφαλίδα άρα την αγνοούμε το ίδιο και είναι κενή
        if (line.startsWith("id") || line.isEmpty()) {
            return null; // Επιστρέφει null για να μην επεξεργαστεί αυτή τη γραμμή
        }
        String[] parts = line.split(","); //Χωσρίζει τη γραμμή σε πίνακα με βάση το κόμμα
        if (parts.length < 8) { // Έλεγχος αν υπάρχουν και οι 8 στήλες που είναι απαραίτητες
            System.err.println("Σφάλμα: Λιγότερα πεδία από το αναμενόμενο στη γραμμή: " + line);
            return null; // Αν λείπουν δεδομένα σταματά τη ανάλυση της γραμμής επιστρέγωντας null
        }
        try {
            // Μετατρέπω τα κειμένα σε κατάλληλους τύπους δεδομένων αφαιρώντας κενά
            int id = Integer.parseInt(parts[0].trim()); // Στη στήλη 0 είναι αποθηκευμένο το ΙD του αυτοκινήτου
            String plate = parts[1].trim(); // Στη στήλη 1 είναι αποθηκευμένη η πινακίδα
            String brand = parts[2].trim(); // Στη στήλη 2 είναι αποθηκευμένη η μάρκα
            String type = parts[3].trim(); // Στη στήλη 3 είναι αποθηκευμένος ο τύπος
            String model = parts[4].trim(); // Στη στήλη 4 είναι αποθηκευμένο το μοντέλο
            int year = Integer.parseInt(parts[5].trim()); // Στη στήλη 5 είναι αποθηκευμένο το έτος κατασκευής
            String color = parts[6].trim(); // Στη στήλη 6 είναι αποθηκευμένο το χρώμα

            String statusRaw = parts[7].trim().toLowerCase(); // Στη στήλη 7 είναι αποθηκευμένη η κατάσταση του αυτοκινήτου
            CarStatus status;

            // Έλεγχος αν το κείμενο περιέχει την αρχή της λέξης για την κατάσταση Διαθέσιμο ή Ενοικιασμένο
            if (statusRaw.contains("διαθ") || statusRaw.contains("avail")) {
                status = CarStatus.AVAILABLE; // ορισμός κατάστασης ως διαθέσιμο
            } else if (statusRaw.contains("ενοικια") || statusRaw.contains("rent")) {
                status = CarStatus.RENTED; // ορισμός κατάσταστη ως ενοικιασμένο
            } else {
                // Αν δεν ταιριάζει βγάζω σφάλμα
                System.err.println("Άγνωστη κατάσταση '" + statusRaw + "' στη γραμμή: " + id);
                status = CarStatus.AVAILABLE; // Προεπιλογή για να μην κρασάρει
            }
            // Επιστροφή νέου αντικειμένου Car με τα δεδομένα που διαβάστηκαν
            return new Car(id, plate, brand, type, model, year, color, status);

        } catch (NumberFormatException e) {
            // Αν το πρόγραμμα προσπαθήσει να διαβάσει κείμενο αντί για αριθμό
            return null;
        } catch (Exception e) {
            // Γενική διαχείριση οποιουδήποτε άλλου σφάλματος
            System.err.println("Σφάλμα κατά την ανάλυση της γραμμής: " + e.getMessage());
            return null;
        }
    }

    /**
     * Μετατρέπει ένα αντικείμενο {@link Car} σε μορφή κατάλληλη για αποθήκευση σε αρχείο CSV.
     * @param c Το αντικείμενο αυτοκινήτου προς μετατροπή
     * @return Μια συμβολοσειρά με τα πεδία του αυτοκινήτου διαχωρισμένα με κόμμα
     */
    @Override
    protected String serialize(Car c) {
        // Ενώνει τα  πεδία χρησιμοποιώντας το κόμμα ως διαχωριστικό
        return String.join(",",
                String.valueOf(c.getId()), // Μετατροπή ID σε String
                c.getPlate(), // Πινακίδα
                c.getBrand(), // Μάρκα
                c.getType(),//Τύπος
                c.getModel(), // Μοντέλο
                String.valueOf(c.getYear()), // Μετατροπή έτους σε String
                c.getColor(), //Χρώμα
                c.getStatus().name() // Τρέχουσα κατάσταση
        );
    }

    /**
     * Επιστρέφει το ID του αυτοκινήτου
     * @param c Το αντικείμενο του αυτοκινήτου
     * @return Το ID του αυτοκινήτου.
     */
    @Override
    protected int extractId(Car c) {
        return c.getId();
    }

    /**
     * Δημιουργεί την κεφαλίδα του αρχείου CSV
     * @return Tη συμβολοσειρά της κεφαλίδας
     */
    @Override
    protected String getHeader() {
        return "id,plate,brand,type,model,year,color,status";
    }

    /**
     * Προσθέτει ένα νέο αυτοκίνητο στο σύστημα αφου πραγματοποιησεί ελέγχους γαι την μοναδικότητας
     * του ID και της πινακίδα κυκλοφορίας. Προσθέτει υο νέο αυτοκίνητο στο αρχείο
     * @param c Το αντικείμενο {@link Car} προς προσθήκη.
     * @throws IllegalArgumentException εάν το ID ή η πινακίδα του αυτοκινήτου υπάρχει ήδη.
     */
    public void addCar(Car c) {
        // Έλεγχος αν το ID χρησιμοποιείται ήδη από άλλο αυτοκίνητο
        if (getById(c.getId()) != null) {
            throw new IllegalArgumentException("Το ID '" + c.getId() + "' υπάρχει ήδη.");
        }
        // Έλεγχος αν η πινακίδα υπάρχει ήδη αγνοώντας κεφαλαία ή πεζά
        if (entities.values().stream().anyMatch(x -> x.getPlate().equalsIgnoreCase(c.getPlate()))) {
            throw new IllegalArgumentException("Η πινακίδα '" + c.getPlate() + "' υπάρχει ήδη.");
        }
        super.add(c.getId(), c); // Πρόσθήκη του αυτοκινλητου μέσω της μεθόδου add της api.Manager
        saveAll(); // Αποθήκευση των αλλαγών στο αρχείο
    }

    /**
     * Ενημερώνει τα στοιχεία ενός υπάρχοντος αυτοκινήτου.
     * Ελέγχει αν το αυτοκίνητο υπάρχει και αν η νέα πινακίδα δημιουργεί σύγκρουση με άλλο όχημα.
     * @param newCarData Το αντικείμενο με τα νέα στοιχεία.
     * @throws IllegalArgumentException εάν το όχημα δεν βρεθεί ή αν η πινακίδα ανήκει σε άλλο όχημα.
     */
    public void updateCar(Car newCarData) {
        Car oldCar = getById(newCarData.getId()); // Αναζήτηση του υπάρχοντος αυτοκινήτου
        // Αν δεν βρεθεί πετάμε σφάλμα
        if (oldCar == null) {
            throw new IllegalArgumentException("Σφάλμα: Το αυτοκίνητο που προσπαθείτε να ενημερώσετε δεν υπάρχει.");
        }
        // Έλεγχος αν η νέα πινακίδα ανήκει σε άλλο αυτοκίνητο
        boolean plateExists = entities.values().stream().anyMatch(c -> c.getId() != newCarData.getId() && c.getPlate().equalsIgnoreCase(newCarData.getPlate()));
        if (plateExists) {
            throw new IllegalArgumentException("Η πινακίδα '" + newCarData.getPlate() + "' υπάρχει ήδη σε άλλο αυτοκίνητο.");
        }

        super.update(newCarData.getId(), newCarData); // Ενημέρωση του αντικειμένου μέσω της update της api.Manager
        saveAll(); // Αποθήκευση των αλλαγών στο αρχείο
    }

    /**
     * Αναζητά αυτοκίνητα με βάση διάφορα κριτηρία.
     * Κάθε κριτήριο που είναι null αγνοείται.
     * @param brand Η μάρκα προς αναζήτηση.
     * @param plate Η πινακίδα κυκλοφορίας προς αναζήτηση.
     * @param model Το μοντέλο προς αναζήτηση.
     * @param color Το χρώμα προς αναζήτηση.
     * @param status Η κατάσταση προς αναζήτηση.
     * @return Μια λίστα με τα αυτοκίνητα που πληρούν όλα τα κριτήρια
     */
    public List<Car> searchCars(String brand, String plate, String model, String color, CarStatus status) {
        // Χρήση της μεθόδου search με lambda expression για φιλτράρισμα
        return search(c ->
                // Αν το κριτήριο είναι null  το αγνοούμε αλλιώς συγκρίνουμε τις τιμές.
                (brand == null || c.getBrand().equalsIgnoreCase(brand)) &&
                        (plate == null || c.getPlate().equalsIgnoreCase(plate)) &&
                        (model == null || c.getModel().equalsIgnoreCase(model)) &&
                        (color == null || c.getColor().equalsIgnoreCase(color)) &&
                        (status == null || c.getStatus() == status)
        );
    }

    /**
     * Επιστρέφει το σύνολο των αυτοκινήτων που είναι αποθηκευμένα στο σύστημα
     * @return Μια λίστα με όλα τα αυτοκίνητα.
     */
    public List<Car> getAllCars() {
        return getAll();
    }
}