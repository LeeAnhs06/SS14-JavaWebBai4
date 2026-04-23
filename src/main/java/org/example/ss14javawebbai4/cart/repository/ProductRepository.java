package org.example.ss14javawebbai4.cart.repository;

import org.example.ss14javawebbai4.cart.domain.Product;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class ProductRepository {

    private final JdbcTemplate jdbcTemplate;

    public ProductRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public Optional<Product> lockById(long id) {
        String sql = """
                SELECT id, name, available_stock, reserved_stock, active
                FROM products
                WHERE id = ?
                FOR UPDATE
                """;
        return jdbcTemplate.query(sql, (rs, rowNum) -> new Product(
                rs.getLong("id"),
                rs.getString("name"),
                rs.getInt("available_stock"),
                rs.getInt("reserved_stock"),
                rs.getBoolean("active")
        ), id).stream().findFirst();
    }

    public int reserveStock(long productId, int quantity) {
        String sql = """
                UPDATE products
                SET available_stock = available_stock - ?,
                    reserved_stock = reserved_stock + ?,
                    updated_at = CURRENT_TIMESTAMP
                WHERE id = ?
                  AND active = TRUE
                  AND available_stock >= ?
                """;
        return jdbcTemplate.update(sql, quantity, quantity, productId, quantity);
    }

    public int confirmReservedToSold(long productId, int quantity) {
        String sql = """
                UPDATE products
                SET reserved_stock = reserved_stock - ?,
                    sold_stock = sold_stock + ?,
                    updated_at = CURRENT_TIMESTAMP
                WHERE id = ?
                  AND reserved_stock >= ?
                """;
        return jdbcTemplate.update(sql, quantity, quantity, productId, quantity);
    }

    public int releaseReserved(long productId, int quantity) {
        String sql = """
                UPDATE products
                SET reserved_stock = reserved_stock - ?,
                    available_stock = available_stock + ?,
                    updated_at = CURRENT_TIMESTAMP
                WHERE id = ?
                  AND reserved_stock >= ?
                """;
        return jdbcTemplate.update(sql, quantity, quantity, productId, quantity);
    }
}

