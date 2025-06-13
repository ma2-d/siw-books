package it.uniroma3.siw.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import it.uniroma3.siw.model.Book;
import it.uniroma3.siw.repository.BookRepository;
import jakarta.persistence.EntityNotFoundException;

@Service
public class BookService {

	 @Autowired private BookRepository bookRepository;

	  public List<Book> getAllBooks() {
	    return (List<Book>) bookRepository.findAll();
	  }

	  public Book getBookById(Long id) {
	    return bookRepository.findById(id).orElse(null);
	  }

	  public Book saveBook(Book book) {
	    return bookRepository.save(book);
	  }

	  public void deleteBook(Long id) {
	    bookRepository.deleteById(id);
	  }
	   public Book findById(Long id) {
	        return bookRepository.findById(id)
	            .orElseThrow(() -> new EntityNotFoundException("Book not found with id " + id));
	    }
	}

