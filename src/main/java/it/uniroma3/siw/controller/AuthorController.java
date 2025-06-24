package it.uniroma3.siw.controller;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import it.uniroma3.siw.model.Author;
import it.uniroma3.siw.model.Book;
import it.uniroma3.siw.model.Review;
import it.uniroma3.siw.model.Role;
import it.uniroma3.siw.model.User;
import it.uniroma3.siw.repository.AuthorRepository;
import it.uniroma3.siw.repository.BookRepository;
import it.uniroma3.siw.service.AuthorService;
import it.uniroma3.siw.service.ReviewService;
import jakarta.servlet.http.HttpSession;


@Controller

public class AuthorController {


    @Autowired
    private AuthorService authorService;
    @Autowired
    private ReviewService reviewService;
    @Autowired
    private AuthorRepository authorRepository;
    @Autowired
    private BookRepository bookRepository;
    
    @GetMapping("/authors")
    public String listAuthors(@RequestParam(value = "keyword", required = false) String keyword, Model model) {
        List<Author> authors;

        if (keyword != null && !keyword.isEmpty()) {
            authors = authorService.searchByName(keyword);
        } else {
            authors = authorService.findAllOrderedByLastName();

        }
        model.addAttribute("authors", authors);
       
        return "authors";
    }



    @GetMapping("/authors/{id}")
    public String authorDetails(@PathVariable Long id, Model model) {
        Author author = authorService.findById(id);
        model.addAttribute("author", author);
        return "authorDetails";  // فایل authorDetails.html
    }
    @GetMapping("/authors/{id}/books")
    public String listBooksByAuthor(@PathVariable Long id, Model model,HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");

        Author author = authorService.findById(id);
        model.addAttribute("author", author);
        model.addAttribute("userId", userId);


        List<Book> books = author.getBooks();

        Map<Long, List<String>> coAuthorsMap = new HashMap<>();

        for (Book book : books) {
            List<String> coAuthors = book.getAuthors().stream()
                .filter(a -> !a.getId().equals(id))
                .map(a -> a.getFirstName() + " " + a.getLastName())
                .toList();

            coAuthorsMap.put(book.getId(), coAuthors);
        }

        model.addAttribute("books", books);
        model.addAttribute("coAuthorsMap", coAuthorsMap);

        return "authorBooks";
    }


    @GetMapping("/adminHome/authors/new")
    public String showCreateAuthorForm(Model model,HttpSession session) {
	      User user = (User) session.getAttribute("user");

	      if (user == null || user.getRole() != Role.ADMIN) {
	          return "redirect:/users/login";  // اگر لاگین نکرده یا نقش admin نداره
	      }
    	model.addAttribute("author", new Author());
        return "authorForm"; // اسم قالب فرم
    }
    @PostMapping("/adminHome/authors/save")
    public String saveAuthor(@ModelAttribute Author author,
                             @RequestParam("imageFile") MultipartFile imageFile,
                             Model model, HttpSession session) {
        User user = (User) session.getAttribute("user");

        if (user == null || user.getRole() != Role.ADMIN) {
            return "redirect:/users/login";
        }
  
         // چک کردن تکراری بودن نویسنده
        boolean exists = authorRepository.existsByFirstNameAndLastName(author.getFirstName(), author.getLastName());
        if (exists) {
            model.addAttribute("errorMessage", "Author with this name already exists.");
            model.addAttribute("author", author);
            return "authorForm";
        }  

        if (!imageFile.isEmpty()) {
            String fileName = UUID.randomUUID() + "_" + StringUtils.cleanPath(imageFile.getOriginalFilename());
            Path uploadPath = Paths.get("src/main/resources/static/images");

            try {
                if (!Files.exists(uploadPath)) {
                    Files.createDirectories(uploadPath);
                }
                Files.copy(imageFile.getInputStream(), uploadPath.resolve(fileName), StandardCopyOption.REPLACE_EXISTING);
                author.setImageUrl("/images/" + fileName);
            } catch (IOException e) {
                e.printStackTrace();
                model.addAttribute("errorMessage", "Error uploading image.");
                model.addAttribute("author", author);
                return "authorForm";
            }
        } else {
            // اگر عکس ارسال نشده، مقدار پیش‌فرض قرار بده (مثلا تصویر پیش‌فرض)
            author.setImageUrl("/images/default-author.png");
        }

        Author savedAuthor = authorRepository.save(author);
        System.out.println("Saved Author Image URL: " + savedAuthor.getImageUrl());
        return "redirect:/adminHome/authors/" + savedAuthor.getId() + "/books/new";
    }


