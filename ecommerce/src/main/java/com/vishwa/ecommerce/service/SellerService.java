package com.vishwa.ecommerce.service;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.vishwa.ecommerce.dto.PagedResponse;
import com.vishwa.ecommerce.dto.ProductResponse;
import com.vishwa.ecommerce.dto.SellerDashboardResponse;
import com.vishwa.ecommerce.dto.SellerApplicationRequest;
import com.vishwa.ecommerce.dto.SellerOrderResponse;
import com.vishwa.ecommerce.dto.SellerProductRequest;
import com.vishwa.ecommerce.dto.SellerRegisterRequest;
import com.vishwa.ecommerce.dto.SellerResponse;
import com.vishwa.ecommerce.entity.Category;
import com.vishwa.ecommerce.entity.Order;
import com.vishwa.ecommerce.entity.OrderStatus;
import com.vishwa.ecommerce.entity.Product;
import com.vishwa.ecommerce.entity.Role;
import com.vishwa.ecommerce.entity.Seller;
import com.vishwa.ecommerce.entity.User;
import com.vishwa.ecommerce.exception.BadRequestException;
import com.vishwa.ecommerce.exception.DuplicateResourceException;
import com.vishwa.ecommerce.exception.ResourceNotFoundException;
import com.vishwa.ecommerce.repository.CartItemRepository;
import com.vishwa.ecommerce.repository.CategoryRepository;
import com.vishwa.ecommerce.repository.OrderItemRepository;
import com.vishwa.ecommerce.repository.OrderRepository;
import com.vishwa.ecommerce.repository.ProductRepository;
import com.vishwa.ecommerce.repository.SellerRepository;
import com.vishwa.ecommerce.repository.UserRepository;

@Service
public class SellerService {

    private static final int MAX_PAGE_SIZE = 50;
    private static final int LOW_STOCK_THRESHOLD = 5;

    private final UserRepository userRepository;
    private final SellerRepository sellerRepository;
    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final CartItemRepository cartItemRepository;
    private final PasswordEncoder passwordEncoder;

    public SellerService(UserRepository userRepository,
                         SellerRepository sellerRepository,
                         CategoryRepository categoryRepository,
                         ProductRepository productRepository,
                         OrderRepository orderRepository,
                         OrderItemRepository orderItemRepository,
                         CartItemRepository cartItemRepository,
                         PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.sellerRepository = sellerRepository;
        this.categoryRepository = categoryRepository;
        this.productRepository = productRepository;
        this.orderRepository = orderRepository;
        this.orderItemRepository = orderItemRepository;
        this.cartItemRepository = cartItemRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public SellerResponse register(SellerRegisterRequest request) {
        String email = request.getEmail().trim().toLowerCase();
        String storeName = request.getStoreName().trim();
        if (userRepository.existsByEmail(email)) {
            throw new DuplicateResourceException("Email is already registered");
        }
        if (sellerRepository.existsByStoreNameIgnoreCase(storeName)) {
            throw new DuplicateResourceException("Store name is already in use");
        }
        Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Category not found with id " + request.getCategoryId()));

        User user = new User();
        user.setName(request.getName().trim());
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole(Role.SELLER);
        userRepository.save(user);

        Seller seller = new Seller(user, storeName, clean(request.getDescription()),
                clean(request.getPhone()), category);
        return SellerResponse.from(sellerRepository.save(seller));
    }

    @Transactional
    public SellerResponse becomeSeller(String email, SellerApplicationRequest request) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        if (user.getRole() != Role.CUSTOMER) {
            throw new BadRequestException("Only customer accounts can become sellers");
        }

        String storeName = request.getStoreName().trim();
        if (sellerRepository.existsByStoreNameIgnoreCase(storeName)) {
            throw new DuplicateResourceException("Store name is already in use");
        }
        Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Category not found with id " + request.getCategoryId()));

        user.setRole(Role.SELLER);
        Seller seller = new Seller(user, storeName, clean(request.getDescription()),
                clean(request.getPhone()), category);
        return SellerResponse.from(sellerRepository.save(seller));
    }

