package lostandfound.model;

public class User {

    private final String name;
    private final String email;
    private final String salt;
    private final String passwordHash;
    private final int id;

    public User(String name, String email, String salt, String passwordHash) {
        this(0, name, email, salt, passwordHash);
    }

    public User(int id, String name, String email, String salt, String passwordHash) {
    	
        this.id = id;
        this.name = name;
        this.email = email;
        this.salt = salt;
        this.passwordHash = passwordHash;
        
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getSalt() {
        return salt;
    }

    public String getPasswordHash() {
        return passwordHash;
    }
    
}
