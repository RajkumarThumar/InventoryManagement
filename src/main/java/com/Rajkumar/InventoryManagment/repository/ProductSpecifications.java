package com.Rajkumar.InventoryManagment.repository;

import com.Rajkumar.InventoryManagment.model.Product;
import org.springframework.data.jpa.domain.Specification;

/**
 * Builds optional Product filters using the JPA Criteria API.
 *
 * Blank/null category and search values are simply ignored.
 * An unrestricted Specification is returned when no filters are supplied,
 * so JpaSpecificationExecutor never receives a null Specification.
 */
public final class ProductSpecifications {

    private ProductSpecifications() {
    }

    public static Specification<Product> hasCategory(String category) {
        if (category == null || category.isBlank()) {
            return null;
        }

        String value = category.trim().toLowerCase();

        return (root, query, cb) ->
                cb.equal(
                        cb.lower(root.get("category")),
                        value
                );
    }

    public static Specification<Product> matchesSearch(String search) {
        if (search == null || search.isBlank()) {
            return null;
        }

        String pattern = "%" + search.trim().toLowerCase() + "%";

        return (root, query, cb) -> cb.or(
                cb.like(cb.lower(root.get("name")), pattern),
                cb.like(cb.lower(root.get("sku")), pattern)
        );
    }

    public static Specification<Product> build(String category, String search) {
        Specification<Product> categorySpec = hasCategory(category);
        Specification<Product> searchSpec = matchesSearch(search);

        if (categorySpec == null && searchSpec == null) {
            return (root, query, cb) -> cb.conjunction();
        }

        if (categorySpec == null) {
            return searchSpec;
        }

        if (searchSpec == null) {
            return categorySpec;
        }

        return categorySpec.and(searchSpec);
    }
}