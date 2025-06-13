package it.uniroma3.siw.repository;

import java.util.Optional;

import org.springframework.data.repository.CrudRepository;

import it.uniroma3.siw.model.User;

public interface UserRepository extends CrudRepository<User , Long> {

	User findByUsername(String username);

	boolean existsByUsername(String username);
	  Optional<User> findByEmail(String email);
}
