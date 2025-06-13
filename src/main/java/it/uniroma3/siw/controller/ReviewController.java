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
import jakarta.servlet.http.HttpSession;
@Controller

public class ReviewController {

    @Autowired
    private ReviewService reviewService;
    
    @Autowired
    private AuthorService authorService;
    @Autowired
    private BookService bookService;
    @Autowired
    private ReviewRepository reviewRepository;


	

    // GET فرم ثبت Review برای Author
    @GetMapping("/authors/{authorId}/reviews/new")
    public String showAuthorReviewForm(@PathVariable Long authorId,
                                       Model model,
                                       HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null || user.getRole() != Role.REGISTERED) {
            return "redirect:/login";
        }

        Author author = authorService.findById(authorId);
        model.addAttribute("author", author);
        model.addAttribute("review", new Review());
        model.addAttribute("authorId", authorId);

        return "review_form_author";
    }

    @PostMapping("/authors/{authorId}/reviews")
    public String addAuthorReview(@PathVariable Long authorId,
                                  @ModelAttribute Review review,
                                  HttpSession session,
                                  RedirectAttributes redirectAttributes) {

        User user = (User) session.getAttribute("user");
        if (user == null || user.getRole() != Role.REGISTERED) {
            return "redirect:/login";
        }

        // Use a unique key for each author
        String reviewSubmittedAtKey = "reviewSubmittedAt_Author_" + authorId;

        // Check if a review was submitted in the last 5 minutes for this author
        Long lastSubmittedTime = (Long) session.getAttribute(reviewSubmittedAtKey);
        if (lastSubmittedTime != null) {
            long now = System.currentTimeMillis();
            long diff = now - lastSubmittedTime;
            if (diff < 5 * 60 * 1000) { // Less than 5 minutes
                return "review_wait";
            }
        }

        Author author = authorService.findById(authorId);
        review.setUser(user);
        review.setAuthor(author);
        review.setCreatedAt(LocalDateTime.now());
        reviewService.saveReview(review);

        // Set the submission time for this author
        session.setAttribute(reviewSubmittedAtKey, System.currentTimeMillis());
        redirectAttributes.addFlashAttribute("author", author);

        return "redirect:/authors/" + authorId + "/review_success";
    }


    @GetMapping("/authors/{authorId}/review_success")
    public String showReviewSuccess(@PathVariable Long authorId, Model model) {
        if (!model.containsAttribute("author")) {
            Author author = authorService.findById(authorId);
            model.addAttribute("author", author);
        }

        // نیازی به حذف دستی فلگ نیست، چون با زمان بررسی می‌شه

        return "review_author_success";
    }



    // GET فرم ثبت Review برای Book
    @GetMapping("/authors/{authorId}/books/{bookId}/reviews/new")
    public String showBookReviewForm(@PathVariable Long authorId,
                                     @PathVariable Long bookId,
                                     Model model,
                                     HttpSession session) {
       // بررسی ورود کاربر (در صورت نیاز)
        User user = (User) session.getAttribute("user");
        if (user == null || user.getRole() != Role.REGISTERED) {
           // return "redirect:/login";
        }

        Book book = bookService.findById(bookId);
        model.addAttribute("book", book);
        model.addAttribute("review", new Review());
        model.addAttribute("authorId", authorId);
        model.addAttribute("bookId", bookId);

        return "review_form";
    }

    @PostMapping("/authors/{authorId}/books/{bookId}/reviews")
    public String addBookReview(@PathVariable Long authorId,
                                @PathVariable Long bookId,
                                @ModelAttribute Review review,
                                HttpSession session,
                                Model model) {

        User user = (User) session.getAttribute("user");
        if (user == null || user.getRole() != Role.REGISTERED) {
            return "redirect:/login";
        }

        // Use a unique key for each book
        String reviewSubmittedAtKey = "reviewSubmittedAt_Book_" + bookId;

        // Check if a review was submitted in the last 5 minutes for this book
        Long lastSubmittedTime = (Long) session.getAttribute(reviewSubmittedAtKey);
        if (lastSubmittedTime != null) {
            long now = System.currentTimeMillis();
            long diff = now - lastSubmittedTime;
            if (diff < 5 * 60 * 1000) { // Less than 5 minutes
                return "review_wait";
            }
        }

        review.setUser(user);
        review.setBook(bookService.findById(bookId));
        review.setCreatedAt(LocalDateTime.now());
        reviewService.saveReview(review);

        // Set the submission time for this book
        session.setAttribute(reviewSubmittedAtKey, System.currentTimeMillis());
        model.addAttribute("authorId", authorId);
        model.addAttribute("bookId", bookId);
        model.addAttribute("review", review);

        return "review_success"; // Confirmation page
    }
    @GetMapping("/user/reviews")
    public String getUserReviews(Model model, HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null || user.getRole() != Role.REGISTERED) {
            return "redirect:/login";
        }

        List<Review> reviews = reviewRepository.findByUser(user);
        model.addAttribute("reviews", reviews);
        return "user_reviews";
    }
    @PostMapping("/users/reviews/delete/{id}")
    public String deleteReview(@PathVariable Long id, HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null || user.getRole() != Role.REGISTERED) {
            return "redirect:/login";
        }

        Optional<Review> optionalReview = reviewRepository.findById(id);
        if (optionalReview.isPresent()) {
            Review review = optionalReview.get();
            if (review.getUser().getId().equals(user.getId())) {
                reviewRepository.delete(review);
            }
        }

        return "redirect:/user/reviews";
    }
    @GetMapping("/admin/reviews")
    public String getAllReviewsForAdmin(Model model, HttpSession session) {
    	System.out.println("Admin reviews method called");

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
