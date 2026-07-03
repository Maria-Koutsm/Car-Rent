package api;

import java.util.ArrayList;
import java.util.List;

/**
 * Διαχειρίζεται της ενοικιάσεις του προγράμματος
 * Επεκτείνει την {@link Manager} για τον χειρισμό των ενοικιάσεων,
 * συνδέοντας τα δεδομένα των αυτοκινήτων, των πελατών και των υπαλλήλων
 * Υλοποιεί την λογική για τη διαδικασία ενοικίασης και επιστροφής ενός αυτοκινήτου
 *  @author Μαρία Κουτσμανή, Παναγίωτα Πανώρα
 */
public class RentalManager extends Manager<Rental> {
    /** Διαχειριστής αυτοκινήτων για τον έλεγχο διαθεσιμότητας και αλλαγή κατάστασης. */
    private CarManager carManager;
    /** Διαχειριστής πελατών για την ταυτοποίηση μέσω ΑΦΜ. */
    private CustomerManager customerManager;
    /** Διαχειριστής υπαλλήλων για την καταγραφή του υπεύθυνου της ενοικίασης. */
    private EmployeeManager employeeManager;

    /**
     * Κατασκευάζει έναν RentalManager και συνδέει τους απαραίτητους managers που απαιτούνται για τη δημιουργία μιας πλήρους ενοικίασης
     * @param carMgr Το στιγμιότυπο για τη διαχείριση αυτοκινήτων.
     * @param custMgr Το στιγμιότυπο για τη διαχείριση πελατών.
     * @param empMgr Το στιγμιότυπο για τη διαχείριση υπαλλήλων.
     */
    public RentalManager(CarManager carMgr, CustomerManager custMgr, EmployeeManager empMgr) {
        super("Files/rental.csv");
        this.carManager = carMgr;
        this.customerManager = custMgr;
        this.employeeManager = empMgr;
    }

