package models;
/* SIOW PEI EN
 */
public class Tenant extends User{

    public Tenant(String username, String password, String name, String email, String phoneNumber) {
        super(username, password, name, email, phoneNumber, "Tenant");
    }

    @Override
    public String toString() {
        return super.toString();
    }
    
}
