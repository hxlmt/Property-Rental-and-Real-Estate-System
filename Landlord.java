package models;
/* SIOW PEI EN
 */
public class Landlord extends User{
    public Landlord(String username, String password, String name, String email, String phoneNumber) {
        super(username, password, name, email, phoneNumber, "Landlord");
    }

    @Override
    public String toString() {
        return super.toString();
    }
    
}
