package com.vishwa.ecommerce.service;

import java.util.List;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.vishwa.ecommerce.dto.CategoryRequest;
import com.vishwa.ecommerce.dto.CategoryResponse;
import com.vishwa.ecommerce.entity.Category;
import com.vishwa.ecommerce.exception.BadRequestException;
import com.vishwa.ecommerce.exception.DuplicateResourceException;
import com.vishwa.ecommerce.exception.ResourceNotFoundException;
import com.vishwa.ecommerce.repository.CategoryRepository;
import com.vishwa.ecommerce.repository.ProductRepository;
import com.vishwa.ecommerce.repository.SellerRepository;

@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;
    private final SellerRepository sellerRepository;

    public CategoryService(CategoryRepository categoryRepository, ProductRepository productRepository,
                           SellerRepository sellerRepository) {
        this.categoryRepository = categoryRepository;
        this.productRepository = productRepository;
        this.sellerRepository = sellerRepository;
    }

    @Transactional(readOnly = true)
    public List<CategoryResponse> getAll() {
        return categoryRepository.findAll(Sort.by("name")).stream()
                .map(CategoryResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public CategoryResponse getById(Long id) {
        return CategoryResponse.from(findOrThrow(id));
    }

    @Transactional
    public CategoryResponse create(CategoryRequest request) {
        String name = request.getName().trim();
        if (categoryRepository.existsByName(name)) {
            throw new DuplicateResourceException("Category already exists: " + name);
        }
        Category category = new Category(name, clean(request.getDescription()));
        return CategoryResponse.from(categoryRepository.save(category));
    }

    @Transactional
    public CategoryResponse update(Long id, CategoryRequest request) {
        Category category = findOrThrow(id);
        String name = request.getName().trim();

        if (!category.getName().equalsIgnoreCase(name) && categoryRepository.existsByName(name)) {
            throw new DuplicateResourceException("Category already exists: " + name);
        }
        category.setName(name);
        category.setDescription(clean(request.getDescription()));
        // No save() needed: the entity is "managed", so Hibernate detects the change and updates on commit (dirty checking)
        return CategoryResponse.from(category);
    }

    @Transactional
    public void delete(Long id) {
        Category category = findOrThrow(id);
        if (productRepository.existsByCategoryId(id) || sellerRepository.existsByAllowedCategory_Id(id)) {
            throw new BadRequestException("Cannot delete category: products or sellers still use it");
        }
        categoryRepository.delete(category);
    }

    private Category findOrThrow(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with id " + id));
    }

    private String clean(String text) {
        return (text == null || text.isBlank()) ? null : text.trim();
    }
}