    @Transactional(readOnly = true)
    public List<SellerResponse> getActiveStores() {
        return sellerRepository.findByActiveTrueOrderByStoreNameAsc().stream()
                .map(SellerResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public SellerResponse getPublicStore(Long sellerId) {
        return SellerResponse.from(findActiveStore(sellerId));
    }

    @Transactional(readOnly = true)
    public PagedResponse<ProductResponse> getPublicStoreProducts(Long sellerId, int page, int size) {
        Seller seller = findActiveStore(sellerId);
        Page<Product> result = productRepository.searchBySeller(seller.getId(), "", pageable(page, size));
        return PagedResponse.from(result.map(ProductResponse::from));
    }

    @Transactional(readOnly = true)
    public SellerResponse getMyProfile(String email) {
        return SellerResponse.from(findSellerForUser(email));
    }

    @Transactional(readOnly = true)
    public PagedResponse<ProductResponse> getMyProducts(String email, int page, int size) {
        Seller seller = findSellerForUser(email);
        Page<Product> result = productRepository.findSellerProducts(seller.getId(), pageable(page, size));
        return PagedResponse.from(result.map(ProductResponse::from));
    }

    @Transactional(readOnly = true)
    public ProductResponse getMyProduct(String email, Long productId) {
        Seller seller = findSellerForUser(email);
        return ProductResponse.from(findOwnedProduct(productId, seller.getId()));
    }

    @Transactional
    public ProductResponse createProduct(String email, SellerProductRequest request) {
        Seller seller = findSellerForUser(email);
        Product product = new Product();
        applySellerRequest(product, request, seller);
        return ProductResponse.from(productRepository.save(product));
    }

    @Transactional
    public ProductResponse updateProduct(String email, Long productId, SellerProductRequest request) {
        Seller seller = findSellerForUser(email);
        Product product = findOwnedProduct(productId, seller.getId());
        applySellerRequest(product, request, seller);
        return ProductResponse.from(product);
    }

    @Transactional
    public ProductResponse updateStock(String email, Long productId, int stockQuantity) {
        Seller seller = findSellerForUser(email);
        Product product = findOwnedProduct(productId, seller.getId());
        product.setStockQuantity(stockQuantity);
        return ProductResponse.from(product);
    }

    @Transactional
    public void deleteProduct(String email, Long productId) {
        Seller seller = findSellerForUser(email);
        Product product = findOwnedProduct(productId, seller.getId());
        if (orderItemRepository.existsByProductId(productId)) {
            throw new BadRequestException(
                    "This product is part of an order and cannot be deleted. Set its stock to 0 instead.");
        }
        cartItemRepository.deleteByProductId(productId);
        productRepository.delete(product);
    }

    @Transactional(readOnly = true)
    public PagedResponse<SellerOrderResponse> getMyOrders(String email, int page, int size) {
        Seller seller = findSellerForUser(email);
        Page<SellerOrderResponse> result = orderRepository
                .findSellerOrders(seller.getId(), pageable(page, size))
                .map(order -> SellerOrderResponse.from(order, seller.getId()));
        return PagedResponse.from(result);
    }

    @Transactional(readOnly = true)
    public SellerDashboardResponse getDashboard(String email) {
        Long sellerId = findSellerForUser(email).getId();
        BigDecimal sales = orderItemRepository.sumSellerSales(sellerId, OrderStatus.CANCELLED);
        return new SellerDashboardResponse(
                productRepository.countBySeller_Id(sellerId),
                productRepository.countBySeller_IdAndStockQuantityLessThanEqual(sellerId, LOW_STOCK_THRESHOLD),
                orderItemRepository.countDistinctOrdersBySellerId(sellerId),
                sales == null ? BigDecimal.ZERO : sales);
    }

    private Seller findSellerForUser(String email) {
        return sellerRepository.findByUserEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Seller profile not found"));
    }

    private Seller findActiveStore(Long sellerId) {
        return sellerRepository.findByIdAndActiveTrue(sellerId)
                .orElseThrow(() -> new ResourceNotFoundException("Store not found"));
    }

    private Product findOwnedProduct(Long productId, Long sellerId) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id " + productId));
        if (product.getSeller() == null || !sellerId.equals(product.getSeller().getId())) {
            throw new AccessDeniedException("You do not own this product");
        }
        return product;
    }

    private void applySellerRequest(Product product, SellerProductRequest request, Seller seller) {
        product.setName(request.getName().trim());
        product.setDescription(clean(request.getDescription()));
        product.setPrice(request.getPrice());
        product.setStockQuantity(request.getStockQuantity());
        product.setImageUrl(clean(request.getImageUrl()));
        product.setCategory(seller.getAllowedCategory());
        product.setSeller(seller);
    }

    private Pageable pageable(int page, int size) {
        int safeSize = Math.min(Math.max(size, 1), MAX_PAGE_SIZE);
        return PageRequest.of(Math.max(page, 0), safeSize,
                Sort.by(Sort.Direction.DESC, "createdAt", "id"));
    }

    private String clean(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}