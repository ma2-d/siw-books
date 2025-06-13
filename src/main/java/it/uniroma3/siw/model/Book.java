package it.uniroma3.siw.model;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import jakarta.persistence.JoinTable;
import jakarta.persistence.JoinColumn;

@Entity
@Table(name = "books")
public class Book {

	  @Id
	  @GeneratedValue(strategy = GenerationType.AUTO)
	  private Long id;

	  private String title;
	  private Integer publicationYear;
	  

	  @ManyToMany
	  @JoinTable(
	      name = "book_authors",
	      joinColumns = @JoinColumn(name = "book_id"),
	      inverseJoinColumns = @JoinColumn(name = "author_id")
	      )
	  private List<Author> authors;
	  
	  

	  @OneToMany(mappedBy = "book", cascade = CascadeType.ALL)
	  @OrderBy("createdAt DESC")
	  private List<Review> reviews = new ArrayList<>();

	  @ElementCollection
	  private List<String> imagePaths = new ArrayList<>();



	public List<String> getImagePaths() {
		return imagePaths;
	}



	public void setImagePaths(List<String> imagePaths) {
		this.imagePaths = imagePaths;
	}



	public Long getId() {
		return id;
	}



	public void setId(Long id) {
		this.id = id;
	}



	public String getTitle() {
		return title;
	}



	public void setTitle(String title) {
		this.title = title;
	}



	public Integer getPublicationYear() {
		return publicationYear;
	}



	public void setPublicationYear(Integer publicationYear) {
		this.publicationYear = publicationYear;
	}






	public List<Author> getAuthors() {
		return authors;
	}



	public void setAuthors(List<Author> authors) {
		this.authors = authors;
	}



	public List<Review> getReviews() {
		return reviews;
	}



	public void setReviews(List<Review> reviews) {
		this.reviews = reviews;
	}




	}



