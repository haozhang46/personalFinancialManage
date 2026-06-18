package com.pfm.backend.category.web;

import com.pfm.backend.category.service.CategoryService;
import com.pfm.backend.category.web.dto.*;
import com.pfm.backend.security.CurrentUser;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@Tag(name = "Categories")
@RestController
@RequestMapping("/api/categories")
public class CategoryController {
    private final CategoryService categoryService;

    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @Operation(summary = "List all categories for the current user")
    @GetMapping
    public List<CategoryResponse> list(@CurrentUser Long userId) {
        return categoryService.list(userId);
    }

    @Operation(summary = "Create a category")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CategoryResponse create(@CurrentUser Long userId,
                                   @Valid @RequestBody CreateCategoryRequest req) {
        return categoryService.create(userId, req);
    }

    @Operation(summary = "Update a category")
    @PutMapping("/{id}")
    public CategoryResponse update(@CurrentUser Long userId,
                                   @PathVariable Long id,
                                   @Valid @RequestBody UpdateCategoryRequest req) {
        return categoryService.update(userId, id, req);
    }

    @Operation(summary = "Delete a category")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@CurrentUser Long userId, @PathVariable Long id) {
        categoryService.delete(userId, id);
    }
}
