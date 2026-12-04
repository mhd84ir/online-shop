package org.example.service;

import java.util.List;

/** Raw product fields typed by the manager, before validation. */
public record ProductInput(
        String name,
        String description,
        String brand,
        long price,
        int stockQuantity,
        String categoryId,
        List<String> imageUrls) {
}
