package org.example.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import org.example.model.exception.BusinessRuleViolationException;
import org.example.model.exception.NotFoundException;
import org.example.model.exception.ValidationException;

/** The products a customer intends to buy. Every customer owns exactly one cart. */
public class Cart {

    private final String id;
    private final String ownerId;
    private final List<CartItem> items = new ArrayList<>();

    public Cart(String ownerId) {
        this.id = IdGenerator.newId();
        this.ownerId = Validation.requireText(ownerId, "صاحب سبد خرید مشخص نیست.");
    }

    /** Adds a product, or raises the quantity when it is already in the cart. */
    public void addProduct(Product product, int quantity) {
        if (quantity < 1) {
            throw new ValidationException("تعداد باید حداقل ۱ باشد.");
        }
        if (!product.isActive()) {
            throw new BusinessRuleViolationException("محصول غیرفعال قابل خرید نیست.");
        }
        if (product.getStockQuantity() == 0) {
            throw new BusinessRuleViolationException("این محصول ناموجود است.");
        }
        Optional<CartItem> existing = findItem(product.getId());
        int requestedTotal = existing.map(CartItem::getQuantity).orElse(0) + quantity;
        requireWithinStock(product, requestedTotal);
        if (existing.isPresent()) {
            existing.get().setQuantity(requestedTotal);
        } else {
            items.add(new CartItem(product, quantity));
        }
    }

    public void changeQuantity(String productId, int newQuantity) {
        CartItem item = getItem(productId);
        if (newQuantity < 1) {
            throw new ValidationException("تعداد باید حداقل ۱ باشد.");
        }
        requireWithinStock(item.getProduct(), newQuantity);
        item.setQuantity(newQuantity);
    }

    public void removeProduct(String productId) {
        items.remove(getItem(productId));
    }

    public void clear() {
        items.clear();
    }

    public boolean isEmpty() {
        return items.isEmpty();
    }

    public boolean belongsTo(String userId) {
        return ownerId.equals(userId);
    }

    /** Number of different products in the cart. */
    public int getItemCount() {
        return items.size();
    }

    /** Sum of all quantities. */
    public int getTotalQuantity() {
        return items.stream().mapToInt(CartItem::getQuantity).sum();
    }

    public Money getTotalAmount() {
        return items.stream().map(CartItem::subtotal).reduce(Money.ZERO, Money::plus);
    }

    private Optional<CartItem> findItem(String productId) {
        return items.stream().filter(item -> item.getProduct().getId().equals(productId)).findFirst();
    }

    private CartItem getItem(String productId) {
        return findItem(productId)
                .orElseThrow(() -> new NotFoundException("این محصول در سبد خرید شما وجود ندارد."));
    }

    private static void requireWithinStock(Product product, int quantity) {
        if (quantity > product.getStockQuantity()) {
            throw new BusinessRuleViolationException(
                    "تعداد انتخاب‌شده بیشتر از موجودی است (موجودی: " + product.getStockQuantity() + ").");
        }
    }

    public String getId() {
        return id;
    }

    public String getOwnerId() {
        return ownerId;
    }

    public List<CartItem> getItems() {
        return Collections.unmodifiableList(items);
    }
}