    /**
     * Μετατρέπει μια γραμμή κειμένου του αρχείου σε αντικείμενο {@link Rental}.
     * Η μέθοδος βρίσκει τα αντικείμενα Car, Customer, Employee χρησιμοποιώντας τα IDs που διαβάζει από τη γραμμή
     * @param line Η γραμμή από το αρχείο rental.csv προς ανάλυση
     * @return Ένα αντικείμενο Rental ή null αν τα δεδομένα είναι λάθος
     */
    @Override
    protected Rental parse(String line) {
        // Παράλειψη κεφαλίδας ή κενής γραμμής
        if (line.startsWith("RentalID") || line.isEmpty())
            return null;
        try {
            String[] parts = line.split(","); // χωρίζω την γραμμή σε κομμάτια με βάση το κόμμα
            //Ελέγχει αν η γραμμή χωρίζεται σε ακριβώς 7 πεδία
            if (parts.length != 7) {
                //Αν τα πεδία δεν είναι 7 βγάζω μηνυμα σφάλματος
                System.err.println("Λανθασμένος αριθμός πεδίων:" + line);
                return null;
            }
            // Τα δεδομένα του αρχείου είναι αποθηκευμένα με την μορφή: RentalID,CarID,CustomerAFM,StartDate,EndDate,EmployeeUsername,status
            int rentalId = Integer.parseInt(parts[0]); // Στη στήλη 0 είναι αποθηκευμένο το ID της ενοικίασης
            int carId = Integer.parseInt(parts[1]); // Στη στήλη 1 είναι αποθηκευμένο το ID του αυτοκινήτου που εχει νοικιαστεί
            int customerAfm = Integer.parseInt(parts[2]); //Στη στήλη 2 είναι αποθηκευμένο το ΑΦΜ του πελάτη
            String start = parts[3]; //Στη στήλη 3 είναι αποθηκευμένη η ημερομηνία εναρξης της ενοικίασης
            String end = parts[4]; //Στη στήλη 4 είναι αποθηκευμένη η ημερομηνία λήξης της ενοικίασης
            String empUsername = parts[5]; //Στη στήλη 5 είναι αποθηκευμένο το username του υπαλήλου που έκανε την ενοικίαση
            String statusRaw = parts[6].trim().toUpperCase(); //Στη στήλη 6 είναι αποθηκευμένη η τρέχουσα κατάσταση του αυτοκινήτου
            RentalStatus status;
            try {
                //Ταυτιση της τρέχουσας καταστασης που διαβάστηκε απο το αρχείο με το Enum
                status = RentalStatus.valueOf(statusRaw);
            } catch (IllegalArgumentException e) {
                // Χειρισμός περίπτωσης που στο αρχείο υπάρχουν ελληνικές λέξεις αντί για τα ονόματα του Enum
                if (statusRaw.equals("ΕΝΕΡΓΉ")) {
                    status = RentalStatus.CURRENT;
                } else if (statusRaw.equals("ΟΛΟΚΛΗΡΩΜΈΝΗ")) {
                    status = RentalStatus.OLD;
                } else {
                    // Αν η τιμή είναι άγνωστη ορίζεται ως OLD για να μην κολλήσει το πρόγαρμμα
                    System.err.println("Άγνωστη τιμή κατάστασης: " + parts[6] + ". Προεπιλογή σε OLD.");
                    status = RentalStatus.OLD;
                }
            }
            Car car = carManager.getById(carId); // Παίρνω το αυτοκίνητο με βάση το ID
            Customer customer = customerManager.getById(customerAfm); // Παιρνω τον πελάτη με βάση του ΑΦΜ του
            Employee employee = employeeManager.getByUsername(empUsername); // Παίρνω τον υπάλληλο που έκανε την ενοικίαση με βάση του username
            // Ελεγχος αν το αυτοκίνητο υπάρχει
            if (car == null) {
                System.err.println("Σφάλμα στην ενοικίαση " + rentalId + ": Το αυτοκίνητο με ID " + carId + "δεν βρέθηκε");
                return null;
            }
            // Ελεγχος αν ο πελάτης υπάρχει
            if (customer == null) {
                System.err.println("Σφάλμα στην ενοικίαση " + rentalId + ": Ο πελάτης με ΑΦΜ " + customerAfm + "δεν βρέθηκε");
                return null;
            }
            // Ελεγχος αν ο υπάλληλος υπάρχει
            if (employee == null) {
                System.err.println("Σφάλμα στην ενοικίαση  " + rentalId + ": Ο υπάλληλος με όνομα χρήστη " + empUsername + "δεν βρέθηκε");
                return null;
            }
            //Δημιουργώ και επιστρέφω το αντικείμενο της ενοικίασης
            return new Rental(rentalId, car, customer, start, end, employee, status);
        } catch (Exception e) {
            // Εμφάνιση μηνύματος για οποιδήποτε σφάλμα
            System.err.println("Σφάλμα στη γραμμή: " + line + " -> " + e.getMessage());
            return null;
        }
    }

    /**
     * Μετατρέπει ένα αντικείμενο ενοικίασης σε μορφή String για αποθήκευση.
     * @param r Το αντικείμενο της ενοικίασης.
     * @return Μια γραμμή κειμένου με τα IDs και τα στοιχεία της ενοικίασης.
     */
    @Override
    protected String serialize(Rental r) {
        return r.getRentalId() + "," + r.getCar().getId() + "," + r.getCustomer().getAfm() + "," + r.getStartDate() + "," +
                r.getFinishDate() + "," + r.getEmployee().getUsername() + "," + r.getStatus().name();
    }

    /**
     * Εξάγει το μοναδικό αναγνωριστικό της ενοικίασης.
     * @param r η ενοικίαση για την οποία θέλω το ID
     * @return Το ID της ενοικίασης
     */
    @Override
    protected int extractId(Rental r) {
        return r.getRentalId();
    }

    /**
     *  Επιστρέφει την επικεφαλίδα  για το αρχείο των ενοικιάσεων.
     *  @return Η επικεφαλίδα για το αρχείο με τις ενοικιάσεις.
     */
    @Override
    protected String getHeader() {
        return "RentalID,CarID,CustomerAFM,StartDate,EndDate,EmployeeUsername,status";
    }

