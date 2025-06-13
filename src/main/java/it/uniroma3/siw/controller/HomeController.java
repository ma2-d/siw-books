package it.uniroma3.siw.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

	 @GetMapping("/")
	    public String homePage() {
	        return "home"; // This will render home.html from /templates/
	    }

	    @GetMapping("/login")
	    public String loginPage() {
	        return "login"; // Renders login.html
	    }

	    @GetMapping("/signup")
	    public String signupPage() {
	        return "signup"; // Renders signup.html
	    }
	}

