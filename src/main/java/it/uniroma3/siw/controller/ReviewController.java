package it.uniroma3.siw.controller;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import it.uniroma3.siw.model.Author;
import it.uniroma3.siw.model.Book;
import it.uniroma3.siw.model.Review;
import it.uniroma3.siw.model.Role;
import it.uniroma3.siw.model.User;
import it.uniroma3.siw.repository.ReviewRepository;
import it.uniroma3.siw.service.AuthorService;
import it.uniroma3.siw.service.BookService;
import it.uniroma3.siw.service.ReviewService;
import it.uniroma3.siw.service.UserService;
import jakarta.servlet.http.HttpSession;
@Controller

public class ReviewController {

    @Autowired
    private ReviewService reviewService;
    @Autowired
    private UserService userService;
    @Autowired
    private AuthorService authorService;
    @Autowired
    private BookService bookService;
    @Autowired
    private ReviewRepository reviewRepository;


	

    @GetMapping("/authors/{authorId}/reviews/new")
    public String showAuthorReviewForm(@PathVariable Long authorId,
                                       Model model,
                                       HttpSession session) {
        Long sessionUserId = (Long) session.getAttribute("userId");
        if (sessionUserId == null) {
            return "redirect:/users/login";
        }

        User user = userService.findById(sessionUserId);
        if (user == null || user.getRole() != Role.REGISTERED) {
            return "redirect:/users/login";
        }

        Author author = authorService.findById(authorId);
        model.addAttribute("author", author);
        model.addAttribute("review", new Review());
        model.addAttribute("authorId", authorId);
        model.addAttribute("userId", sessionUserId);

        return "review_form_author";
    }


    // POST ثبت Review برای Author با userId در URL
    @PostMapping("/users/{userId}/authors/{authorId}/reviews/new")
    public String addAuthorReview(@PathVariable Long userId,
                                  @PathVariable Long authorId,
                                  @ModelAttribute Review review,
                                  HttpSession session,
                                  RedirectAttributes redirectAttributes) {

        Long sessionUserId = (Long) session.getAttribute("userId");
        if (sessionUserId == null || !sessionUserId.equals(userId)) {
            return "redirect:/users/login";
        }

        User user = userService.findById(userId);
        if (user == null || user.getRole() != Role.REGISTERED) {
            return "redirect:/users/login";
        }

        // چک زمان ارسال (همون کد قبلی شما)
        String reviewSubmittedAtKey = "reviewSubmittedAt_Author_" + authorId;
        Long lastSubmittedTime = (Long) session.getAttribute(reviewSubmittedAtKey);
        if (lastSubmittedTime != null) {
            long now = System.currentTimeMillis();
            long diff = now - lastSubmittedTime;
            if (diff < 5 * 60 * 1000) { // کمتر از 5 دقیقه
                return "review_wait";
            }
        }

        Author author = authorService.findById(authorId);
        review.setUser(user);
        review.setAuthor(author);
        review.setCreatedAt(LocalDateTime.now());
        reviewService.saveReview(review);

        session.setAttribute(reviewSubmittedAtKey, System.currentTimeMillis());
        redirectAttributes.addFlashAttribute("author", author);

        return "redirect:/users/" + userId + "/authors/" + authorId + "/review_success";
        
    }
    @GetMapping("/users/{userId}/authors/{authorId}/review_success")
    public String reviewSuccessPage(@PathVariable Long userId,
                                    @PathVariable Long authorId,
                                    Model model) {
        // در صورت نیاز می‌تونی اطلاعات لازم رو به مدل اضافه کنی
        return "review_success";  // نام فایل HTML داخل پوشه templates
    }


    @GetMapping("/authors/{authorId}/books/{bookId}/reviews/new")
    public String showBookReviewForm(@PathVariable Long authorId,
                                     @PathVariable Long bookId,
                                     Model model,
                                     HttpSession session) {

        Long sessionUserId = (Long) session.getAttribute("userId");
        if (sessionUserId == null) {
            return "redirect:/users/login";
        }

        User user = userService.findById(sessionUserId);
        if (user == null || user.getRole() != Role.REGISTERED) {
            return "redirect:/users/login";
        }

        Book book = bookService.findById(bookId);
        model.addAttribute("book", book);
        model.addAttribute("review", new Review());
        model.addAttribute("authorId", authorId);
        model.addAttribute("bookId", bookId);
        model.addAttribute("userId", sessionUserId);

        return "review_form";
    }


