package it.uniroma3.siw.repository;

import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;

import it.uniroma3.siw.model.Author;

public interface AuthorRepository  extends CrudRepository <Author , Long> {
	@Query("SELECT DISTINCT a FROM Author a ORDER BY a.lastName ASC")
	List<Author> findAllOrderedByLastNameDistinct();
	boolean existsByFirstNameAndLastName(String firstName, String lastName);
	Author findByFirstNameAndLastName(String firstName, String lastName);
	List<Author> findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCase(String firstName, String lastName);
}
