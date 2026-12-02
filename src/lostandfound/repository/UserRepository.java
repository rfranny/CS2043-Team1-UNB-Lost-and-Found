package lostandfound.repository;

import java.util.ArrayList;
import java.util.List;

import lostandfound.model.User;

public class UserRepository {

    private final List<User> users;

    public UserRepository() {
        users = new ArrayList<>();
    }

    public void save(User user) {
    	
        if (user == null) {
            throw new IllegalArgumentException("User cannot be null");
        }

        if (existsByEmail(user.getEmail())) {
            throw new IllegalArgumentException("Email already registered");
        }

        users.add(user);
        
    }

    public User findByEmail(String email) {
    	
        for (User user : users) {
        	
            if (user.getEmail().equalsIgnoreCase(email)) {
                return user;
            }
            
        }

        return null;
        
    }

    public boolean existsByEmail(String email) {
        return findByEmail(email) != null;
    }

    public int count() {
        return users.size();
    }
    
}
