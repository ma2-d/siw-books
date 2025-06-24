package it.uniroma3.siw.repository;

import java.util.Optional;

import org.springframework.data.repository.CrudRepository;

import it.uniroma3.siw.model.ReviewLike;
import it.uniroma3.siw.model.Review;
import it.uniroma3.siw.model.User;
public interface ReviewLikeRepository extends CrudRepository<ReviewLike, Long> {

    // بررسی اینکه آیا یک کاربر قبلاً این ریویو رو لایک کرده یا نه
    Optional<ReviewLike> findByReviewAndUser(Review review, User user);

    // تعداد لایک‌های یک ریویو
    Long countByReview(Review review);

    // حذف لایک توسط کاربر برای یک ریویو خاص (برای آن‌لایک کردن)
    void deleteByReviewAndUser(Review review, User user);

}
