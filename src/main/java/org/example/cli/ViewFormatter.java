package org.example.cli;

import java.text.NumberFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;
import org.example.model.Address;
import org.example.model.Cart;
import org.example.model.CartItem;
import org.example.model.Money;
import org.example.model.Order;
import org.example.model.OrderItem;
import org.example.model.OrderStatus;
import org.example.model.Payment;
import org.example.model.PaymentStatus;
import org.example.model.Product;
import org.example.model.ProductOrdering;
import org.example.model.Review;
import org.example.model.ShippingAddress;
import org.example.model.StockChange;
import org.example.model.StockChangeReason;
import org.example.model.User;
import org.example.model.UserRole;

/** Turns model objects into the Persian text shown in the terminal. */
public final class ViewFormatter {

    private static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private static final Map<String, String> ORDERING_LABELS = Map.of(
            "cheapest", "ارزان‌ترین",
            "most-expensive", "گران‌ترین",
            "newest", "جدیدترین",
            "most-popular", "محبوب‌ترین",
            "highest-rated", "بیشترین امتیاز");

    private ViewFormatter() {
    }

    public static String money(Money money) {
        return NumberFormat.getIntegerInstance(Locale.US).format(money.amount()) + " تومان";
    }

    public static String dateTime(LocalDateTime time) {
        return time == null ? "-" : DATE_TIME.format(time);
    }

    public static String shortId(String id) {
        return id.substring(0, 8).toUpperCase(Locale.ROOT);
    }

    public static String orderStatus(OrderStatus status) {
        return switch (status) {
            case PENDING_PAYMENT -> "در انتظار پرداخت";
            case PAID -> "پرداخت شده";
        };
    }

    public static String paymentStatus(PaymentStatus status) {
        return switch (status) {
            case PENDING -> "در حال پرداخت";
            case SUCCESSFUL -> "موفق";
            case FAILED -> "ناموفق";
        };
    }

    public static String role(UserRole role) {
        return switch (role) {
            case CUSTOMER -> "مشتری";
            case STORE_MANAGER -> "مدیر فروشگاه";
        };
    }

    /** The label of an ordering; an ordering without a known label is shown by its key. */
    public static String orderingLabel(ProductOrdering ordering) {
        return ORDERING_LABELS.getOrDefault(ordering.key(), ordering.key());
    }

    public static String stockReason(StockChangeReason reason) {
        return switch (reason) {
            case MANUAL_INCREASE -> "افزایش توسط مدیر";
            case MANUAL_DECREASE -> "کاهش توسط مدیر";
            case ORDER_PAID -> "فروش (پرداخت سفارش)";
        };
    }

    public static String productLine(Product product) {
        String stock = product.getStockQuantity() > 0 ? "موجودی: " + product.getStockQuantity() : "ناموجود";
        String state = product.isActive() ? "" : " | غیرفعال";
        return product.getName() + " | " + money(product.getPrice()) + " | " + stock + rating(product) + state;
    }

    public static String productDetails(Product product) {
        StringBuilder text = new StringBuilder();
        text.append("نام: ").append(product.getName()).append('\n');
        text.append("توضیحات: ").append(product.getDescription()).append('\n');
        text.append("برند: ").append(product.getBrand()).append('\n');
        text.append("قیمت: ").append(money(product.getPrice())).append('\n');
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
                + dateTime(review.getCreatedAt()) + "\n   " + review.getText();
    }

    public static String cart(Cart cart) {
        if (cart.isEmpty()) {
            return "سبد خرید شما خالی است.";
        }
        StringBuilder text = new StringBuilder();
        int number = 1;
        for (CartItem item : cart.getItems()) {
            text.append(number++).append(". ").append(item.getProduct().getName())
                    .append(" | ").append(money(item.getProduct().getPrice()))
                    .append(" × ").append(item.getQuantity())
                    .append(" = ").append(money(item.subtotal())).append('\n');
        }
        text.append("تعداد محصولات: ").append(cart.getItemCount())
                .append(" | تعداد کل اقلام: ").append(cart.getTotalQuantity()).append('\n');
        text.append("مبلغ کل: ").append(money(cart.getTotalAmount()));
        return text.toString();
    }

