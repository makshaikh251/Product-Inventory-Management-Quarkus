package org.example.domain.policy;

import org.example.domain.model.Product;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DefaultLowStockPolicyTest {

    @Test
    void isLowStock_shouldRespectThresholdDefault5() {
        DefaultLowStockPolicy policy = new DefaultLowStockPolicy();
        Product p = new Product();
        p.setName("Pencil");

        p.setStock(6);
        assertFalse(policy.isLowStock(p));

        p.setStock(5);
        assertTrue(policy.isLowStock(p));

        p.setStock(0);
        assertTrue(policy.isLowStock(p));
    }
}
