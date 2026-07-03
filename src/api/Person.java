package api;

/**
 * Αναπαριστά έναν ανθρώπο στο σύστημα.
 * Αυτή η κλάση λειτουργεί ως γονική κλάση και περιέχει τις κοινές ιδιότητες που μοιράζονται όλa τα άτομα,
 * όπως το όνομα, το επίθετο και το email.
 * @author Μαρία Κουτσμανή
 */
public class Person {
    /** Το  ονομα του ατόμου. */
    protected String name;
    /** Το επίθετο του ατόμου*/
    protected  String surname;
    /** το email του ατόμου*/
    protected String email;

    /**
     * Αρχικοποιεί ένα νέο αντικείμενο Person με τις βασικές πληροφορίες.
     * @param name Το όνομα του ατόμου.
     * @param surname Το επίθετο του ατόμου
     * @param email Το email του ατόμου.
     */
    public  Person(String name,String surname,String email){
        this.surname=surname;
        this.email=email;
        this.name=name;
    }

    /**
     * Επιστρέφει το όνομα του ατόμου
     * @return Το όνομα του ατόμου.
     */
    public String getName() {return name;}

    /**
     * Επιστρέφει το επίθετο του ατόμου
     * @return το επίθετο του ατόμου
     */
    public String getSurname(){return surname;}

    /**
     * Επιστρέφει το email του ατόμου
     * @return Το email του ατόμου
     */
    public String getEmail() {return email;}

    /**
     * Ενημερώνει το όνομα του ατόμου
     * @param name Το νέο όνομα
     */
    public void setName(String name) {this.name = name;}

    /**
     * Ενημερώνει το email του ατόμου
     * @param email Το νέο email
     */
    public void setEmail(String email) {this.email = email;}

    /**
     * Ενημερώνει το επίθετο του ατόμου
     * @param surname το νέο επίθετο
     */
    public void setSurname(String surname) {this.surname = surname;}
}