    @PostMapping("/users/{userId}/authors/{authorId}/books/{bookId}/reviews/new")
    public String addBookReview(@PathVariable Long userId,
                                @PathVariable Long authorId,
                                @PathVariable Long bookId,
                                @ModelAttribute Review review,
                                HttpSession session,
                                RedirectAttributes redirectAttributes) {

        Long sessionUserId = (Long) session.getAttribute("userId");
        if (sessionUserId == null || !sessionUserId.equals(userId)) {
            return "redirect:/users/login";
        }

        User user = userService.findById(userId);
        if (user == null || user.getRole() != Role.REGISTERED) {
            return "redirect:/users/login";
        }

        String reviewSubmittedAtKey = "reviewSubmittedAt_Book_" + bookId;
        Long lastSubmittedTime = (Long) session.getAttribute(reviewSubmittedAtKey);
        if (lastSubmittedTime != null) {
            long now = System.currentTimeMillis();
            long diff = now - lastSubmittedTime;
            if (diff < 5 * 60 * 1000) {
                return "review_wait";
            }
        }

        review.setUser(user);
        review.setBook(bookService.findById(bookId));
        review.setCreatedAt(LocalDateTime.now());
        reviewService.saveReview(review);

        session.setAttribute(reviewSubmittedAtKey, System.currentTimeMillis());

        redirectAttributes.addFlashAttribute("authorId", authorId);
        redirectAttributes.addFlashAttribute("bookId", bookId);
        redirectAttributes.addFlashAttribute("review", review);

        return "redirect:/users/" + userId + "/authors/" + authorId + "/books/" + bookId + "/review_success";
    }
    @GetMapping("/users/{userId}/authors/{authorId}/books/{bookId}/review_success")
    public String reviewSuccessPage(@PathVariable Long userId,
                                    @PathVariable Long authorId,
                                    @PathVariable Long bookId,
                                    Model model) {
        model.addAttribute("userId", userId);
        model.addAttribute("authorId", authorId);
        model.addAttribute("bookId", bookId);
        return "review_success";
    }


    @GetMapping("/users/reviews/{id}")
    public String getUserReviews(@PathVariable("id") Long userId, Model model, HttpSession session) {
      
    	
    	Long sessionUserId = (Long) session.getAttribute("userId");
        if (sessionUserId == null || !sessionUserId.equals(userId)) {
            return "redirect:/users/login";
        }

        User user = userService.findById(userId);
        if (user == null || user.getRole() != Role.REGISTERED) {
            return "redirect:/users/login";
        }
 

        List<Review> reviews = reviewRepository.findByUser(user);
        model.addAttribute("reviews", reviews);
        model.addAttribute("userId", userId);

        return "user_reviews";
    }

    @PostMapping("/users/reviews/delete/{id}")
    public String deleteReview(@PathVariable Long id, HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null || user.getRole() != Role.REGISTERED) {
            return "redirect:/users/login";
        }

        Optional<Review> optionalReview = reviewRepository.findById(id);
        if (optionalReview.isPresent()) {
            Review review = optionalReview.get();
            if (review.getUser().getId().equals(user.getId())) {
                reviewRepository.delete(review);
            }
        }

        return "redirect:/users/reviews/" + user.getId();
    }


    @GetMapping("/admin/reviews")
    public String getAllReviewsForAdmin(Model model, HttpSession session) {
    	System.out.println("Admin reviews method called");
    	int count = 0;
    	User user = (User) session.getAttribute("user");
        if (user == null || user.getRole() != Role.ADMIN) {
            return "redirect:/login";
        }
    
    
  
        Iterable<Review> allReviewsIterable = reviewRepository.findAll();
        List<Review> allReviews = new ArrayList<>();
        allReviewsIterable.forEach(allReviews::add);

        List<Review> bookReviews = allReviews.stream()
            .filter(r -> r.getBook() != null)
            .toList();

        List<Review> authorReviews = allReviews.stream()
            .filter(r -> r.getAuthor() != null)
            .toList();
        System.out.println("Book Reviews count: " + bookReviews.size());
        System.out.println("Author Reviews count: " + authorReviews.size());
        model.addAttribute("bookReviews", bookReviews);
        model.addAttribute("authorReviews", authorReviews);
        model.addAttribute("user", user);
        model.addAttribute("count", count);


        return "admin_review_list";
    }

  
    @PostMapping("/admin/reviews/delete/{id}")
    public String deleteReviewAsAdmin(@PathVariable Long id, HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null || user.getRole() != Role.ADMIN) {
            return "redirect:/login";
        }

        reviewRepository.deleteById(id);
        return "redirect:/admin/reviews";
    }

    



}
