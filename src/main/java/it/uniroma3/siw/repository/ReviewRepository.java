package it.uniroma3.siw.repository;

import java.util.ArrayList;
import java.util.List;

import org.springframework.data.repository.CrudRepository;

import it.uniroma3.siw.model.Review;
import it.uniroma3.siw.model.User;
import jakarta.transaction.Transactional;

public interface ReviewRepository extends CrudRepository < Review , Long>{
	
	
	List<Review> findByAuthorId(Long authorId);
	@Transactional
	List<Review> findByUser(User user);
	
	List<Review> findByBookId(Long bookId);
    default List<Review> findAllAsList() {
        List<Review> list = new ArrayList<>();
        findAll().forEach(list::add);
        return list;
    }
  

}
