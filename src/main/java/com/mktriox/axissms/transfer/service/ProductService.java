package com.mktriox.axissms.transfer.service;

import com.mktriox.axissms.sales.dto.ProductDTO;
import com.mktriox.axissms.sales.entity.Product;
import com.mktriox.axissms.transfer.repository.ProductRepository;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProductService {
    private final ProductRepository productRepository;

    @Transactional(readOnly= true)
    public List<ProductDTO> getAllActiveProduct(){
        return productRepository.findByActiveTrue()
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public ProductDTO getProductByBarcode(String barcode){
        Product product = productRepository.findByBarcode(barcode)
                .orElseThrow(()-> new RuntimeException("Producto no encontrado" + barcode));
        return mapToDTO(product);
    }

    @Transactional
    public ProductDTO createProduct(ProductDTO dto){
        if (productRepository.existsByBarcode(dto.getBarcode())){
            throw new RuntimeException("El codigo de barras  ya existe");
        }
        Product product = Product.builder()
                .barcode(dto.getBarcode())
                .name(dto.getName())
                .description(dto.getDescription())
                .price(dto.getPrice())
                .stockQuantity(dto.getStockQuantity())
                .minStockAlert(dto.getMinStockAlert())
                .active(true)
                .build();
        return mapToDTO(productRepository.save(product));
    }

    @Transactional
    public ProductDTO updateStock(Long productId, Integer quantity){
        Product product = productRepository.findById(productId)
                .orElseThrow(()-> new RuntimeException("Producto no encontrado"));
        product.setStockQuantity(quantity);
        return mapToDTO(productRepository.save(product));
    }

    @Transactional(readOnly = true)
    public List<ProductDTO> getLowStockProducts() {
        List<Product> lowStock = productRepository.findLowStockProducts();

        if (lowStock.isEmpty()) {
            // Retorna lista vacía; el front la maneja como "sin productos bajos de stock"
            return List.of();
        }

        return lowStock.stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    private ProductDTO mapToDTO(Product p) {
        ProductDTO dto = new ProductDTO();
        dto.setId(p.getId());
        dto.setBarcode(p.getBarcode());
        dto.setName(p.getName());
        dto.setDescription(p.getDescription());
        dto.setPrice(p.getPrice());
        dto.setStockQuantity(p.getStockQuantity());
        dto.setMinStockAlert(p.getMinStockAlert());
        dto.setActive(p.getActive());
        return dto;
    }
}