    @GetMapping("/adminHome/authors/{authorId}/books/new")
    public String showAddBookForm(@PathVariable Long authorId, Model model,HttpSession session) {
        
    	 User user = (User) session.getAttribute("user");

	      if (user == null || user.getRole() != Role.ADMIN) {
	          return "redirect:/users/login";  // اگر لاگین نکرده یا نقش admin نداره
	      }
    	Book book = new Book();
        model.addAttribute("book", book);
 
        Author author = authorRepository.findById(authorId)
                .orElseThrow(() -> new IllegalArgumentException("Invalid author ID: " + authorId));
        model.addAttribute("author", author);
        System.out.println("Author Image URL after fetching: " + author.getImageUrl());
        return "bookForm";
    }

    @PostMapping("/adminHome/authors/{authorId}/books/saveNew")
    public String saveBookForAuthor(@PathVariable Long authorId,
                                    @ModelAttribute Book book,
                                    @RequestParam(name="images", required=false) MultipartFile[] images,
                                    Model model, HttpSession session) throws IOException {
        User user = (User) session.getAttribute("user");
        if (user == null || user.getRole() != Role.ADMIN) {
            return "redirect:/users/login";
        }

        Author author = authorRepository.findById(authorId)
                .orElseThrow(() -> new IllegalArgumentException("Invalid author ID: " + authorId));

        if (book.getAuthors() == null) {
            book.setAuthors(new ArrayList<>());
        }
        if (!book.getAuthors().contains(author)) {
            book.getAuthors().add(author);
        }

        // فقط اگر کتاب با همین title و publicationYear هست، فقط نویسنده اضافه شود
        Optional<Book> existingBookOpt = bookRepository.findByTitleAndPublicationYear(book.getTitle(), book.getPublicationYear());

        if (existingBookOpt.isPresent()) {
            Book existingBook = existingBookOpt.get();

            if (existingBook.getAuthors() == null) {
                existingBook.setAuthors(new ArrayList<>());
            }
            if (!existingBook.getAuthors().contains(author)) {
                existingBook.getAuthors().add(author);
                bookRepository.save(existingBook);
            }
            if (!author.getBooks().contains(existingBook)) {
                author.getBooks().add(existingBook);
                authorRepository.save(author);
            }

            model.addAttribute("book", existingBook);
            model.addAttribute("authorId", authorId);
            return "bookSuccess";
        }

        // در غیر اینصورت، کتاب جدید را ذخیره کن و تصاویر را ذخیره کن
        List<String> imagePaths = new ArrayList<>();
        if (images != null) {
            for (MultipartFile file : images) {
                if (!file.isEmpty()) {
                    String filename = UUID.randomUUID() + "_" + file.getOriginalFilename();
                    String uploadDir = "src/main/resources/static/images/";
                    Path filepath = Paths.get(uploadDir, filename);
                    Files.createDirectories(filepath.getParent());
                    Files.write(filepath, file.getBytes());
                    imagePaths.add(filename);
                }
            }
        }
        book.setImagePaths(imagePaths);

        Book savedBook = bookRepository.save(book);

        if (!author.getBooks().contains(savedBook)) {
            author.getBooks().add(savedBook);
            authorRepository.save(author);
        }

        model.addAttribute("book", savedBook);
        model.addAttribute("authorId", authorId);
        return "bookSuccess";
    } 
 


