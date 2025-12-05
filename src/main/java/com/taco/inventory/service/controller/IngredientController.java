package com.taco.inventory.service.controller;


import com.taco.inventory.service.model.Ingredient;
import com.taco.inventory.service.repository.IngredientRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/v1/ingredients")
@Validated // Enable validation for method parameters
public class IngredientController {

    @Autowired
    private IngredientRepository ingredientRepository;

    @GetMapping
    public List<Ingredient> getAllIngredients() {
        return ingredientRepository.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Ingredient> getIngredientById(@PathVariable Long id) {
        return ingredientRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Ingredient not found with id: " + id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Ingredient createIngredient(@Valid @RequestBody Ingredient ingredient) {
        return ingredientRepository.save(ingredient);
    }

    @PutMapping("/{id}/stock")
    public ResponseEntity<Ingredient> updateIngredientStock(
            @PathVariable Long id,
            @RequestParam("amount") Integer amount) {

        return ingredientRepository.findById(id)
                .map(ingredient -> {
                    int newStock = ingredient.getStockQuantity() + amount;

                    if (newStock < 0) {
                        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "No stoc, Stock actual: " + ingredient.getStockQuantity());
                    }

                    ingredient.setStockQuantity(newStock);
                    return ResponseEntity.ok(ingredientRepository.save(ingredient));
                })
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "not found ingredient: " + id));
    }
}

