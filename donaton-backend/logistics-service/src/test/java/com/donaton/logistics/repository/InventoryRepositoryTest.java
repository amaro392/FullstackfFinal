package com.donaton.logistics.repository;

import com.donaton.logistics.model.Inventory;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Pruebas unitarias para el repositorio de inventario.
 * Usa H2 en memoria para no depender de MySQL en testing.
 */
@DataJpaTest
public class InventoryRepositoryTest {

    @Autowired
    private InventoryRepository inventoryRepository;

    @Test
    void testSaveInventory_ShouldPersistCorrectly() {
        Inventory item = new Inventory();
        item.setItemName("Ropa de abrigo");
        item.setQuantity(50);

        Inventory saved = inventoryRepository.save(item);

        assertNotNull(saved.getId());
        assertEquals("Ropa de abrigo", saved.getItemName());
        assertEquals(50, saved.getQuantity());
    }

    @Test
    void testFindAll_ShouldReturnAllItems() {
        Inventory item1 = new Inventory();
        item1.setItemName("Alimentos no perecibles");
        item1.setQuantity(100);

        Inventory item2 = new Inventory();
        item2.setItemName("Medicamentos básicos");
        item2.setQuantity(30);

        inventoryRepository.save(item1);
        inventoryRepository.save(item2);

        List<Inventory> items = inventoryRepository.findAll();
        assertTrue(items.size() >= 2);
    }

    @Test
    void testFindById_ShouldReturnCorrectItem() {
        Inventory item = new Inventory();
        item.setItemName("Frazadas");
        item.setQuantity(20);
        Inventory saved = inventoryRepository.save(item);

        Optional<Inventory> found = inventoryRepository.findById(saved.getId());

        assertTrue(found.isPresent());
        assertEquals("Frazadas", found.get().getItemName());
    }

    @Test
    void testDeleteInventory_ShouldRemoveItem() {
        Inventory item = new Inventory();
        item.setItemName("Útiles escolares");
        item.setQuantity(200);
        Inventory saved = inventoryRepository.save(item);

        inventoryRepository.deleteById(saved.getId());

        Optional<Inventory> found = inventoryRepository.findById(saved.getId());
        assertFalse(found.isPresent());
    }

    @Test
    void testUpdateInventory_ShouldModifyQuantity() {
        Inventory item = new Inventory();
        item.setItemName("Agua embotellada");
        item.setQuantity(500);
        Inventory saved = inventoryRepository.save(item);

        saved.setQuantity(300);
        Inventory updated = inventoryRepository.save(saved);

        assertEquals(300, updated.getQuantity());
    }
}
