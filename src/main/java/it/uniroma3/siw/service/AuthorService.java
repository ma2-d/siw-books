package it.uniroma3.siw.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import it.uniroma3.siw.model.Author;
import it.uniroma3.siw.repository.AuthorRepository;

@Service
public class AuthorService {

	  @Autowired private AuthorRepository authorRepository;

	  public List<Author> getAllAuthors() {
	    return (List<Author>) authorRepository.findAll();
	  }
	  public List<Author> searchByName(String keyword) {
	        return authorRepository.findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCase(keyword, keyword);
	    }

	  public Author getAuthorById(Long id) {
	    return authorRepository.findById(id).orElse(null);
	  }

	  public Author saveAuthor(Author author) {
	    return authorRepository.save(author);
	  }

	  public void deleteAuthor(Long id) {
	    authorRepository.deleteById(id);
	  }
	  public List<Author> findAllOrderedByLastName() {
		    return authorRepository.findAllOrderedByLastNameDistinct();
		}

	    public Author findById(Long id) {
	        return authorRepository.findById(id).orElse(null);
	    }
	    public void update(Author updatedAuthor) {
	        Author existingAuthor = authorRepository.findById(updatedAuthor.getId()).orElse(null);
	        if (existingAuthor != null) {
	            existingAuthor.setFirstName(updatedAuthor.getFirstName());
	            existingAuthor.setLastName(updatedAuthor.getLastName());
	            existingAuthor.setBirthDate(updatedAuthor.getBirthDate());
	            existingAuthor.setDeathDate(updatedAuthor.getDeathDate());
	            existingAuthor.setNationality(updatedAuthor.getNationality());
	            existingAuthor.setImageUrl(updatedAuthor.getImageUrl());

	            authorRepository.save(existingAuthor);
	        }
	    
	    } 
	    
}
