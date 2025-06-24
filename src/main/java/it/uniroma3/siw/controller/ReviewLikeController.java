package it.uniroma3.siw.controller;
import jakarta.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import it.uniroma3.siw.model.Review;
import it.uniroma3.siw.service.ReviewService;

import java.util.HashSet;
import java.util.Set;

@Controller
@RequestMapping("/reviews")
public class ReviewLikeController {

	@Autowired
	private ReviewService reviewService;

	@PostMapping("/like/{reviewId}")
	public String likeReview(@PathVariable Long reviewId, @RequestParam Long authorId, HttpSession session) {
	   
		Set<Long> likedReviews = (Set<Long>) session.getAttribute("likedReviews");
	    if (likedReviews == null) {
	        likedReviews = new HashSet<>();
	    }
	    if (likedReviews.contains(reviewId)) {
	        return "redirect:/authors/" + authorId + "/reviews?alreadyLiked";
	    }
	    likedReviews.add(reviewId);
	    session.setAttribute("likedReviews", likedReviews);

	    Review review = reviewService.findById(reviewId);
	    review.incrementLikeCount();
	    reviewService.save(review);

	    return "redirect:/authors/" + authorId + "/reviews?success";
	}

}
