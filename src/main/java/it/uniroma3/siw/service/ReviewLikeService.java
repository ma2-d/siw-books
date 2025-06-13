package it.uniroma3.siw.service;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import it.uniroma3.siw.model.Review;
import it.uniroma3.siw.model.ReviewLike;
import it.uniroma3.siw.model.User;
import it.uniroma3.siw.repository.ReviewLikeRepository;

@Service
public class ReviewLikeService {
    
	
	@Autowired
    private ReviewLikeRepository reviewLikeRepository;

    public boolean toggleLike(Review review, User user) {
        Optional<ReviewLike> existingLike = reviewLikeRepository.findByReviewAndUser(review, user);
        if (existingLike.isPresent()) {
            // اگر قبلاً لایک شده، حذفش کن (آن‌لایک)
            reviewLikeRepository.delete(existingLike.get());
            return false; // یعنی الان لایک نیست
        } else {
            // لایک جدید بساز و ذخیره کن
            ReviewLike newLike = new ReviewLike();
            newLike.setReview(review);
            newLike.setUser(user);
            reviewLikeRepository.save(newLike);
            return true; // یعنی الان لایک شده
        }
    }

    public long countLikes(Review review) {
        return reviewLikeRepository.countByReview(review);
    }
}
