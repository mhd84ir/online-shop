package org.example.model;

import java.time.LocalDateTime;
import org.example.model.exception.BusinessRuleViolationException;

/** One attempt to pay an order through the gateway. A finished attempt can never change again. */
public class Payment {

    private final String id;
    private final String orderId;
    private final Money amount;
    private final String transactionId;
    private PaymentStatus status;
    private String failureReason;
    private final LocalDateTime createdAt;
    private LocalDateTime completedAt;

    public Payment(String orderId, Money amount, String transactionId) {
        this.id = IdGenerator.newId();
        this.orderId = Validation.requireText(orderId, "سفارش پرداخت مشخص نیست.");
        this.amount = Validation.requireNonNull(amount, "مبلغ پرداخت مشخص نیست.");
        this.transactionId = Validation.requireText(transactionId, "شناسه‌ی تراکنش درگاه مشخص نیست.");
        this.status = PaymentStatus.PENDING;
        this.createdAt = LocalDateTime.now();
    }

    public void markSuccessful() {
        requirePending();
        this.status = PaymentStatus.SUCCESSFUL;
        this.completedAt = LocalDateTime.now();
    }

    public void markFailed(String reason) {
        requirePending();
        this.status = PaymentStatus.FAILED;
        this.failureReason = reason;
        this.completedAt = LocalDateTime.now();
    }

    public boolean isPending() {
        return status == PaymentStatus.PENDING;
    }

    public boolean isSuccessful() {
        return status == PaymentStatus.SUCCESSFUL;
    }

    private void requirePending() {
        if (status == PaymentStatus.SUCCESSFUL) {
            throw new BusinessRuleViolationException("این پرداخت قبلاً با موفقیت ثبت شده است.");
        }
        if (status == PaymentStatus.FAILED) {
            throw new BusinessRuleViolationException("نتیجه‌ی این پرداخت قبلاً ثبت شده است.");
        }
    }

    public String getId() {
        return id;
    }

    public String getOrderId() {
        return orderId;
    }

    public Money getAmount() {
        return amount;
    }

    public String getTransactionId() {
        return transactionId;
    }

    public PaymentStatus getStatus() {
        return status;
    }

    public String getFailureReason() {
        return failureReason;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getCompletedAt() {
        return completedAt;
    }
}
