package com.app.ecomapplication.product.service;


import com.app.ecomapplication.product.dto.ProductRequestDTO;
import com.app.ecomapplication.product.dto.ProductResponseDTO;
import com.app.ecomapplication.product.mapper.ProductMapper;
import com.app.ecomapplication.product.model.Product;
import com.app.ecomapplication.product.repository.ProductRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class ProductService {

    private final ProductRepository productRepository;
    private final ProductMapper productMapper;
    public ProductService(ProductRepository productRepository, ProductMapper productMapper) {
        this.productRepository = productRepository;
        this.productMapper = productMapper;
    }

    public List<ProductResponseDTO> getAllProducts() {
        // Fetch products from the repository and convert to DTOs
    List<Product> products = productRepository.findAll();
        // Convert to ResponseDTOs
        return products.stream()
                .map(productMapper::toProductResponse).toList();

    }

    public List<ProductResponseDTO> getActiveProduct() {
        return productRepository.findByIsActiveTrue().stream().map(
                productMapper::toProductResponse
        ).toList();
    }

    public ProductResponseDTO getProductById(Long id) {
        // Fetch product by ID and convert to DTO
        return productRepository.findById(id)
                .map(productMapper::toProductResponse)
                .orElse(null);
    }

    public ProductResponseDTO createProduct(ProductRequestDTO productRequest) {
        // Convert DTO to Product model and save to repository
        Product product = productMapper.toProductModel(productRequest);
        Product savedProduct = productRepository.save(product);
        return productMapper.toProductResponse(savedProduct);
    }

    public ProductResponseDTO updateProduct(Long id, ProductRequestDTO productUpdateRequest) {
        // Fetch existing product, update fields, and save
        return productRepository.findById(id)
                .map(existingProduct -> {
                    Product updatedProduct = productMapper.toUpdateProductFromRequestDTO(existingProduct,
                            productUpdateRequest);
                    Product savedProduct = productRepository.save(updatedProduct);
                    return productMapper.toProductResponse(savedProduct);
                })
                .orElse(null);
    }

    public boolean deleteById(Long id) {
        // Delete product by ID
        Optional<Product> productOpt = productRepository.findById(id);
        if (productOpt.isPresent()) {
            Product product = productOpt.get();
            product.setIsActive(false);
            productRepository.save(product);
            return true;
        }
        return false;
    }


    public List<ProductResponseDTO> searchProducts(String keywords) {
        List<Product> products = productRepository
                .findByNameContainingIgnoreCaseAndIsActiveTrue(keywords);

        return products.stream()
                .map(productMapper::toProductResponse)
                .toList();
    }

    public void updateStock(Long productId, Integer quantity) {

        Product product = productRepository.findById(productId).orElseThrow(
                () -> new RuntimeException("Product Not found")
        );
        if (product.getStockQuantity()<quantity){
            throw new RuntimeException("Insufficient stock");
        }
        product.setStockQuantity(product.getStockQuantity()-quantity);
        productRepository.save(product);




    }

    public void restoreStock(Long productId, Integer quantity) {

        Product product = productRepository.findById(productId).orElseThrow(
                () -> new RuntimeException("Product Not found")
        );
        
        product.setStockQuantity(product.getStockQuantity()+quantity);
        productRepository.save(product);

    }
}