    @GetMapping("/adminHome/authors/list")
    public String adminListAuthors(Model model,HttpSession session) {
      	 User user = (User) session.getAttribute("user");

         if (user == null || user.getRole() != Role.ADMIN) {
             return "redirect:/users/login";  // اگر لاگین نکرده یا نقش admin نداره
         }
    	model.addAttribute("authors", authorRepository.findAll());
        return "authorsList"; // اسم قالب نمایش لیست
    }
    @PostMapping("/adminHome/authors/delete/{id}")
    public String deleteAuthor(@PathVariable Long id, HttpSession session) {
        User user = (User) session.getAttribute("user");

        if (user == null || user.getRole() != Role.ADMIN) {
            return "redirect:/users/login";  // اگر لاگین نکرده یا نقش admin نداره
        }

        // پیدا کردن همه‌ی کتاب‌هایی که نویسنده مورد نظر رو دارن
        List<Book> books = bookRepository.findAllByAuthors_Id(id);

        for (Book book : books) {
            // حذف نویسنده از لیست نویسندگان کتاب
            book.getAuthors().removeIf(author -> author.getId().equals(id));

            if (book.getAuthors().isEmpty()) {
                // اگه کتاب دیگه هیچ نویسنده‌ای نداشت، خود کتاب رو هم حذف کن
                bookRepository.delete(book);
            } else {
                // اگه هنوز نویسنده دیگه‌ای داره، فقط ذخیره‌اش کن
                bookRepository.save(book);
            }
        }

        // حذف نویسنده
        authorRepository.deleteById(id);

        return "redirect:/adminHome/authors/list";
    }
 
    @PostMapping("/adminHome/authors/{authorId}/books/delete/{bookId}")
    public String deleteBookFromAuthor(@PathVariable Long authorId,
                                       @PathVariable Long bookId,
                                       RedirectAttributes redirectAttributes,
                                       HttpSession session) {
        User user = (User) session.getAttribute("user");

        if (user == null || user.getRole() != Role.ADMIN) {
            return "redirect:/users/login";  // اگر لاگین نکرده یا نقش admin ندارد
        }

        Optional<Author> optionalAuthor = authorRepository.findById(authorId);
        Optional<Book> optionalBook = bookRepository.findById(bookId);

        if (optionalAuthor.isPresent() && optionalBook.isPresent()) {
            Author author = optionalAuthor.get();
            Book book = optionalBook.get();

            // حذف ارتباط بین نویسنده و کتاب
            author.getBooks().removeIf(b -> b.getId().equals(bookId));
            authorRepository.save(author);

            // حذف ارتباط از سمت کتاب (اگر bidirectional)
            book.getAuthors().removeIf(a -> a.getId().equals(authorId));

            // اگر کتاب به هیچ نویسنده‌ای متصل نبود، کتاب را حذف کن
            if (book.getAuthors().isEmpty()) {
                bookRepository.delete(book);
            } else {
                bookRepository.save(book);
            }

            redirectAttributes.addFlashAttribute("success", "کتاب از نویسنده حذف شد.");
        } else {
            redirectAttributes.addFlashAttribute("error", "نویسنده یا کتاب پیدا نشد.");
        }

        return "redirect:/adminHome/authors/list";
    }

    @GetMapping("/authors/{authorId}/reviews")
    public String getAuthorReviews(@PathVariable Long authorId, Model model) {
        Author author = authorService.findById(authorId);
        if (author == null) {
            return "redirect:/authors?error=notFound";
        }

        List<Review> reviews = reviewService.findByAuthorId(authorId);

        model.addAttribute("author", author);
        model.addAttribute("reviews", reviews);

        return "author_reviews";  // نام صفحه HTML که می‌خواهید نمایش دهید
    }
    @GetMapping("/adminHome/authors/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model, HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null || user.getRole() != Role.ADMIN) {
            return "redirect:/users/login";
        }

        Author author = authorService.findById(id);
        if (author == null) {
            return "redirect:/admin/authors?error=notfound";
        }

