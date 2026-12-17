package com.vishwa.ecommerce.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.vishwa.ecommerce.dto.CheckoutRequest;
import com.vishwa.ecommerce.dto.OrderResponse;
import com.vishwa.ecommerce.dto.OrderSummaryResponse;
import com.vishwa.ecommerce.dto.PagedResponse;
import com.vishwa.ecommerce.entity.Cart;
import com.vishwa.ecommerce.entity.CartItem;
import com.vishwa.ecommerce.entity.Order;
import com.vishwa.ecommerce.entity.OrderItem;
import com.vishwa.ecommerce.entity.OrderStatus;
import com.vishwa.ecommerce.entity.Product;
import com.vishwa.ecommerce.exception.BadRequestException;
import com.vishwa.ecommerce.exception.ResourceNotFoundException;
import com.vishwa.ecommerce.repository.CartRepository;
import com.vishwa.ecommerce.repository.OrderRepository;
import com.vishwa.ecommerce.util.OrderNumberGenerator;
import com.vishwa.ecommerce.util.PriceCalculator;

import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import com.vishwa.ecommerce.service.BlockchainService;

@Service
public class OrderService {

    private static final int MAX_PAGE_SIZE = 50;
    private final OrderRepository orderRepository;
    private final CartRepository cartRepository;
    private final EntityManager entityManager;
    private final BlockchainService blockchainService;

    public OrderService(OrderRepository orderRepository,
                        CartRepository cartRepository,
                        EntityManager entityManager,
                        BlockchainService blockchainService) {
        this.orderRepository = orderRepository;
        this.cartRepository = cartRepository;
        this.entityManager = entityManager;
        this.blockchainService = blockchainService;
    }

    // =====================================================================
    //  CHECKOUT: one transaction. If anything throws, EVERYTHING is rolled back.
    // =====================================================================
    @Transactional
    public OrderResponse checkout(String email, CheckoutRequest request) {
        Cart cart = cartRepository.findByUserEmail(email)
                .orElseThrow(() -> new BadRequestException("Your cart is empty"));
        if (cart.getItems().isEmpty()) {
            throw new BadRequestException("Your cart is empty");
        }

        // Always lock products in the same order (by id) so two checkouts cannot deadlock each other
        List<CartItem> cartItems = new ArrayList<>(cart.getItems());
        cartItems.sort(Comparator.comparing((CartItem ci) -> ci.getProduct().getId()));

        // Step 1: lock each product row and validate stock using the freshest data
        Map<Long, Product> lockedProducts = new LinkedHashMap<>();
        for (CartItem ci : cartItems) {
            Product product = lockProduct(ci.getProduct().getId());
            if (product.getStockQuantity() < ci.getQuantity()) {
                throw new BadRequestException("Insufficient stock for '" + product.getName()
                        + "': requested " + ci.getQuantity()
                        + ", available " + product.getStockQuantity());
            }
            lockedProducts.put(product.getId(), product);
        }

        // Step 2: build the order, take price snapshots, reduce stock
        Order order = new Order();
        order.setOrderNumber(generateUniqueOrderNumber());
        order.setUser(cart.getUser());
        order.setStatus(OrderStatus.CONFIRMED);
        order.setPaymentMethod(request.getPaymentMethod());
        order.setShippingName(request.getFullName().trim());
        order.setShippingPhone(request.getPhone().trim());
        order.setShippingAddress(request.getAddressLine().trim());
        order.setShippingCity(request.getCity().trim());
        order.setShippingPostalCode(request.getPostalCode().trim());

        BigDecimal subtotal = BigDecimal.ZERO;
        for (CartItem ci : cartItems) {
            Product product = lockedProducts.get(ci.getProduct().getId());

            product.setStockQuantity(product.getStockQuantity() - ci.getQuantity());

            BigDecimal lineTotal = PriceCalculator.lineTotal(product.getPrice(), ci.getQuantity());
                Long sellerId = product.getSeller() == null ? null : product.getSeller().getId();
                String sellerStoreName = product.getSeller() == null ? null : product.getSeller().getStoreName();
            order.addItem(new OrderItem(product, product.getName(), product.getPrice(),
                    ci.getQuantity(), lineTotal, sellerId, sellerStoreName));
            subtotal = subtotal.add(lineTotal);
        }
        subtotal = subtotal.setScale(2, RoundingMode.HALF_UP);

        order.setSubtotal(subtotal);
        order.setShippingFee(PriceCalculator.shippingFee(subtotal));
        order.setTotalAmount(PriceCalculator.total(subtotal));

        Order saved = orderRepository.save(order); // items are saved too (cascade)
                    // Save the order's hash (same transaction). The blockchain call happens AFTER commit.
        blockchainService.recordPending(saved);

        // Step 3: empty the cart
        cart.getItems().clear();

       
       
        return OrderResponse.from(saved);
    }

