package it.uniroma3.siw.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import it.uniroma3.siw.model.Review;
import it.uniroma3.siw.repository.ReviewRepository;
import jakarta.transaction.Transactional;

@Service
public class ReviewService {

	  @Autowired private ReviewRepository reviewRepository;

	  public List<Review> getAllReviews() {
	    return (List<Review>) reviewRepository.findAll();
	  }

	  public Review getReviewById(Long id) {
	    return reviewRepository.findById(id).orElse(null);
	  }

	  public Review saveReview(Review review) {
	    return reviewRepository.save(review);
	  }

	  public void deleteReview(Long id) {
	    reviewRepository.deleteById(id);
	  }
	  @Transactional
	  public List<Review> findByAuthorId(Long authorId) {
		    return reviewRepository.findByAuthorId(authorId);
		}
	  @Transactional
	  public List<Review> findByBookId(Long bookId) {
		    return reviewRepository.findByBookId(bookId);
		}
	  public Review findById(Long id) {
	        return reviewRepository.findById(id).orElseThrow(() -> new RuntimeException("Review not found"));
	    }
	    public Review save(Review review) {
	        return reviewRepository.save(review);
	    }

}
