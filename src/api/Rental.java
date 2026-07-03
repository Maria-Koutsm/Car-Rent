package api;

/**
 * Αναπαριστά μια ενοικίαση αυτοκινήτου.
 * Αυτή η κλάση συνδέει ένα {@link Car} με έναν {@link Customer},
 * καταγράφοντας τη χρονική διάρκεια της ενοικίασης και τον υπάλληλο που την πραγματοποίησε {@link Employee}.
 * @author Μαρία Κουτσμανή
 */

public class Rental {
    /** Ο μοναδικός κωδικός ενοικίασης */
    private int rentalId;
    /** το αυτοκίνητο που θέλει να νοικιάσει ο πελάτης */
    private Car car;
    /** ο πελάτης που θέλει να νοικιάσει το αυτοκίνητο*/
    private Customer customer;
    /** Η ημερομινία έναρξης της ενοικίασης */
    private String startDate;
    /** Η ημερομηνία λήξης της ενοικίασης */
    private String finishDate;
    /** Ο υπάλληλος που υλοποιεί την ενοικίαση*/
    private Employee employee;
    /** Η τρέχουσα κατάσταση της ενοικίασης */
    private RentalStatus status;

    /**
     * Κατασκευάζει ένα νέο αντικείμενο Rental.
     * @param rentalId Το μοναδικό αναγνωριστικό για αυτή την ενοικίαση.
     * @param car Το αυτοκίνητο που ενοικιάζεται.
     * @param customer Ο πελάτης που ενοικιάζει το αυτοκίνητο.
     * @param startDate Η ημερομηνία έναρξης της περιόδου ενοικίασης
     * @param finishDate Η ημερομηνία λήξης της περιόδου ενοικίασης
     * @param employee Ο υπάλληλος που επεξεργάστηκε την ενοικίαση.
     * @param status Η τρέχουσα κατάσταση της ενοικίασης
     */
    public Rental(int rentalId, Car car, Customer customer, String startDate, String finishDate, Employee employee, RentalStatus status) {
        this.rentalId = rentalId;
        this.car = car;
        this.customer = customer;
        this.startDate = startDate;
        this.finishDate = finishDate;
        this.employee = employee;
        this.status = status;
    }

    /**
     * Επιστρέφει τον κωδικό ενοικίασης
     * @return τον κωδικό ενοικίασης
     */
    public int getRentalId() {
        return rentalId;
    }

    /**
     * Επιστρέφει το ενοικιαζόμενο αυτοκίνητο
     * @return το ενοικιαζόμενο αυτοκίνητο
     */
    public Car getCar() {
        return car;
    }

    /**
     * Επιστρέφει τον πελάτη που νοικίαζει το αυτοκίνητο
     * @return Τον πελάτη που σχετίζεται με αυτή την ενοικίαση.
     */
    public Customer getCustomer() {
        return customer;
    }
    /**
     * Επιστρέφει την ημερομινία έναρξης της ενοικίασης
     * @return την ημερομινία έναρξης
     */

    public String getStartDate() {
        return startDate;
    }

    /**
     * Επιστρέφει την ημερομινία λήξης της ενοικίασης
     * @return την ημερομινία λήξης
     */

    public String getFinishDate() {
        return finishDate;
    }

    /**
     * Επιστρέφει τον υπάλληλο που πραγματοποίησε την ενοικίαση
     * @return  Τον υπάλληλο που επεξεργάστηκε την ενοικίαση
     */
    public Employee getEmployee() {
        return employee;
    }

    /** Επιστρέφει την τρέχουσα κατάσταση της ενοικίασης
     * @return Η τρέχουσα κατάσταση της ενοικίασης
     */
    public RentalStatus getStatus() {
        return status;
    }

    /**
     * Ενημερώνει την κατάσταση της ενοικίασης
     * @param status Η νέα κατάσταση της ενοικίασης
     */
    public void setStatus(RentalStatus status) {
        this.status = status;
    }

    /**
     * Ορίζει την ημερομηνία λήξης της ενοικίασης
     * @param finishDate Η νέα ημερομηνία λήξης της ενοικίασης
     */
    public void setFinishDate(String finishDate) {
        this.finishDate = finishDate;
    }

    /**
     * Επιστρέφει μια περιγραφή της ενοικίασης
     * Περιλαμβάνει το ID, την πινακίδα του αυτοκινήτου, το όνομα του πελάτη και το χρονικό διάστημα ενοικίασης.
     * @return Μια συμβολοσειρά με τις πληροφορίες ενοικίασης.
     */
    @Override
    public String toString() {
        return String.format("Rental[ID: %d, Car: %s, Customer: %s, Period: %s to %s]",
                rentalId, car.getPlate(), customer.getName(), startDate, finishDate);
    }
}