        model.addAttribute("author", author);
        return "edit_form";
    }
    @PostMapping("/adminHome/authors/update")
    public String updateAuthor(@ModelAttribute Author author,
                               @RequestParam("imageFile") MultipartFile imageFile,
                               HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null || user.getRole() != Role.ADMIN) {
            return "redirect:/users/login";
        }

        // بررسی نویسنده تکراری
        Author existingAuthor = authorRepository.findByFirstNameAndLastName(author.getFirstName(), author.getLastName());
        if (existingAuthor != null && !existingAuthor.getId().equals(author.getId())) {
            return "redirect:/adminHome/authors/edit/" + author.getId() + "?error=authorExists";
        }

        // اگر تصویر جدید فرستاده شده بود
        if (!imageFile.isEmpty()) {
            try {
                String uploadDir = "src/main/resources/static/images/";
                String fileName = UUID.randomUUID() + "_" + imageFile.getOriginalFilename();
                Path uploadPath = Paths.get(uploadDir);
                if (!Files.exists(uploadPath)) {
                    Files.createDirectories(uploadPath);
                }
                Path filePath = uploadPath.resolve(fileName);
                Files.copy(imageFile.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

                // آدرس عکس برای قرار دادن در HTML
                author.setImageUrl("/images/" + fileName);
            } catch (IOException e) {
                e.printStackTrace();
                return "redirect:/adminHome/authors/list/edit/" + author.getId() + "?error=imageUpload";
            }
        } else {
            // اگه عکس جدید داده نشده، همون قبلی رو نگه دار
            Author current = authorService.findById(author.getId());
            if (current != null) {
                author.setImageUrl(current.getImageUrl());
            }
        }

        authorService.update(author);
        return "redirect:/adminHome/authors/list?success=updated";
    }




    @GetMapping("/adminHome/authors/{id}/book/new")
    public String showAddBookFormUpdate(@PathVariable Long id, Model model,HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null || user.getRole() != Role.ADMIN) {
            return "redirect:/users/login";
        }
    	Author author = authorRepository.findById(id).orElseThrow(() -> new RuntimeException("Author not found"));
        model.addAttribute("author", author);
        model.addAttribute("book", new Book());
        return "bookForm";  // اسم صفحه HTML
    }

    @PostMapping("/adminHome/authors/{id}/books/saveExisting")
    public String saveBook(@PathVariable Long id, 
                           @ModelAttribute Book book,
                           @RequestParam(name="images", required=false) MultipartFile[] images,
                            HttpSession session, Model model) throws IOException {
        User user = (User) session.getAttribute("user");
        if (user == null || user.getRole() != Role.ADMIN) {
            return "redirect:/users/login";
        } 

        Author author = authorRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Invalid author ID: " + id));

        if (book.getAuthors() == null) {
            book.setAuthors(new ArrayList<>());
        }
        if (!book.getAuthors().contains(author)) {
            book.getAuthors().add(author);
        }

        // ذخیره عکس‌ها
        List<String> imagePaths = new ArrayList<>();
        if (images != null) {
            for (MultipartFile file : images) {
                if (!file.isEmpty()) {
                    String filename = UUID.randomUUID() + "_" + file.getOriginalFilename();
                    String uploadDir = "src/main/resources/static/images/";

                    Path filepath = Paths.get(uploadDir, filename);
                    Files.createDirectories(filepath.getParent());
                    Files.write(filepath, file.getBytes());

                    imagePaths.add(filename);
                }
            }
        }
        book.setImagePaths(imagePaths);

        Optional<Book> existingBook = bookRepository.findByTitleAndPublicationYear(book.getTitle(), book.getPublicationYear());

        Book savedBook;
        if (existingBook.isPresent()) {
            savedBook = existingBook.get();

            if (!savedBook.getAuthors().contains(author)) {
                savedBook.getAuthors().add(author);
                bookRepository.save(savedBook);
            }
        } else {
            savedBook = bookRepository.save(book);
        }

        if (!author.getBooks().contains(savedBook)) {
            author.getBooks().add(savedBook);
            authorRepository.save(author);
        }

        model.addAttribute("book", savedBook);
        model.addAttribute("authorId", id);

        return "bookSuccess";
    }





}
