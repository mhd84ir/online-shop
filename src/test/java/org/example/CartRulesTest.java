package org.example;

import org.example.model.Cart;
import org.example.model.Product;
import org.example.model.User;
import org.example.model.UserSession;
import org.example.model.exception.AuthenticationRequiredException;
import org.example.model.exception.BusinessRuleViolationException;
import org.example.model.exception.NotFoundException;
import org.example.model.exception.ValidationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** User stories US-15 to US-19: the shopping cart. */
class CartRulesTest {

    private ShopFixture shop;
    private UserSession ali;
    private Product vivobook;
    private Product macbook;

    @BeforeEach
    void setUp() {
        shop = new ShopFixture();
        ali = shop.customer("ali@example.com");
        vivobook = shop.productNamed("Vivobook");
        macbook = shop.productNamed("MacBook");
    }

    @Test
    void addingAnExistingProductRaisesItsQuantity() {
        shop.carts.addToCart(ali, vivobook.getId(), 2);
        shop.carts.addToCart(ali, vivobook.getId(), 1);

        Cart cart = shop.carts.viewCart(ali);

        assertEquals(1, cart.getItemCount());
        assertEquals(3, cart.getTotalQuantity());
    }

    @Test
    void unavailableProductsAndExcessQuantitiesAreRejected() {
        Product outOfStock = shop.productAdmin.listAllProducts(shop.managerSession()).stream()
                .filter(p -> p.getStockQuantity() == 0).findFirst().orElseThrow();
        shop.carts.addToCart(ali, vivobook.getId(), 3);

        assertThrows(BusinessRuleViolationException.class, () -> shop.carts.addToCart(ali, outOfStock.getId(), 1));
        assertThrows(BusinessRuleViolationException.class, () -> shop.carts.addToCart(ali, macbook.getId(), 3));
        assertThrows(BusinessRuleViolationException.class, () -> shop.carts.addToCart(ali, vivobook.getId(), 6));
        assertThrows(ValidationException.class, () -> shop.carts.addToCart(ali, vivobook.getId(), 0));
    }

    @Test
    void theTotalIsComputedByTheSystemAndGuestsCannotSeeACart() {
        shop.carts.addToCart(ali, vivobook.getId(), 3);

        assertEquals(3 * 32_000_000L, shop.carts.viewCart(ali).getTotalAmount().amount());
        assertThrows(AuthenticationRequiredException.class, () -> shop.carts.viewCart(null));
    }

    @Test
    void changingTheQuantityKeepsItBetweenOneAndTheStock() {
        shop.carts.addToCart(ali, vivobook.getId(), 3);

        assertThrows(ValidationException.class, () -> shop.carts.changeQuantity(ali, vivobook.getId(), 0));
        assertThrows(BusinessRuleViolationException.class, () -> shop.carts.changeQuantity(ali, vivobook.getId(), 9));

        shop.carts.changeQuantity(ali, vivobook.getId(), 2);
        assertEquals(64_000_000L, shop.carts.viewCart(ali).getTotalAmount().amount());
    }

    @Test
    void everyCustomerHasHisOwnCart() {
        UserSession sara = shop.customer("09123456780");
        shop.carts.addToCart(ali, vivobook.getId(), 1);

        assertTrue(shop.carts.viewCart(sara).isEmpty());
        assertThrows(NotFoundException.class, () -> shop.carts.changeQuantity(sara, vivobook.getId(), 1));
    }

    @Test
    void removingNeedsTheProductToBeInTheCart() {
        shop.carts.addToCart(ali, vivobook.getId(), 1);

        assertThrows(NotFoundException.class, () -> shop.carts.removeFromCart(ali, macbook.getId()));

        shop.carts.addToCart(ali, macbook.getId(), 1);
        shop.carts.removeFromCart(ali, macbook.getId());
        assertEquals(1, shop.carts.viewCart(ali).getItemCount());
    }

    @Test
    void clearingTheCartZeroesCountsAndTotal() {
        shop.carts.addToCart(ali, vivobook.getId(), 2);

        Cart cart = shop.carts.clearCart(ali);

        assertEquals(0, cart.getItemCount());
        assertEquals(0, cart.getTotalQuantity());
        assertTrue(cart.getTotalAmount().isZero());
    }
}
