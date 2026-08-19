package com.Rajkumar.InventoryManagment.repository;

import com.Rajkumar.InventoryManagment.model.Product;
import org.springframework.data.jpa.domain.Specification;

/**
 * Built via Criteria API instead of a hand-written JPQL string with
 * ":param IS NULL OR ..." conditions. When category/search is blank we
 * simply don't add a predicate for it, so there's never a null-typed bind
 * parameter for Postgres to choke on (the original 500s: "function
 * lower(bytea) does not exist" / "operator does not exist: text ~~ bytea").
 */
public final class ProductSpecifications {

    private ProductSpecifications() {
    }

    public static Specification<Product> hasCategory(String category) {
        if (category == null || category.isBlank()) {
            return null;
        }
        String value = category.trim().toLowerCase();
        return (root, query, cb) -> cb.equal(cb.lower(root.get("category")), value);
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
        return Specification.where(hasCategory(category)).and(matchesSearch(search));
    }
}