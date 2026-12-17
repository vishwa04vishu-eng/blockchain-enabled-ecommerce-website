package com.vishwa.ecommerce;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.transaction.annotation.Transactional;

import com.vishwa.ecommerce.entity.Category;
import com.vishwa.ecommerce.repository.CategoryRepository;
import com.vishwa.ecommerce.service.SellerService;
import com.vishwa.ecommerce.dto.SellerProductRequest;
import com.vishwa.ecommerce.dto.SellerRegisterRequest;
import com.vishwa.ecommerce.dto.SellerResponse;
import com.vishwa.ecommerce.dto.SellerApplicationRequest;
import com.vishwa.ecommerce.entity.Role;
import com.vishwa.ecommerce.entity.User;
import com.vishwa.ecommerce.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;

@SpringBootTest
@Transactional
class SellerMarketplaceTests {

    @Autowired
        private SellerService sellerService;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Test
        void sellersAreCategoryLockedAndCannotEditAnotherSellersProduct() {
        String suffix = UUID.randomUUID().toString().substring(0, 8);
        Category electronics = categoryRepository.save(new Category("Electronics " + suffix, null));
        Category apparel = categoryRepository.save(new Category("Apparel " + suffix, null));

                SellerResponse firstSeller = register("first-" + suffix + "@example.test",
                "First Store " + suffix, electronics.getId());
                SellerResponse secondSeller = register("second-" + suffix + "@example.test",
                "Second Store " + suffix, apparel.getId());

                SellerProductRequest createRequest = productRequest("Seller test product");
                var product = sellerService.createProduct("first-" + suffix + "@example.test", createRequest);

                assertEquals(electronics.getId(), product.getCategoryId());
                assertEquals(firstSeller.getId(), product.getSellerId());
                assertEquals(1, sellerService.getPublicStoreProducts(firstSeller.getId(), 0, 10).getContent().size());
                assertEquals(0, sellerService.getMyOrders("first-" + suffix + "@example.test", 0, 10)
                    .getContent().size());
                assertEquals(1, sellerService.getDashboard("first-" + suffix + "@example.test").getTotalProducts());
                assertThrows(AccessDeniedException.class, () -> sellerService.updateProduct(
                                "second-" + suffix + "@example.test", product.getId(), productRequest("Attempted takeover")));
    }

    @Test
    void anAuthenticatedCustomerCanBecomeASellerOnTheSameAccount() {
        String suffix = UUID.randomUUID().toString().substring(0, 8);
        Category category = categoryRepository.save(new Category("Upgrade " + suffix, null));
        String email = "upgrade-" + suffix + "@example.test";
        User customer = new User();
        customer.setName("Existing Customer");
        customer.setEmail(email);
        customer.setPassword(passwordEncoder.encode("StrongTest123"));
        customer.setRole(Role.CUSTOMER);
        userRepository.save(customer);

        SellerApplicationRequest request = new SellerApplicationRequest();
        request.setStoreName("Upgrade Store " + suffix);
        request.setDescription("Converted customer account");
        request.setPhone("5559876543");
        request.setCategoryId(category.getId());

        SellerResponse seller = sellerService.becomeSeller(email, request);

        assertEquals(category.getId(), seller.getCategoryId());
        assertEquals(Role.SELLER, userRepository.findByEmail(email).orElseThrow().getRole());
    }

        private SellerResponse register(String email, String storeName, Long categoryId) {
                SellerRegisterRequest request = new SellerRegisterRequest();
                request.setName("Marketplace Test Seller");
                request.setEmail(email);
                request.setPassword("StrongTest123");
                request.setStoreName(storeName);
                request.setDescription("Seller integration test store");
                request.setPhone("5551234567");
                request.setCategoryId(categoryId);
                return sellerService.register(request);
    }

        private SellerProductRequest productRequest(String name) {
                SellerProductRequest request = new SellerProductRequest();
                request.setName(name);
                request.setDescription("Marketplace integration test");
                request.setPrice(new java.math.BigDecimal("19.99"));
                request.setStockQuantity(4);
                request.setImageUrl("https://example.test/product.png");
                return request;
        }
}