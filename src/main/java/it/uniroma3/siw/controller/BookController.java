package it.uniroma3.siw.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.ui.Model;

import it.uniroma3.siw.model.Book;
import it.uniroma3.siw.model.Review;
import it.uniroma3.siw.service.BookService;
import it.uniroma3.siw.service.ReviewService;

@Controller
public class BookController {
	
    @Autowired
    private BookService bookService;
    @Autowired
    private ReviewService reviewService;
	@GetMapping("/books/{id}/reviews")
	public String getBookReviews(@PathVariable Long id, Model model) {

	

		Book book = bookService.findById(id); // کتاب رو از دیتابیس بگیر
	    List<Review> reviews = reviewService.findByBookId(id); // نظرات مربوط به کتاب

	    model.addAttribute("book", book);
	    model.addAttribute("reviews", reviews);
	    model.addAttribute("author", book.getAuthors()); 
	    return "book_reviews"; // اسم فایل HTML
	}

}
