package com.vishwa.ecommerce.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.vishwa.ecommerce.dto.AddToCartRequest;
import com.vishwa.ecommerce.dto.CartResponse;
import com.vishwa.ecommerce.dto.UpdateCartItemRequest;
import com.vishwa.ecommerce.entity.Cart;
import com.vishwa.ecommerce.entity.CartItem;
import com.vishwa.ecommerce.entity.Product;
import com.vishwa.ecommerce.entity.User;
import com.vishwa.ecommerce.exception.BadRequestException;
import com.vishwa.ecommerce.exception.ResourceNotFoundException;
import com.vishwa.ecommerce.repository.CartItemRepository;
import com.vishwa.ecommerce.repository.CartRepository;
import com.vishwa.ecommerce.repository.ProductRepository;
import com.vishwa.ecommerce.repository.UserRepository;

@Service
public class CartService {

    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;

    public CartService(CartRepository cartRepository,
                       CartItemRepository cartItemRepository,
                       UserRepository userRepository,
                       ProductRepository productRepository) {
        this.cartRepository = cartRepository;
        this.cartItemRepository = cartItemRepository;
        this.userRepository = userRepository;
        this.productRepository = productRepository;
    }

    @Transactional(readOnly = true)
    public CartResponse getCart(String email) {
        return cartRepository.findByUserEmail(email)
                .map(CartResponse::from)
                .orElseGet(CartResponse::empty);
    }

    @Transactional
    public CartResponse addItem(String email, AddToCartRequest request) {
        Cart cart = getOrCreateCart(email);

        Product product = productRepository.findById(request.getProductId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Product not found with id " + request.getProductId()));

        CartItem item = cart.findItem(product.getId());
        int newQuantity = request.getQuantity() + (item == null ? 0 : item.getQuantity());
        validateStock(product, newQuantity);

        if (item == null) {
            item = new CartItem(product, request.getQuantity());
            cart.addItem(item);
            cartItemRepository.save(item); // saved now so the response contains the new item id
        } else {
            item.setQuantity(newQuantity); // dirty checking updates the row on commit
        }
        return CartResponse.from(cart);
    }

    @Transactional
    public CartResponse updateQuantity(String email, Long productId, UpdateCartItemRequest request) {
        Cart cart = findCartOrThrow(email);
        CartItem item = findItemOrThrow(cart, productId);

        validateStock(item.getProduct(), request.getQuantity());
        item.setQuantity(request.getQuantity());
        return CartResponse.from(cart);
    }

    @Transactional
    public CartResponse removeItem(String email, Long productId) {
        Cart cart = findCartOrThrow(email);
        CartItem item = findItemOrThrow(cart, productId);

        cart.removeItem(item);
        return CartResponse.from(cart);
    }

    @Transactional
    public void clearCart(String email) {
        cartRepository.findByUserEmail(email)
                .ifPresent(cart -> cart.getItems().clear()); // orphanRemoval deletes all rows
    }

    // ----- helpers -----

    private Cart getOrCreateCart(String email) {
        return cartRepository.findByUserEmail(email).orElseGet(() -> {
            User user = userRepository.findByEmail(email)
                    .orElseThrow(() -> new ResourceNotFoundException("User not found"));
            return cartRepository.save(new Cart(user));
        });
    }

    private Cart findCartOrThrow(String email) {
        return cartRepository.findByUserEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Your cart is empty"));
    }

    private CartItem findItemOrThrow(Cart cart, Long productId) {
        CartItem item = cart.findItem(productId);
        if (item == null) {
            throw new ResourceNotFoundException("Product " + productId + " is not in your cart");
        }
        return item;
    }

    private void validateStock(Product product, int requestedQuantity) {
        int stock = product.getStockQuantity();
        if (stock <= 0) {
            throw new BadRequestException("'" + product.getName() + "' is out of stock");
        }
        if (requestedQuantity > stock) {
            throw new BadRequestException(
                    "Only " + stock + " unit(s) of '" + product.getName() + "' available");
        }
    }
}