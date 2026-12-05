package org.example.cli;

import java.util.Locale;
import org.example.model.Product;
import org.example.model.Review;
import org.example.model.StockChange;

/** Text of products, their reviews and their stock history. */
public final class ProductView {

    private ProductView() {
    }

    public static String productLine(Product product) {
        String stock = product.getStockQuantity() > 0 ? "موجودی: " + product.getStockQuantity() : "ناموجود";
        String state = product.isActive() ? "" : " | غیرفعال";
        return product.getName() + " | " + TextFormat.money(product.getPrice()) + " | " + stock + rating(product) + state;
    }

    public static String productDetails(Product product) {
        StringBuilder text = new StringBuilder();
        text.append("نام: ").append(product.getName()).append('\n');
        text.append("توضیحات: ").append(product.getDescription()).append('\n');
        text.append("برند: ").append(product.getBrand()).append('\n');
        text.append("قیمت: ").append(TextFormat.money(product.getPrice())).append('\n');
        text.append("موجودی: ").append(product.getStockQuantity() > 0 ? product.getStockQuantity() : "ناموجود").append('\n');
        text.append("دسته‌بندی: ").append(product.getCategory().getName()).append('\n');
        text.append("تصاویر: ").append(product.getImageUrls().isEmpty() ? "-" : String.join("، ", product.getImageUrls())).append('\n');
        text.append("امتیاز: ").append(product.getReviews().isEmpty() ? "بدون امتیاز"
                : String.format(Locale.US, "%.1f از 5 (%d نظر)", product.getAverageRating(), product.getReviews().size())).append('\n');
        text.append("وضعیت: ").append(product.isActive() ? "فعال" : "غیرفعال (قابل خرید نیست)");
        return text.toString();
    }

    public static String review(Review review) {
        return review.getAuthorDisplayName() + " | امتیاز " + review.getRating().value() + " از 5 | "
                + TextFormat.dateTime(review.getCreatedAt()) + "\n   " + review.getText();
    }

    public static String stockChange(StockChange change) {
        return TextFormat.dateTime(change.getChangedAt()) + " | " + Labels.of(change.getReason()) + " | "
                + change.getOldQuantity() + " ← " + change.getNewQuantity()
                + " (" + (change.getDelta() > 0 ? "+" : "") + change.getDelta() + ")";
    }

    private static String rating(Product product) {
        return product.getReviews().isEmpty() ? ""
                : String.format(Locale.US, " | امتیاز %.1f (%d نظر)", product.getAverageRating(), product.getReviews().size());
    }
}
