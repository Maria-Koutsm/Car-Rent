package api;

/**
 * Αναπαριστά ένα αυτοκίνητο στο σύστημα ενοικιάσεων.
 * Αυτή η κλάση αποθηκεύει όλες τις πληροφορίες που σχετίζονται με ένα συγκεκριμένο όχημα.
 * @author Παναγιώτα Πανώρα
 */
public class Car {
    /** Το αναγνωριστικό του αυτοκινήτου */
    private int id;
    /** Η πινακίδα κυκλοφορίας του αυτοκινήτου */
    private String plate;
    /** Η μάρκα του αυτοκινήτου */
    private String brand;
    /** Ο τύπος του αυτοκινήτου */
    private String type;
    /** Το μοντέλο του αυτοκινήτου  */
    private String model;
    /** Το έτος κατασκευής του αυτοκινήτου*/
    private int year;
    /** Το χρώμα του αυτοκινήτου */
    private String color;
    /** Η τρέχουσα κατάσταση του αυτοκινήτου (Διαθέσιμο ή Ενοικιασμένο) */
    private CarStatus status;

    /**
     * Κατασκευάζει ένα νέο αντικείμενο Car με τις καθορισμένες λεπτομέρειες.
     * @param id Το μοναδικό αναγνωριστικό για το αυτοκίνητο
     * @param plate Η πινακίδα κυκλοφορίας του αυτοκινήτου
     * @param brand Η μάρκα του αυτοκινήτου
     * @param type Ο τύπος του αυτοκινήτου
     * @param model Το μοντέλο του αυτοκινήτου
     * @param year Το έτος κατασκευής του αυτοκινήτου
     * @param color Το χρώμα του αυτοκινήτου
     * @param status Η τρέχουσα κατάσταση του αυτοκινήτου (Διαθέσιμο ή Ενοικιασμένο)
     */
    public Car(int id, String plate, String brand, String type, String model, int year, String color, CarStatus status) {
        this.id = id;
        this.plate = plate;
        this.brand = brand;
        this.type = type;
        this.model = model;
        this.year = year;
        this.color = color;
        this.status = status;
    }

    /**
     * Επιστρέφει το μοναδικό αναγνωριστικό του αυτοκινήτου
     * @return Το ID του αυτοκινήτου.
     */
    public int getId() {
        return id;
    }

    /**
     * Επιστρέφει την πινακίδα κυκλοφορίας του αυτοκινήτου
     * @return την πινακίδα του αυτοκινήτου
     */
    public String getPlate() {
        return plate;
    }

    /**
     * Επιστρέφει τη μάρκα του αυτοκινήτου
     * @return τη μάρκα του αυτοκινήτου
     */
    public String getBrand() {
        return brand;
    }

    /**
     * Επιστρέφει τον τύπο του αυτοκινήτου
     * @return τον τύπο του αυτοκινήτου
     */
    public String getType() {
        return type;
    }

    /**
     * Επιστρέφει το μοντέλο του αυτοκινήτου
     * @return το μοντέλο του αυτοκινήτου
     */
    public String getModel() {
        return model;
    }

    /**
     * Επιστρέφει το έτος κατασκευής του αυτοκινήτου
     * @return το έτος κατασκευής
     */
    public int getYear() {
        return year;
    }

    /**
     * Επιστρέφει το χρώμα του αυτοκινήτου
     * @return το χρώμα του αυτοκινήτου
     */
    public String getColor() {
        return color;
    }

    /**
     * Επιστρέφει την τρέχουσα κατάσταση του αυτοκινήτου
     * @return την κατάσταση του αυτοκινήτου
     */
    public CarStatus getStatus() {
        return status;
    }

    /**
     * Ορίζει το μοναδικό αναγνωριστικό για το αυτοκίνητο.
     * @param id Το νέο ID.
     */
    public void setId(int id) {
        this.id = id;
    }

    /**
     * Ορίζει την πινακίδα κυκλοφορίας για το αυτοκίνητο.
     * @param plate Η νέα πινακίδα κυκλοφορίας.
     */
    public void setPlate(String plate) {
        this.plate = plate;
    }

    /**
     * Ορίζει τη μάρκα για το αυτοκίνητο.
     * @param brand Η νέα μάρκα.
     */
    public void setBrand(String brand) {
        this.brand = brand;
    }

    /**
     * Ορίζει τον τύπο για το αυτοκίνητο.
     * @param type Ο νέος τύπος.
     */
    public void setType(String type) {
        this.type = type;
    }

    /**
     * Ορίζει το μοντέλο για το αυτοκίνητο.
     * @param model Το νέο μοντέλο.
     */
    public void setModel(String model) {
        this.model = model;
    }

    /**
     * Ορίζει το έτος κατασκευής για το αυτοκίνητο.
     * @param year Το νέο έτος.
     */
    public void setYear(int year) {
        this.year = year;
    }

    /**
     * Ορίζει το χρώμα για το αυτοκίνητο.
     * @param color Το νέο χρώμα.
     */
    public void setColor(String color) {
        this.color = color;
    }

    /**
     * Ορίζει την κατάσταση για το αυτοκίνητο.
     * @param status Η νέα κατάσταση.
     */
    public void setStatus(CarStatus status) {
        this.status = status;
    }

    /**
     * Επιστρέφει μια αναπαράσταση του αντικειμένου Car σε μορφή String,
     * κατάλληλη για εμφάνιση στο UI.
     * @return Ένα String με το ID, τη μάρκα και το μοντέλο του αυτοκινήτου.
     */
    @Override
    public String toString() {
        return getId() + " - " + getBrand() + " " + getModel();
    }
}

