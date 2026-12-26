package models;
/* SIOW PEI EN
 */
public class UserService {
    private User[] userList=new User[500];
    private int numOfUsers = 0;
    
    public boolean register(User user){
        if (user == null) {
            System.out.println("Registration failed: user is null.");
            return false;
        }
        String username = user.getUsername() == null ? "" : user.getUsername().trim();
        if (username.isEmpty()) {
            System.out.println("Registration failed: username cannot be blank.");
            return false;
        }
        if (findUserByUsername(username) != null) {
            System.out.println("Registration failed: username already exists.");
            return false;
        }
        if (numOfUsers < userList.length){
            userList[numOfUsers]=user;
            numOfUsers++;
            System.out.println("User registered successfully!");
            return true;
        }
        System.out.println("User list is full!");
        return false;
    }

     // ================= LOGIN =================
    public User login(String username, String password) {

        for (int i = 0; i < numOfUsers; i++) {
            if (userList[i].getUsername().equals(username) && userList[i].getPassword().equals(password)) {
                return userList[i];
            }
        }
        return null;
    }
    
    public User[] getAllUsers() {
        return userList;
    }

    public User findUserByUsername(String username) {
        for (int i = 0; i < numOfUsers; i++) {
            if (userList[i] != null && userList[i].getUsername().equalsIgnoreCase(username)) {
                return userList[i];
            }
        }
        return null;
    }
    // Add to UserService.java
    public void loadSampleUsers() {
        System.out.println("Loading sample users...");
        
        // Landlords
        register(new Landlord("john", "123", "John Smith", "john@email.com", "012-3456789"));
        register(new Landlord("sarah", "123", "Sarah Johnson", "sarah@email.com", "012-3456790"));
        register(new Landlord("mike", "123", "Mike Brown", "mike@email.com", "012-3456791"));
        
        // Agents
        register(new Agent("alice", "123", "Alice Wong", "alice@email.com", "012-3456792"));
        register(new Agent("bob", "123", "Bob Lee", "bob@email.com", "012-3456793"));
        
        // Tenants
        register(new Tenant("tom", "123", "Tom Davis", "tom@email.com", "012-3456794"));
        register(new Tenant("lisa", "123", "Lisa Chen", "lisa@email.com", "012-3456795"));
        register(new Tenant("david", "123", "David Kim", "david@email.com", "012-3456796"));
        register(new Tenant("emma", "123", "Emma Wilson", "emma@email.com", "012-3456797"));
        
        // Admin
        register(new Admin("admin", "admin123", "System Admin", "admin@system.com", "012-3456798"));
        
        
    }

}