    /**
     * Πραγματοποιεί μια νέα ενοικίαση αυτοκινήτου.
     * Ελέγχει αν το αυτοκίνητο είναι διαθέσιμο, υπολογίζει αυτόματα το επόμενο ID,
     * αλλάζει την κατάσταση του αυτοκινήτου σε RENTED και ενημερώνει τα αρχεία.
     * @param car Το αυτοκίνητο προς ενοικίαση.
     * @param customer Ο πελάτης που νοικιάζει.
     * @param startDate Ημερομηνία έναρξης.
     * @param finishDate Ημερομηνία λήξης.
     * @param employee Ο υπάλληλος που εκτελεί την ενοικίαση.
     * @throws IllegalArgumentException Εάν κάποιο όρισμα είναι null.
     * @throws IllegalStateException Εάν το αυτοκίνητο δεν είναι σε κατάσταση AVAILABLE.
     */
    public void rentCar(Car car, Customer customer, String startDate, String finishDate, Employee employee) {
        if (car == null) // Έλεγχος αν υπάρχει το αυτοκίνητο,δηλαδή είναι διαφορο απο null
            throw new IllegalArgumentException("Το αντικείμενο του αυτοκινήτου δεν μπορεί να είναι null.");
        if (customer == null) // Έλεγχος αν υπάρχει ο πελάτης,δηλαδή είναι διαφορος απο null
            throw new IllegalArgumentException("Το αντικείμενο του πελάτη δεν μπορεί να είναι null.");
        if (employee == null) // Έλεγχος αν υπάρχει ο υπάλληλος,δηλαδή είναι διαφορος απο null
            throw new IllegalArgumentException("Το αντικείμενο του υπαλλήλου δεν μπορεί να είναι null.");
        // Ελεγχος αν το αυτοκίνητο είναι διαθέσιμο ή έχει νοικιαστεί
        if (car.getStatus() != CarStatus.AVAILABLE) {
            throw new IllegalStateException("Το αυτοκίνητο με πινακίδα '" + car.getPlate() + "' δεν είναι διαθέσιμο.");
        }
        int maxId = 0; // αρχικοποιώ το ID σε 0
        // Διατρέχουμε όλα τα IDs που υπάρχουν ήδη
        for (Integer id : entities.keySet()) {
            if (id > maxId) {
                maxId = id; // Αν βρούμε μεγαλύτερο ID, το κρατάμε
            }
        }
        int nextId = maxId + 1; // Το επόμενο ID θα είναι το μέγιστο + 1
        //Δημιουργεί την ενοικίαση
        Rental newRental = new Rental(nextId, car, customer, startDate, finishDate, employee, RentalStatus.CURRENT);

        car.setStatus(CarStatus.RENTED);// Ενημερώνει την κατάσταση του αυτοκινήτου σε ενοικιασμένο
        carManager.saveAll();// Ενημερώνει το αρχείο στο οποίο βρίσκονται τα αυτοκίνητα
        add(newRental.getRentalId(), newRental);// Αποθηκεύει την ενοικίαση στη λίστα με τις ενοικιάσεις
        saveAll(); // Γράφει την ενοικίαση στο αρχείο των ενοικιάσεων
    }

