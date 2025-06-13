package it.uniroma3.siw.model;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Lob;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;


@Entity
@Table(name = "reviews")
public class Review {

	
	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	 private Long id;
	public Integer getLikeCount() {
		return likeCount;
	}

	@Column(name = "like_count", nullable = false)
	 private Integer likeCount = 0; 
	  public void setLikeCount(Integer likeCount) {
		this.likeCount = likeCount;
	}
	  private String title;
	  private LocalDateTime createdAt;
	
	  private Integer rating = 0;
	  @Lob
	  @Column(name = "text", columnDefinition = "TEXT")
	  private String text;
	  
	  @ManyToOne(fetch = FetchType.LAZY)
	  @JoinColumn(name = "author_id")
	  private Author author;

	  @ManyToOne(fetch = FetchType.LAZY)
	  @JoinColumn(name = "book_id")
	  private Book book;

	  @ManyToOne(fetch = FetchType.LAZY)
	  @JoinColumn(name = "user_id")
	  private User user;
	  @PrePersist
	    public void prePersist() {
	        this.createdAt = LocalDateTime.now();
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
	  public LocalDateTime getCreatedAt() {
		return createdAt;
	}

	public void setCreatedAt(LocalDateTime createdAt) {
		this.createdAt = createdAt;
	}

	  public Author getAuthor() {
		    return author;
		}

		public void setAuthor(Author author) {
		    this.author = author;
		}
		 public void incrementLikeCount() {
		        this.likeCount++;
		    }



	  public Integer getRating() {
			return rating;
		}


		public void setRating(Integer rating) {
			this.rating = rating;
		}


	public String getText() {
	    return text;
	  }

	  public void setText(String text) {
	    this.text = text;
	  }

	  public Book getBook() {
	    return book;
	  }

	  public void setBook(Book book) {
	    this.book = book;
	  }

	  public User getUser() {
	    return user;
	  }

	  public void setUser(User user) {
	    this.user = user;
	  }
}
