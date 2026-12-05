package org.example.cli;

import java.util.List;
import java.util.stream.Collectors;
import org.example.model.Order;
import org.example.model.OrderItem;
import org.example.model.Payment;
import org.example.model.ShippingAddress;

/** Text of orders, their payments and their shipping address. */
public final class OrderView {

    private OrderView() {
    }

    public static String orderLine(Order order) {
        return TextFormat.shortId(order.getId()) + " | " + TextFormat.dateTime(order.getCreatedAt()) + " | "
                + Labels.of(order.getStatus()) + " | " + TextFormat.money(order.getTotalAmount());
    }

    public static String orderDetails(Order order) {
        StringBuilder text = new StringBuilder();
        text.append("شماره سفارش: ").append(TextFormat.shortId(order.getId())).append('\n');
        text.append("وضعیت: ").append(Labels.of(order.getStatus())).append('\n');
        text.append("تاریخ ثبت: ").append(TextFormat.dateTime(order.getCreatedAt())).append('\n');
        int number = 1;
        for (OrderItem item : order.getItems()) {
            text.append("  ").append(number++).append(". ").append(item.productName())
                    .append(" | ").append(TextFormat.money(item.unitPrice()))
                    .append(" × ").append(item.quantity())
                    .append(" = ").append(TextFormat.money(item.lineTotal())).append('\n');
        }
        text.append("مبلغ نهایی: ").append(TextFormat.money(order.getTotalAmount())).append('\n');
        text.append("آدرس ارسال: ")
                .append(order.getShippingAddress().map(OrderView::shippingAddress).orElse("هنوز انتخاب نشده")).append('\n');
        text.append("تلاش‌های پرداخت: ").append(paymentsSummary(order.getPayments()));
        return text.toString();
    }

    public static String paymentReceipt(Order order, Payment payment) {
        return "رسید پرداخت\n"
                + "  شماره سفارش: " + TextFormat.shortId(order.getId()) + "\n"
                + "  شناسه‌ی تراکنش: " + payment.getTransactionId() + "\n"
                + "  مبلغ پرداخت‌شده: " + TextFormat.money(payment.getAmount()) + "\n"
                + "  زمان: " + TextFormat.dateTime(payment.getCompletedAt()) + "\n"
                + "  وضعیت سفارش: " + Labels.of(order.getStatus());
    }

    public static String shippingAddress(ShippingAddress address) {
        return address.title() + " | گیرنده: " + address.recipientName() + " | " + address.phone().value() + " | "
                + address.country() + "، " + address.city() + "، " + address.addressLine() + " | کد پستی: "
                + address.postalCode().value();
    }

    private static String paymentsSummary(List<Payment> payments) {
        if (payments.isEmpty()) {
            return "هنوز پرداختی انجام نشده";
        }
        return payments.stream()
                .map(payment -> Labels.of(payment.getStatus()) + " (" + payment.getTransactionId() + ")")
                .collect(Collectors.joining("، "));
    }
}
