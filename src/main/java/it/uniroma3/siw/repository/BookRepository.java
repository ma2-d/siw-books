package it.uniroma3.siw.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.repository.CrudRepository;

import it.uniroma3.siw.model.Book;

public interface BookRepository extends CrudRepository<Book , Long> {
	List<Book> findAllByAuthors_Id(Long authorId);
	Optional<Book> findByTitleAndPublicationYear(String title, int publicationYear);

}