    public static String orderLine(Order order) {
        return shortId(order.getId()) + " | " + dateTime(order.getCreatedAt()) + " | "
                + orderStatus(order.getStatus()) + " | " + money(order.getTotalAmount());
    }

    public static String orderDetails(Order order) {
        StringBuilder text = new StringBuilder();
        text.append("شماره سفارش: ").append(shortId(order.getId())).append('\n');
        text.append("وضعیت: ").append(orderStatus(order.getStatus())).append('\n');
        text.append("تاریخ ثبت: ").append(dateTime(order.getCreatedAt())).append('\n');
        int number = 1;
        for (OrderItem item : order.getItems()) {
            text.append("  ").append(number++).append(". ").append(item.productName())
                    .append(" | ").append(money(item.unitPrice()))
                    .append(" × ").append(item.quantity())
                    .append(" = ").append(money(item.lineTotal())).append('\n');
        }
        text.append("مبلغ نهایی: ").append(money(order.getTotalAmount())).append('\n');
        text.append("آدرس ارسال: ")
                .append(order.getShippingAddress().map(ViewFormatter::shippingAddress).orElse("هنوز انتخاب نشده")).append('\n');
        text.append("تلاش‌های پرداخت: ").append(paymentsSummary(order.getPayments()));
        return text.toString();
    }

    public static String paymentReceipt(Order order, Payment payment) {
        return "رسید پرداخت\n"
                + "  شماره سفارش: " + shortId(order.getId()) + "\n"
                + "  شناسه‌ی تراکنش: " + payment.getTransactionId() + "\n"
                + "  مبلغ پرداخت‌شده: " + money(payment.getAmount()) + "\n"
                + "  زمان: " + dateTime(payment.getCompletedAt()) + "\n"
                + "  وضعیت سفارش: " + orderStatus(order.getStatus());
    }

    public static String address(Address address) {
        return address.getTitle() + (address.isDefaultAddress() ? " (پیش‌فرض)" : "") + " | گیرنده: "
                + address.getRecipientName() + " | " + address.getPhone().value() + " | " + address.getCountry()
                + "، " + address.getCity() + "، " + address.getAddressLine() + " | کد پستی: "
                + address.getPostalCode().value();
    }

    public static String shippingAddress(ShippingAddress address) {
        return address.title() + " | گیرنده: " + address.recipientName() + " | " + address.phone().value() + " | "
                + address.country() + "، " + address.city() + "، " + address.addressLine() + " | کد پستی: "
                + address.postalCode().value();
    }

    /** The profile never includes the password or its hash. */
    public static String profile(User user) {
        return "نام: " + (user.getFullName().isBlank() ? "-" : user.getFullName()) + "\n"
                + "ایمیل: " + user.getEmail().map(email -> email.value()).orElse("-") + "\n"
                + "شماره موبایل: " + user.getPhone().map(phone -> phone.value()).orElse("-") + "\n"
                + "نقش: " + role(user.getRole()) + "\n"
                + "تاریخ عضویت: " + dateTime(user.getCreatedAt()) + "\n"
                + "رمز عبور: (هرگز نمایش داده نمی‌شود)";
    }

    public static String stockChange(StockChange change) {
        return dateTime(change.getChangedAt()) + " | " + stockReason(change.getReason()) + " | "
                + change.getOldQuantity() + " ← " + change.getNewQuantity()
                + " (" + (change.getDelta() > 0 ? "+" : "") + change.getDelta() + ")";
    }

    private static String rating(Product product) {
        return product.getReviews().isEmpty() ? ""
                : String.format(Locale.US, " | امتیاز %.1f (%d نظر)", product.getAverageRating(), product.getReviews().size());
    }

    private static String paymentsSummary(List<Payment> payments) {
        if (payments.isEmpty()) {
            return "هنوز پرداختی انجام نشده";
        }
        return payments.stream()
                .map(payment -> paymentStatus(payment.getStatus()) + " (" + payment.getTransactionId() + ")")
                .collect(Collectors.joining("، "));
    }
}
