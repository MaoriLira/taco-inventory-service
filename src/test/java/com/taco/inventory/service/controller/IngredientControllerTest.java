package com.taco.inventory.service.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.taco.inventory.service.model.Ingredient;
import com.taco.inventory.service.model.IngredientType;
import com.taco.inventory.service.repository.IngredientRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.InjectMocks;
import org.mockito.MockitoAnnotations;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;


public class IngredientControllerTest {

    private MockMvc mockMvc;

    @Mock
    private IngredientRepository ingredientRepository;

    private ObjectMapper objectMapper;

    @InjectMocks
    private IngredientController ingredientController;

    private Ingredient flourTortilla;
    private Ingredient groundBeef;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        mockMvc = MockMvcBuilders.standaloneSetup(ingredientController).build();
        objectMapper = new ObjectMapper();

        flourTortilla = new Ingredient(1L, "Flour Tortilla", IngredientType.TORTILLA, 100, new BigDecimal("0.50"));
        groundBeef = new Ingredient(2L, "Ground Beef", IngredientType.MEAT, 50, new BigDecimal("2.50"));
    }

        @Test
        void shouldReturnAllIngredients () throws Exception {
            List<Ingredient> ingredients = Arrays.asList(flourTortilla, groundBeef);
            when(ingredientRepository.findAll()).thenReturn(ingredients);

            mockMvc.perform(get("/api/v1/ingredients"))
                    .andExpect(status().isOk())
                    .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                    .andExpect(jsonPath("$", hasSize(2)))
                    .andExpect(jsonPath("$[0].name", is("Flour Tortilla")))
                    .andExpect(jsonPath("$[1].name", is("Ground Beef")));
        }

        @Test
        void shouldCreateNewIngredient () throws Exception {
            Ingredient newIngredient = new Ingredient(null, "Cheddar Cheese", IngredientType.CHEESE, 200, new BigDecimal("1.20"));
            Ingredient savedIngredient = new Ingredient(3L, "Cheddar Cheese", IngredientType.CHEESE, 200, new BigDecimal("1.20"));

            when(ingredientRepository.save(any(Ingredient.class))).thenReturn(savedIngredient);

            mockMvc.perform(post("/api/v1/ingredients")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(newIngredient)))
                    .andExpect(status().isCreated())
                    .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                    .andExpect(jsonPath("$.id", is(3)))
                    .andExpect(jsonPath("$.name", is("Cheddar Cheese")))
                    .andExpect(jsonPath("$.type", is("CHEESE")));
        }

        @Test
        void shouldUpdateIngredientStock () throws Exception {
            int newStockQuantity = 150;
            Ingredient updatedFlourTortilla = new Ingredient(1L, "Flour Tortilla", IngredientType.TORTILLA, newStockQuantity, new BigDecimal("0.50"));

            when(ingredientRepository.findById(anyLong())).thenReturn(Optional.of(flourTortilla));
            when(ingredientRepository.save(any(Ingredient.class))).thenReturn(updatedFlourTortilla);

            mockMvc.perform(put("/api/v1/ingredients/{id}/stock", 1L)
                            .param("newStockQuantity", String.valueOf(newStockQuantity)))
                    .andExpect(status().isOk())
                    .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                    .andExpect(jsonPath("$.id", is(1)))
                    .andExpect(jsonPath("$.stockQuantity", is(newStockQuantity)));
        }

}