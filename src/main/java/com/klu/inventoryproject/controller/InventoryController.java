package com.klu.inventoryproject.controller;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;

import java.util.*;

@RestController
@RequestMapping("/inventory")
public class InventoryController {

    private List<Item> items = new ArrayList<>();
    private int idCounter = 300;

    // ADD ITEM
    @PostMapping
    public ResponseEntity<Item> addItem(@RequestBody Item i) {
        i.setId(++idCounter);
        items.add(i);
        return new ResponseEntity<>(i, HttpStatus.CREATED);
    }

    // GET ALL ITEMS
    @GetMapping
    public List<Item> getAll(@RequestParam(required = false) String category) {
        if (category == null) return items;

        List<Item> result = new ArrayList<>();
        for (Item i : items) {
            if (i.getCategory().equalsIgnoreCase(category)) {
                result.add(i);
            }
        }
        return result;
    }

    // GET BY ID
    @GetMapping("/{id}")
    public ResponseEntity<?> getById(@PathVariable int id) {
        for (Item i : items) {
            if (i.getId() == id) {
                return ResponseEntity.ok(i);
            }
        }
        return ResponseEntity.status(404).body("Item not found");
    }

    // UPDATE ITEM
    @PutMapping("/{id}")
    public ResponseEntity<?> updateItem(@PathVariable int id,
                                        @RequestBody Item newItem) {
        for (Item i : items) {
            if (i.getId() == id) {
                i.setItemName(newItem.getItemName());
                i.setCategory(newItem.getCategory());
                i.setPrice(newItem.getPrice());
                i.setQuantity(newItem.getQuantity());
                i.setReorderLevel(newItem.getReorderLevel());
                return ResponseEntity.ok(i);
            }
        }
        return ResponseEntity.status(404).body("Item not found");
    }

    // DELETE ITEM
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteItem(@PathVariable int id) {
        Iterator<Item> it = items.iterator();
        while (it.hasNext()) {
            if (it.next().getId() == id) {
                it.remove();
                return ResponseEntity.ok("Item deleted successfully");
            }
        }
        return ResponseEntity.status(404).body("Item not found");
    }

    // SEARCH (name / category / lowStock)
    @GetMapping("/search")
    public List<Item> search(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) Boolean lowStock) {

        List<Item> result = new ArrayList<>();

        for (Item i : items) {
            boolean matchName =
                    (name == null || i.getItemName().toLowerCase().contains(name.toLowerCase()));
            boolean matchCategory =
                    (category == null || i.getCategory().equalsIgnoreCase(category));
            boolean matchLowStock =
                    (lowStock == null || (lowStock && i.getQuantity() <= i.getReorderLevel()));

            if (matchName && matchCategory && matchLowStock) {
                result.add(i);
            }
        }
        return result;
    }
}

/* ===== MODEL CLASS ===== */
class Item {

    private int id;
    private String itemName;
    private String category;
    private double price;
    private int quantity;
    private int reorderLevel;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getItemName() { return itemName; }
    public void setItemName(String itemName) { this.itemName = itemName; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public int getReorderLevel() { return reorderLevel; }
    public void setReorderLevel(int reorderLevel) {
        this.reorderLevel = reorderLevel;
    }
}