    /**
     * Ολοκληρώνει την επιστροφή ενός αυτοκινήτου με έλεγχο και ενημέρωση της ημερομηνίας επιστροφής.
     * @param rentalId Το ID της ενοικίασης.
     * @param newFinishDateStr Η νέα ημερομηνία επιστροφής
     * @throws IllegalArgumentException Εάν η ημερομηνία είναι πριν την έναρξη ή σε λάθος μορφή.
     */
    public void returnCar(int rentalId, String newFinishDateStr) {
        Rental rental = getById(rentalId); // Παίρνω την ενοικίαση με το συγκεκριμένο ID
        // Ελέγχος για το αν υπάρχει η ενοικίαση δηλαδή είναι διαφορη του null
        if (rental == null) {
            // Αν δεν βρεθει βγάζουμε σφάλμα
            throw new IllegalStateException("Η ενοικίαση δεν βρέθηκε.");
        }
        // Ελεγχος για το αν η ενοικίαση έχει ολοκληρωθεί
        if (rental.getStatus() == RentalStatus.OLD) {
            throw new IllegalStateException("Αυτή η ενοικίαση έχει ήδη ολοκληρωθεί.");
        }
        try {
            // Ορισμός του προτύπου ημερομηνίας
            java.time.format.DateTimeFormatter formatter = java.time.format.DateTimeFormatter.ofPattern("d-M-yyyy");
            //Μετατροπή της ημερομηνίας έναρξης σε αντικείμενο LocalDate για σύγκριση
            java.time.LocalDate startDate = java.time.LocalDate.parse(rental.getStartDate(), formatter);
            // Μετατροπή της νέας ημερομηνίας επιστροφής σε LocalDate
            java.time.LocalDate newFinishDate = java.time.LocalDate.parse(newFinishDateStr, formatter);
            //Ελεγχος αν η επιστροφή προηγείται της έναρξης
            if (newFinishDate.isBefore(startDate)) {
                throw new IllegalArgumentException("Η ημερομηνία λήξης δεν μπορεί να είναι πριν την ημερομηνία έναρξης.");
            }
            rental.setFinishDate(newFinishDateStr); // Ενημέρωση της ημερομηνιας επιστροφής του αντικείμενου rental
        } catch (java.time.format.DateTimeParseException e) {
            // Διαχείριση σφάλματος αν ο χρήστης πληκτρολογήσει λάθος μορφή ημερομηνίας
            throw new IllegalArgumentException("Μη έγκυρη μορφή ημερομηνίας. Παρακαλώ χρησιμοποιήστε ΗΗ-ΜΜ-ΕΕΕΕ.");
        }
        Car car = rental.getCar(); // Παίρνω το αυτοκίνητο που αντιστοιχεί στην ενοικίαση
        // Ελεγχος για το αν το αυτοκίνητο είναι ήδη διαθέσιμο
        if (car.getStatus() == CarStatus.AVAILABLE) {
            throw new IllegalStateException("Το αυτοκίνητο είναι ήδη 'Διαθέσιμο'.");
        }
        car.setStatus(CarStatus.AVAILABLE); // Ενημερώνει την κατάσταση του αυτοκινήτου σε διαθέσιμο
        carManager.saveAll(); // Ενημερώνει το αρχείο στο οποίο βρίσκονται τα αυτοκίνητα
        rental.setStatus(RentalStatus.OLD); // Η ενοικίαση μπαίνει στο ιστορικό
        saveAll(); // Ενημερώνει το αρχείο των ενοικιάσεων
    }

    /**
     * Αναζητά όλες τις ενοικιάσεις ενός συγκεκριμένου πελάτη.
     * @param customerAfm Το ΑΦΜ του πελάτη.
     * @return Λίστα με τις ενοικιάσεις του πελάτη.
     */
    public List<Rental> getRentalsByCustomer(int customerAfm) {
        List<Rental> result = new ArrayList<>(); // Φτιάχνει μια κενή λίστα για να βάλουμε τις ενοικιάσεις του πελάτη
        // Ψαχνει σε όλες τις ενοικιάσεις να βρει ποιες έκανε ο συγκεκριμένος πελάτης
        for (Rental r : entities.values()) {
            //  Ελέγχουμε αν το ΑΦΜ του πελάτη σε αυτή την ενοικίαση είναι ίσο με το customerAfm
            if (r.getCustomer().getAfm() == customerAfm) {
                result.add(r); // Αν το ΑΦΜ ταιριάζει, πρόσθεσε την ενοικίαση στη λίστα
            }
        }
        return result; // Επιστρέφει τη λίστα με με τις ενοικιάσεις του πελάτη
    }

    /**
     * Αναζητά όλες τις ενοικιάσεις ενός συγκεκριμένου αυτοκινήτου.
     * @param carId Το ID του αυτοκινήτου.
     * @return Λίστα με το ιστορικό ενοικιάσεων του οχήματος.
     */
    public List<Rental> getRentalsByCar(int carId) {
        List<Rental> result = new ArrayList<>(); // Φτιάχνει μια κενή λίστα για να βάλουμε τις ενοικιάσεις του αυτοκινήτου
        // Ψαχνει σε όλες τις ενοικιάσεις να βρει ποιες έγιναν για το συγκεκριμένο αυτοκίνητο
        for (Rental r : entities.values()) {
            //  Ελέγχουμε αν το ID του αυτοκινήτου σε αυτή την ενοικίαση είναι ίσο με το carId
            if (r.getCar().getId() == carId) {
                result.add(r); // Αν ταιριάζει, προσθέτουμε την ενοικίαση στη λίστα
            }
        }
        return result; // Επιστρέφει τη λίστα με με τις ενοικιάσεις του οχήματος
    }
}