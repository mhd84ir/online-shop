package org.example.model;

import java.time.LocalDateTime;
import org.example.model.exception.ValidationException;

/** A customer's opinion and score for a product. A review that breaks a rule is never created. */
public class Review {

    public static final int MAX_TEXT_LENGTH = 500;

    private final String id;
    private final User author;
    private final String text;
    private final Rating rating;
    private final LocalDateTime createdAt;

    public Review(User author, String text, Rating rating) {
        String checkedText = Validation.requireText(text, "متن نظر نباید خالی باشد.");
        if (checkedText.length() > MAX_TEXT_LENGTH) {
            throw new ValidationException("متن نظر نباید بیشتر از " + MAX_TEXT_LENGTH + " کاراکتر باشد.");
        }
        this.id = IdGenerator.newId();
        this.author = Validation.requireNonNull(author, "نویسنده‌ی نظر مشخص نیست.");
        this.text = checkedText;
        this.rating = Validation.requireNonNull(rating, "امتیاز باید وارد شود.");
        this.createdAt = LocalDateTime.now();
    }

    /** The author's name as other customers may see it. */
    public String getAuthorDisplayName() {
        return author.maskedDisplayName();
    }

    public String getId() {
        return id;
    }

    public User getAuthor() {
        return author;
    }

    public String getText() {
        return text;
    }

    public Rating getRating() {
        return rating;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
