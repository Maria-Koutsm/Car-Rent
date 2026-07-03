package gui;
import api.*;
import java.awt.*;
import javax.swing.*;

/**
 * Υλοποιεί το γραφικό περιβάλλον για τη διαδικασία εισόδου των χρηστών στην εφαρμογή.
 * Παρέχει πεδία εισαγωγής του username και του  password και ελέγχει
 * την εγκυρότητά τους
 *  @author Μαρία Κουτσμανή
 */
public class LoginGUI extends JFrame {
    // Πεδίο κειμένου για το username
    private JTextField usernameField;
    // Πεδίο κωδικού (κρύβει τους χαρακτήρες)
    private JPasswordField passwordField;
    // Τον χρησιμοποιούμε για να ανακτήσουμε το αντικείμενο EmployeeManager μετά το login
    private EmployeeManager employeeManager = EmployeeManager.getInstance();
    // Constructor της κλάσης LoginGUI
    public LoginGUI() {
        // Φορτώνουμε τους υπαλλήλους από το αρχείο,Αυτό είναι απαραίτητο πριν γίνει οποιοσδήποτε έλεγχος login
        employeeManager.load();
        setTitle("Σύνδεση Χρήστη"); // Τίτλος του παραθύρου
        setSize(350, 200); // Διαστάσεις του παραθύρου
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE); // Τερματισμός της εφαρμογής όταν κλείσει το παράθυρο
        setLocationRelativeTo(null); // Κεντράρισμα του παραθύρου στην οθόνη
        setResizable(false); // Απαγόρευση αλλαγής μεγέθους του παραθύρου
        JPanel panel = new JPanel(); // Δημιουργία panel που θα περιέχει όλα τα components
        // Χρήση GridLayout: 3 γραμμές, 2 στήλες, με κενά 10px
        panel.setLayout(new GridLayout(3, 2, 10, 10));
        panel.add(new JLabel("Όνομα χρήστη:")); // Δημιουργία και προσθήκη Label για το username
        usernameField = new JTextField(); // Δημιουργία πεδίου εισαγωγής username
        panel.add(usernameField); // Προσθήκη πεδίου εισαγωγής username
        panel.add(new JLabel("Κωδικός:")); // Δημιουργία και προσθήκη Label για τον κωδικό
        passwordField = new JPasswordField(); // Δημιουργία πεδίου εισαγωγής κωδικού
        panel.add(passwordField); // Προσθήκη πεδίου εισαγωγής κωδικού

        JButton loginButton = new JButton("Σύνδεση");// Δημιουργία κουμπιού σύνδεσης
        panel.add(loginButton);//Προσθήκη κουμπιού συνδεσεις
        // Κενό label για σωστή στοίχιση στο GridLayout
        panel.add(new JLabel(""));
        add(panel); // Προσθήκη του panel στο JFrame
        //  οταν πατηθεί το κουμπί συνδεσεις καλείται η μέθοδος loginUser()
        loginButton.addActionListener(e -> loginUser());
    }

    // Μέθοδος που εκτελείται όταν ο χρήστης πατήσει το κουμπί "Σύνδεση"
    private void loginUser() {
        String username = usernameField.getText().trim(); // Ανάκτηση του username και αφαίρεση περιττών κενών
        String password = String.valueOf(passwordField.getPassword()).trim(); // Μετατροπή του password από char[] σε String και αφαίρεση κενών
        // Έλεγχος εγκυρότητας χρήστη μέσω της Login.validateUser
        if (Login.validateUser(username, password)) {
            Employee emp = employeeManager.getByUsername(username); // Αν το login είναι επιτυχές βρίσκουμε τον Employee με βάση το username
            // Αν βρέθηκε ο υπάλληλος
            if (emp != null) {
                // Αποθηκεύουμε τον τρέχοντα χρήστη στο UserSession ετσι είναι διαθέσιμος σε όλη την εφαρμογή
                UserSession.getInstance().setCurrentUser(emp);
            }
            this.dispose(); // Κλείνουμε το παράθυρο login
            new StartPage(); // Δημιουργούμε τη σελίδα εκκίνησης της εφαρμογής
        } else {
            // Σε περίπτωση αποτυχίας login, εμφανίζεται μήνυμα σφάλματος
            JOptionPane.showMessageDialog(this, "Λάθος username ή κωδικός!", "Σφάλμα", JOptionPane.ERROR_MESSAGE);
        }
    }

}