    // =====================================================================
    //  CUSTOMER
    // =====================================================================
    @Transactional(readOnly = true)
    public PagedResponse<OrderSummaryResponse> getMyOrders(String email, int page, int size) {
        Page<Order> result = orderRepository.findByUserEmail(email, pageable(page, size));
        return PagedResponse.from(result.map(OrderSummaryResponse::from));
    }

    @Transactional(readOnly = true)
    public OrderResponse getMyOrder(String email, String orderNumber) {
        return OrderResponse.from(findMyOrderOrThrow(email, orderNumber));
    }

    @Transactional
    public OrderResponse cancelMyOrder(String email, String orderNumber) {
        Order order = findMyOrderOrThrow(email, orderNumber);

        if (order.getStatus() != OrderStatus.CONFIRMED) {
            throw new BadRequestException(
                    "Only orders with status CONFIRMED can be cancelled. Current status: " + order.getStatus());
        }
        cancelAndRestock(order);
        return OrderResponse.from(orderRepository.saveAndFlush(order));
    }

    // =====================================================================
    //  ADMIN
    // =====================================================================
    @Transactional(readOnly = true)
    public PagedResponse<OrderSummaryResponse> getAllOrders(OrderStatus status, int page, int size) {
        Pageable pageable = pageable(page, size);
        Page<Order> result = (status == null)
                ? orderRepository.findAll(pageable)
                : orderRepository.findByStatus(status, pageable);
        return PagedResponse.from(result.map(OrderSummaryResponse::from));
    }

    @Transactional(readOnly = true)
    public OrderResponse getOrderForAdmin(String orderNumber) {
        return OrderResponse.from(findOrderOrThrow(orderNumber));
    }

    @Transactional
    public OrderResponse updateStatus(String orderNumber, OrderStatus newStatus) {
        Order order = findOrderOrThrow(orderNumber);

        if (!order.getStatus().canTransitionTo(newStatus)) {
            throw new BadRequestException(
                    "Cannot change order status from " + order.getStatus() + " to " + newStatus);
        }

        if (newStatus == OrderStatus.CANCELLED) {
            cancelAndRestock(order);
        } else {
            order.setStatus(newStatus);
        }
        return OrderResponse.from(orderRepository.saveAndFlush(order));
    }

    // =====================================================================
    //  Helpers
    // =====================================================================

    // Puts the units back into stock and marks the order cancelled
    private void cancelAndRestock(Order order) {
        List<OrderItem> items = new ArrayList<>(order.getItems());
        items.sort(Comparator.comparing((OrderItem oi) -> oi.getProduct().getId()));

        for (OrderItem oi : items) {
            Product product = lockProduct(oi.getProduct().getId());
            product.setStockQuantity(product.getStockQuantity() + oi.getQuantity());
        }
        order.setStatus(OrderStatus.CANCELLED);
    }

    // SELECT ... FOR UPDATE on one product row.
    // refresh() re-reads the row from MySQL, so we never use stale stock numbers.
    // Other transactions wait here until this one commits.
    private Product lockProduct(Long productId) {
        Product product = entityManager.find(Product.class, productId);
        if (product == null) {
            throw new ResourceNotFoundException("Product not found with id " + productId);
        }
        entityManager.refresh(product, LockModeType.PESSIMISTIC_WRITE);
        return product;
    }

    private String generateUniqueOrderNumber() {
        for (int attempt = 0; attempt < 5; attempt++) {
            String number = OrderNumberGenerator.generate();
            if (!orderRepository.existsByOrderNumber(number)) {
                return number;
            }
        }
        throw new IllegalStateException("Could not generate a unique order number");
    }

    private Order findMyOrderOrThrow(String email, String orderNumber) {
        return orderRepository.findByOrderNumberAndUserEmail(orderNumber, email)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found: " + orderNumber));
    }

    private Order findOrderOrThrow(String orderNumber) {
        return orderRepository.findByOrderNumber(orderNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found: " + orderNumber));
    }

    // Newest first
    private Pageable pageable(int page, int size) {
        int safeSize = Math.min(Math.max(size, 1), MAX_PAGE_SIZE);
        return PageRequest.of(Math.max(page, 0), safeSize, Sort.by(Sort.Direction.DESC, "createdAt", "id"));
    }
}