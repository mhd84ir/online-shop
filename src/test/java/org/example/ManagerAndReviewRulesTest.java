package org.example;

import java.util.List;
import org.example.cli.ProductView;
import org.example.model.Category;
import org.example.model.Order;
import org.example.model.OrderStatus;
import org.example.model.Product;
import org.example.model.StockChangeReason;
import org.example.model.User;
import org.example.model.UserSession;
import org.example.model.exception.AccessDeniedException;
import org.example.model.exception.AuthenticationRequiredException;
import org.example.model.exception.BusinessRuleViolationException;
import org.example.model.exception.NotFoundException;
import org.example.model.exception.ValidationException;
import org.example.service.ProductInput;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** User stories US-28 to US-36: inventory, reviews, the manager's product and order panels. */
class ManagerAndReviewRulesTest {

    private ShopFixture shop;
    private UserSession manager;
    private UserSession ali;
    private Product vivobook;
    private Category laptops;

    @BeforeEach
    void setUp() {
        shop = new ShopFixture();
        manager = shop.managerSession();
        ali = shop.customerWithAddress("ali@example.com");
        vivobook = shop.productNamed("Vivobook");
        laptops = shop.categories.listActiveCategories().get(0);
    }

    // ---- inventory (US-28, US-29)

    @Test
    void onlyTheManagerSeesAndChangesTheInventory() {
        assertThrows(AccessDeniedException.class, () -> shop.inventory.viewInventory(ali));
        assertThrows(AuthenticationRequiredException.class, () -> shop.inventory.viewInventory(null));
        assertThrows(AccessDeniedException.class, () -> shop.inventory.increaseStock(ali, vivobook.getId(), 1));
        assertEquals(9, shop.inventory.viewInventory(manager).size());
    }

    @Test
    void stockCanGoUpButNeverBelowZeroAndEveryChangeIsRecorded() {
        int before = vivobook.getStockQuantity();

        shop.inventory.increaseStock(manager, vivobook.getId(), 10);

        assertEquals(before + 10, vivobook.getStockQuantity());
        assertThrows(BusinessRuleViolationException.class,
                () -> shop.inventory.decreaseStock(manager, vivobook.getId(), before + 11));
        assertEquals(before + 10, vivobook.getStockQuantity());
        assertThrows(NotFoundException.class, () -> shop.inventory.increaseStock(manager, "nope", 1));
        assertThrows(ValidationException.class, () -> shop.inventory.increaseStock(manager, vivobook.getId(), 0));
        assertTrue(shop.inventory.getStockHistory(manager, vivobook.getId()).stream()
                .anyMatch(c -> c.getReason() == StockChangeReason.MANUAL_INCREASE && c.getDelta() == 10));
    }

    @Test
    void salesAreRecordedInTheStockHistoryToo() {
        shop.paidOrder(ali, vivobook, 2);

        assertTrue(shop.inventory.getStockHistory(manager, vivobook.getId()).stream()
                .anyMatch(c -> c.getReason() == StockChangeReason.ORDER_PAID));
    }

    // ---- reviews (US-30..US-32)

    @Test
    void onlyLoggedInBuyersMayReview() {
        UserSession sara = shop.customer("09123456780");
        Product ideaPad = shop.productNamed("IdeaPad");
        shop.pendingOrder(ali, ideaPad, 1);

        assertThrows(AuthenticationRequiredException.class,
                () -> shop.reviews.submitReview(null, vivobook.getId(), "ok", 4));
        assertThrows(BusinessRuleViolationException.class,
                () -> shop.reviews.submitReview(sara, vivobook.getId(), "ok", 4));
        assertThrows(BusinessRuleViolationException.class,
                () -> shop.reviews.submitReview(ali, ideaPad.getId(), "ok", 4));
    }

    @Test
    void reviewTextAndRatingMustBeValidAndRejectedReviewsStoreNothing() {
        shop.paidOrder(ali, vivobook, 1);

        assertThrows(ValidationException.class, () -> shop.reviews.submitReview(ali, vivobook.getId(), "  ", 4));
        assertThrows(ValidationException.class,
                () -> shop.reviews.submitReview(ali, vivobook.getId(), "x".repeat(501), 4));
        assertThrows(ValidationException.class, () -> shop.reviews.submitReview(ali, vivobook.getId(), "ok", 0));
        assertThrows(ValidationException.class, () -> shop.reviews.submitReview(ali, vivobook.getId(), "ok", 6));
        assertTrue(shop.reviews.getProductReviews(vivobook.getId()).isEmpty());
    }

    @Test
    void storedReviewsAreShownWithoutPersonalDetails() {
        shop.paidOrder(ali, vivobook, 1);

        shop.reviews.submitReview(ali, vivobook.getId(), "لپ‌تاپ عالی", 4);

        assertEquals(1, shop.reviews.getProductReviews(vivobook.getId()).size());
        assertEquals(4.0, vivobook.getAverageRating(), 1e-9);
        String shown = ProductView.review(shop.reviews.getProductReviews(vivobook.getId()).get(0));
        assertFalse(shown.contains("ali@example.com"));
    }

