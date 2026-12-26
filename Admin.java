package models;
/* SIOW PEI EN
 */
public class Admin extends User {

    public Admin(String username, String password, String name, String email, String phoneNumber) {
        super(username, password, name, email, phoneNumber, "Admin");
    }

    @Override
    public String toString() {
        return super.toString();
    }
    
}
