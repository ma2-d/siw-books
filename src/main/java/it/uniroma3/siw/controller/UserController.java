package it.uniroma3.siw.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.ui.Model;

import it.uniroma3.siw.model.Role;
import it.uniroma3.siw.model.User;
import it.uniroma3.siw.service.UserService;
import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/users")
public class UserController {
	 

	
	@Autowired
	 private UserService userService;
	 @GetMapping("/login")
	    public String showLoginForm() {
	        return "login"; // login.html
	    }
	  @PostMapping("/login")
	    public String loginUser(@RequestParam String username,
	                            @RequestParam String password,
	                            HttpSession session,
	                            Model model) {
	        User user = userService.getUserByUsername(username);

	        if (user != null && user.getPassword().equals(password)) {
	            session.setAttribute("user", user);
	            session.setAttribute("userId", user.getId());    // ذخیره فقط id

	            // نقش کاربر را بررسی کن
	            if (user.getRole() == Role.ADMIN) {
	                return "redirect:/users/adminHome";
	            } else if (user.getRole() == Role.REGISTERED) {
	            	return "redirect:/users/userHome/" + user.getId();
	            }
	          
	        }

	        model.addAttribute("loginError", "Username or password is incorrect");
	        return "login";
	    }
	  @GetMapping("/userHome/{id}")
	  public String showUserHome(@PathVariable Long id, HttpSession session, Model model) {
		  Long userId = (Long) session.getAttribute("userId");
		  if (userId == null || !userId.equals(id)) {
		      return "redirect:/users/login";
		  }

		  User user = userService.findById(userId);
		  if (user == null || user.getRole() != Role.REGISTERED) {
		      return "redirect:/users/login";
		  }

		  // ادامه‌ی پردازش و ارسال داده به View

	      model.addAttribute("user", user);
	      return "userHome";
	  }

	  @GetMapping("/adminHome")
	  public String showAdminHome(HttpSession session , Model model) {
	      User user = (User) session.getAttribute("user");

	      if (user == null || user.getRole() != Role.ADMIN) {
	          return "redirect:/users/login";  // اگر لاگین نکرده یا نقش admin نداره
	      }
	      model.addAttribute("user", user);
	      return "adminHome";
	  }




	  @GetMapping("/signup")
	  public String showSignupForm(Model model) {
	      model.addAttribute("user", new User());
	      return "signup"; // signup.html
	  }

	  @PostMapping("/signup")
	  public String registerUser(User user, Model model) {
	      // چک نام کاربری تکراری
	      if (userService.getUserByUsername(user.getUsername()) != null) {
	          model.addAttribute("signupError", "Username already exists");
	          return "signup";
	      }
	      // چک ایمیل تکراری
	      if (userService.getUserByEmail(user.getEmail()) != null) {
	          model.addAttribute("signupError", "Email already registered");
	          return "signup";
	      }
	
	    

	      user.setRole(Role.REGISTERED);

	      userService.saveUser(user);

	      return "redirect:/login";
	  }



	}


