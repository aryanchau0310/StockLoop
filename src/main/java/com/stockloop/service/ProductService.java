package com.stockloop.service;

import java.util.List;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.stockloop.dto.request.ProductRequest;
import com.stockloop.dto.response.ProductResponse;
import com.stockloop.entity.AppUser;
import com.stockloop.entity.Product;
import com.stockloop.enums.Role;
import com.stockloop.exception.BadRequestException;
import com.stockloop.exception.ConflictException;
import com.stockloop.exception.ResourceNotFoundException;
import com.stockloop.repository.AppUserRepository;
import com.stockloop.repository.ProductRepository;

@Service
public class ProductService {

    private final ProductRepository productRepository;
    private final AppUserRepository userRepository;

    public ProductService(ProductRepository productRepository,
            AppUserRepository userRepository) {
        this.productRepository = productRepository;
        this.userRepository = userRepository;
    }

    private AppUser getCurrentUser() {
        String email = SecurityContextHolder.getContext()
                .getAuthentication().getName();

        return userRepository.findByEmail(email)
                .orElseThrow(() ->
                    new ResourceNotFoundException("User not found"));
    }

    @Transactional
    public ProductResponse createProduct(ProductRequest request) {

        AppUser user = getCurrentUser();

        if (user.getRole() != Role.SELLER && user.getRole() != Role.ADMIN) {
            throw new BadRequestException(
                    "Only sellers can add products");
        }

        String barcode = request.barcode() == null
                ? null : request.barcode().trim();

        if (barcode != null && !barcode.isEmpty()
                && productRepository.findByBarcode(barcode).isPresent()) {
            throw new ConflictException("Product barcode already exists");
        }

        Product product = new Product();
        product.setProductName(request.productName().trim());
        product.setBrand(request.brand());
        product.setCategory(request.category().trim());
        product.setUnit(request.unit().trim());
        product.setBarcode(
                barcode == null || barcode.isEmpty() ? null : barcode);

        Product saved = productRepository.save(product);

        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<ProductResponse> getAllProducts() {
        return productRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public ProductResponse getProduct(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() ->
                    new ResourceNotFoundException("Product not found"));

        return toResponse(product);
    }

    private ProductResponse toResponse(Product product) {
        return new ProductResponse(
                product.getId(),
                product.getProductName(),
                product.getBrand(),
                product.getCategory(),
                product.getUnit(),
                product.getBarcode()
        );
    }
}