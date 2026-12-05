package org.example;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.example.model.Category;
import org.example.model.Money;
import org.example.model.Product;
import org.example.model.ProductFilter;
import org.example.model.ProductSortOption;
import org.example.model.Rating;
import org.example.model.UserSession;
import org.example.model.exception.NotFoundException;
import org.example.model.exception.ValidationException;
import org.example.service.ProductInput;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** User stories US-08 to US-14: listing, searching, filtering, sorting and categories. */
class CatalogRulesTest {

    private ShopFixture shop;
    private UserSession manager;
    private Category laptops;

    @BeforeEach
    void setUp() {
        shop = new ShopFixture();
        manager = shop.managerSession();
        laptops = shop.categories.listActiveCategories().get(0);
    }

    @Test
    void onlyActiveProductsAreListedAndNoneIsNegative() {
        List<Product> active = shop.products.listActiveProducts();

        assertEquals(8, active.size());
        assertEquals(9, shop.products.listAllProducts(manager).size());
        assertTrue(active.stream().allMatch(p -> p.isActive() && p.getStockQuantity() >= 0));
    }

    @Test
    void productsWithNegativePriceOrStockCannotBeCreated() {
        assertThrows(ValidationException.class, () -> shop.products.createProduct(manager,
                new ProductInput("x", "", "b", -1, 1, laptops.getId(), List.of())));
        assertThrows(ValidationException.class, () -> shop.products.createProduct(manager,
                new ProductInput("x", "", "b", 1, -1, laptops.getId(), List.of())));
    }

    @Test
    void detailsOfAMissingProductAreNotFound() {
        assertThrows(NotFoundException.class, () -> shop.products.getProductDetails("missing"));
    }

    @Test
    void searchFindsActiveProductsOnly() {
        assertEquals(3, shop.products.searchProducts("لپ‌تاپ").size());
        assertTrue(shop.products.searchProducts("M90").isEmpty());
        assertTrue(shop.products.searchProducts("zzzz").isEmpty());
    }

    @Test
    void searchTermMustBeNonEmptyAndAtMostOneHundredCharacters() {
        assertThrows(ValidationException.class, () -> shop.products.searchProducts("a".repeat(101)));
        assertTrue(shop.products.searchProducts("a".repeat(100)).isEmpty());
        assertThrows(ValidationException.class, () -> shop.products.searchProducts("  "));
    }

    @Test
    void filterRejectsInvalidCriteria() {
        assertThrows(ValidationException.class,
                () -> ProductFilter.none().withPriceRange(Money.of(10), Money.of(5)));
        assertThrows(ValidationException.class, () -> ProductFilter.none().withPriceRange(Money.of(-1), null));
        assertThrows(ValidationException.class, () -> Rating.of(6));
        assertThrows(ValidationException.class, () -> Rating.of(0));
        assertThrows(NotFoundException.class,
                () -> shop.products.filterProducts(ProductFilter.none().inCategory("nope")));
    }

    @Test
    void filterCombinesCategoryPriceBrandAndAvailability() {
        assertEquals(2, shop.products.filterProducts(ProductFilter.none().inCategory(laptops.getId())
                .withPriceRange(Money.of(30_000_000), null)).size());
        assertEquals(2, shop.products.filterProducts(ProductFilter.none().withBrand("لاجیتک")).size());
        assertEquals(7, shop.products.filterProducts(ProductFilter.none().availableOnly()).size());
    }

    @Test
    void sortingUsesOnlyTheDefinedOptions() {
        List<Product> active = shop.products.listActiveProducts();

        List<Product> cheapest = shop.products.sortProducts(active, ProductSortOption.CHEAPEST);
        assertEquals(1_800_000, cheapest.get(0).getPrice().amount());
        assertEquals(68_000_000, cheapest.get(cheapest.size() - 1).getPrice().amount());
        assertEquals(68_000_000,
                shop.products.sortProducts(active, ProductSortOption.MOST_EXPENSIVE).get(0).getPrice().amount());
        assertThrows(ValidationException.class, () -> shop.products.sortProducts(active, null));
    }

    @Test
    void onlyActiveNamedCategoriesAreShown() {
        assertEquals(3, shop.categories.listActiveCategories().size());
        assertThrows(ValidationException.class, () -> shop.categories.createCategory(manager, "  "));
    }

    @Test
    void productsOfACategoryAreActiveOnesAndTheCategoryMustExist() {
        assertEquals(3, shop.products.listProductsOfCategory(laptops.getId()).size());
        assertThrows(NotFoundException.class, () -> shop.products.listProductsOfCategory("nope"));

        Category empty = shop.categories.createCategory(manager, "خالی");
        assertTrue(shop.products.listProductsOfCategory(empty.getId()).isEmpty());
    }

    @Test
    void ratingsDriveTheRatingFilterAndTheOrderings() {
        Product vivobook = shop.productNamed("Vivobook");
        UserSession ali = shop.customerWithAddress("ali@example.com");
        shop.paidOrder(ali, vivobook, 2);
        shop.reviews.submitReview(ali, vivobook.getId(), "عالی", 4);

        assertEquals(1, shop.products.filterProducts(ProductFilter.none().withMinRating(Rating.of(4))).size());
        assertSame(vivobook,
                shop.products.sortProducts(shop.activeProducts(), ProductSortOption.HIGHEST_RATED).get(0));
        assertSame(vivobook,
                shop.products.sortProducts(shop.activeProducts(), ProductSortOption.MOST_POPULAR).get(0));
    }
}
