package com.vishwa.ecommerce.service;

import java.util.Set;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.vishwa.ecommerce.repository.CartItemRepository;
import com.vishwa.ecommerce.repository.OrderItemRepository;
import com.vishwa.ecommerce.exception.BadRequestException;

import com.vishwa.ecommerce.dto.PagedResponse;
import com.vishwa.ecommerce.dto.ProductRequest;
import com.vishwa.ecommerce.dto.ProductResponse;
import com.vishwa.ecommerce.entity.Category;
import com.vishwa.ecommerce.entity.Product;
import com.vishwa.ecommerce.exception.ResourceNotFoundException;
import com.vishwa.ecommerce.repository.CategoryRepository;
import com.vishwa.ecommerce.repository.ProductRepository;

@Service
public class ProductService {

    // Only these fields may be used for sorting (stops invalid or abusive "sortBy" values)
    private static final Set<String> SORTABLE_FIELDS =
            Set.of("id", "name", "price", "createdAt", "stockQuantity");
    private static final int MAX_PAGE_SIZE = 50;

         private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final CartItemRepository cartItemRepository;
    private final OrderItemRepository orderItemRepository;

    public ProductService(ProductRepository productRepository,
                          CategoryRepository categoryRepository,
                          CartItemRepository cartItemRepository,
                          OrderItemRepository orderItemRepository) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
        this.cartItemRepository = cartItemRepository;
        this.orderItemRepository = orderItemRepository;
    }

    @Transactional(readOnly = true)
    public PagedResponse<ProductResponse> search(String keyword, Long categoryId,
                                                 int page, int size,
                                                 String sortBy, String direction) {
        String field = SORTABLE_FIELDS.contains(sortBy) ? sortBy : "id";
        Sort.Direction dir = "desc".equalsIgnoreCase(direction) ? Sort.Direction.DESC : Sort.Direction.ASC;
        int safeSize = Math.min(Math.max(size, 1), MAX_PAGE_SIZE);
        int safePage = Math.max(page, 0);

        Pageable pageable = PageRequest.of(safePage, safeSize, Sort.by(dir, field));
        String safeKeyword = keyword == null ? "" : keyword.trim();

        Page<Product> result = productRepository.search(safeKeyword, categoryId, pageable);
        return PagedResponse.from(result.map(ProductResponse::from));
    }

    @Transactional(readOnly = true)
    public ProductResponse getById(Long id) {
        return ProductResponse.from(findOrThrow(id));
    }

    @Transactional
    public ProductResponse create(ProductRequest request) {
        Product product = new Product();
        applyRequest(product, request);
        return ProductResponse.from(productRepository.save(product));
    }

    @Transactional
    public ProductResponse update(Long id, ProductRequest request) {
        Product product = findOrThrow(id);
        applyRequest(product, request);
        return ProductResponse.from(product); // dirty checking saves the changes on commit
    }

    @Transactional
    public ProductResponse updateStock(Long id, int stockQuantity) {
        Product product = findOrThrow(id);
        product.setStockQuantity(stockQuantity);
        return ProductResponse.from(product);
    }

          @Transactional
    public void delete(Long id) {
        Product product = findOrThrow(id);

        // Old orders must keep their product reference, so such products cannot be deleted
        if (orderItemRepository.existsByProductId(id)) {
            throw new BadRequestException(
                    "This product is part of existing orders and cannot be deleted. "
                    + "Set its stock to 0 instead.");
        }
        cartItemRepository.deleteByProductId(id); // remove it from all carts first
        productRepository.delete(product);
    }

    // Copies request data into the entity (shared by create and update)
    private void applyRequest(Product product, ProductRequest request) {
        Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Category not found with id " + request.getCategoryId()));

        if (product.getSeller() != null
            && !product.getSeller().getAllowedCategory().getId().equals(category.getId())) {
            throw new BadRequestException("Seller products must remain in the seller's authorized category");
        }

        product.setName(request.getName().trim());
        product.setDescription(blankToNull(request.getDescription()));
        product.setPrice(request.getPrice());
        product.setStockQuantity(request.getStockQuantity());
        product.setImageUrl(blankToNull(request.getImageUrl()));
        product.setCategory(category);
    }

    private Product findOrThrow(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id " + id));
    }

    private String blankToNull(String text) {
        return (text == null || text.isBlank()) ? null : text.trim();
    }
}