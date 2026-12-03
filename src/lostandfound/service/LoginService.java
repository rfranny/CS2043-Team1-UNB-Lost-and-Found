package lostandfound.service;

import lostandfound.model.User;
import lostandfound.repository.UserRepository;

public class LoginService {

    public static final String LOGIN_FAILED = "Incorrect email or password.";

    private final UserRepository repository;
    private User currentUser;

    public LoginService(UserRepository repository) {
    	
        if (repository == null) {
        	
            throw new IllegalArgumentException(
                "Repository cannot be null"
            );
            
        }

        this.repository = repository;
        
    }

    public User login(String email, String password) {
    	
        if (email == null || email.isBlank() || password == null || password.isEmpty()) {
            throw new IllegalArgumentException(LOGIN_FAILED);
        }

        User user = repository.findByEmail(email.trim());

        if (user == null || !PasswordHasher.matches(password, user.getSalt(), user.getPasswordHash())) {
            throw new IllegalArgumentException(LOGIN_FAILED);
        }

        currentUser = user;

        return user;
        
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public boolean isLoggedIn() {
        return currentUser != null;
    }

    public void logout() {
        currentUser = null;
    }
    
    public int requireCurrentUserId() {
    	
        if (currentUser == null || currentUser.getId() <= 0) {
            throw new IllegalStateException("A signed-in user with a database ID is required.");
        }
        
        return currentUser.getId();
        
    }
    
}