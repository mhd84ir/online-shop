package org.example.service;

import java.util.List;
import org.example.model.Review;
import org.example.model.UserSession;

/** Customers review products they bought; anyone can read the reviews. */
public interface ReviewService {

    /** Stores the opinion and the 1-5 score of a logged-in customer who has bought the product. */
    Review submitReview(UserSession session, String productId, String text, int ratingValue);

    /** All stored (and therefore valid) reviews of the product; authors are shown with masked names. */
    List<Review> getProductReviews(String productId);
}
