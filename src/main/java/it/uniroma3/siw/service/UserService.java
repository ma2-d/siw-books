package it.uniroma3.siw.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import it.uniroma3.siw.model.User;
import it.uniroma3.siw.repository.UserRepository;

@Service
public class UserService {
	  @Autowired private UserRepository userRepository;

	  public User getUserByUsername(String username) {
	    return userRepository.findByUsername(username);
	  }
	  public User getUserById(Long id) {
	        return userRepository.findById(id).orElse(null);
	    }

	    public User saveUser(User user) {
	        return userRepository.save(user);
	    }

	    public boolean existsByUsername(String username) {
	        return userRepository.existsByUsername(username);
	    }
	    public User getUserByEmail(String email) {
	        return userRepository.findByEmail(email).orElse(null);
	    }
	    public User findById(Long id) {
	        return userRepository.findById(id).orElse(null);
	    }

}