    // ---- manager panel (US-33..US-35)

    @Test
    void onlyTheManagerCanCreateEditAndDeactivateProducts() {
        ProductInput input = new ProductInput("x", "", "b", 1, 1, laptops.getId(), List.of());
        Product headset = shop.productAdmin.createProduct(manager,
                new ProductInput("هدفون جدید", "d", "b", 1000, 5, laptops.getId(), List.of()));

        assertThrows(AccessDeniedException.class, () -> shop.productAdmin.createProduct(ali, input));
        assertThrows(AccessDeniedException.class, () -> shop.productAdmin.updateProduct(ali, headset.getId(), input));
        assertThrows(AccessDeniedException.class, () -> shop.productAdmin.deactivateProduct(ali, headset.getId()));
        assertTrue(shop.catalog.listActiveProducts().contains(headset));
    }

    @Test
    void productCreationRequiresNameAndCategory() {
        assertThrows(ValidationException.class, () -> shop.productAdmin.createProduct(manager,
                new ProductInput(" ", "", "b", 1, 1, laptops.getId(), List.of())));
        assertThrows(ValidationException.class, () -> shop.productAdmin.createProduct(manager,
                new ProductInput("x", "", "b", 1, 1, null, List.of())));
        assertThrows(ValidationException.class, () -> shop.productAdmin.createProduct(manager,
                new ProductInput("x", "", "b", 1, 1, "nope", List.of())));
    }

    @Test
    void anInvalidEditChangesNothingAndAValidOneRecordsTheStockChange() {
        Product headset = shop.productAdmin.createProduct(manager,
                new ProductInput("هدفون جدید", "d", "b", 1000, 5, laptops.getId(), List.of()));

        assertThrows(NotFoundException.class, () -> shop.productAdmin.updateProduct(manager, "nope",
                new ProductInput("y", "", "b", 1, 1, laptops.getId(), List.of())));
        assertThrows(ValidationException.class, () -> shop.productAdmin.updateProduct(manager, headset.getId(),
                new ProductInput("y", "", "b", -5, 1, laptops.getId(), List.of())));
        assertThrows(ValidationException.class, () -> shop.productAdmin.updateProduct(manager, headset.getId(),
                new ProductInput("y", "", "b", 5, -1, laptops.getId(), List.of())));
        assertThrows(ValidationException.class, () -> shop.productAdmin.updateProduct(manager, headset.getId(),
                new ProductInput("", "", "b", 5, 1, laptops.getId(), List.of())));
        assertEquals("هدفون جدید", headset.getName());
        assertEquals(1000, headset.getPrice().amount());
        assertEquals(5, headset.getStockQuantity());

        shop.productAdmin.updateProduct(manager, headset.getId(),
                new ProductInput("هدفون جدید", "d", "b", 2000, 9, laptops.getId(), List.of()));
        assertEquals(2000, headset.getPrice().amount());
        assertEquals(9, headset.getStockQuantity());
        assertEquals(1, headset.getStockHistory().size());
    }

    @Test
    void aDeactivatedProductIsHiddenNotPurchasableAndKeepsPastOrders() {
        Order order = shop.paidOrder(ali, vivobook, 1);

        shop.productAdmin.deactivateProduct(manager, vivobook.getId());

        assertFalse(shop.catalog.listActiveProducts().contains(vivobook));
        assertTrue(shop.catalog.searchProducts("Vivobook").isEmpty());
        assertThrows(BusinessRuleViolationException.class, () -> shop.carts.addToCart(ali, vivobook.getId(), 1));
        assertTrue(shop.orders.viewMyOrder(ali, order.getId()).getItems().get(0).productName().contains("Vivobook"));
    }

    // ---- order management (US-36)

    @Test
    void onlyTheManagerSeesAndFiltersAllOrders() {
        shop.paidOrder(ali, vivobook, 1);
        shop.pendingOrder(ali, shop.productNamed("IdeaPad"), 1);

        assertThrows(AccessDeniedException.class, () -> shop.orderAdmin.listAllOrders(ali));
        assertThrows(AuthenticationRequiredException.class, () -> shop.orderAdmin.listAllOrders(null));
        assertEquals(2, shop.orderAdmin.listAllOrders(manager).size());
        assertEquals(1, shop.orderAdmin.filterOrdersByStatus(manager, OrderStatus.PAID).size());
        assertEquals(1, shop.orderAdmin.filterOrdersByStatus(manager, OrderStatus.PENDING_PAYMENT).size());
        assertThrows(ValidationException.class, () -> shop.orderAdmin.filterOrdersByStatus(manager, null));
    }

    @Test
    void theManagerHasNoCart() {
        assertThrows(AccessDeniedException.class, () -> shop.carts.viewCart(manager));
    }
}
