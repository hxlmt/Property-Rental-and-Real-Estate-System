package models;
/* SIOW PEI EN
 */
public class Agent extends User {

    public Agent(String username, String password, String name, String email, String phoneNumber) {
        super(username, password, name, email, phoneNumber, "Agent");
    }

    @Override
    public String toString() {
        return super.toString();
    }
    
}