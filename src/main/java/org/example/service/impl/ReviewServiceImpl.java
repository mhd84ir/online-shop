package org.example.service.impl;

import java.util.List;
import org.example.model.Product;
import org.example.model.Rating;
import org.example.model.Review;
import org.example.model.User;
import org.example.model.UserSession;
import org.example.model.exception.BusinessRuleViolationException;
import org.example.repository.ProductRepository;
import org.example.service.AccessGuard;
import org.example.service.OrderService;
import org.example.service.ProductLookup;
import org.example.service.ReviewService;

/** Customers review products they bought; anyone can read the reviews. */
public class ReviewServiceImpl implements ReviewService {

    private final AccessGuard accessGuard;
    private final ProductLookup productLookup;
    private final OrderService orderService;
    private final ProductRepository products;

    public ReviewServiceImpl(AccessGuard accessGuard, ProductLookup productLookup, OrderService orderService,
                         ProductRepository products) {
        this.accessGuard = accessGuard;
        this.productLookup = productLookup;
        this.orderService = orderService;
        this.products = products;
    }

    /** Stores the opinion and the 1-5 score of a logged-in customer who has bought the product. */
    @Override
    public Review submitReview(UserSession session, String productId, String text, int ratingValue) {
        User customer = accessGuard.requireCustomer(session);
        Product product = productLookup.getById(productId);
        if (!orderService.hasPurchased(customer.getId(), productId)) {
            throw new BusinessRuleViolationException("فقط خریداران این محصول می‌توانند نظر و امتیاز ثبت کنند.");
        }
        Review review = new Review(customer, text, Rating.of(ratingValue));
        product.addReview(review);
        products.save(product);
        return review;
    }

    /** All stored (and therefore valid) reviews of the product; authors are shown with masked names. */
    @Override
    public List<Review> getProductReviews(String productId) {
        return productLookup.getById(productId).getReviews();
    }
}
