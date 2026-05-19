package com.mktriox.axissms.transfer.repository;

import com.mktriox.axissms.sales.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

    Optional<Product> findByBarcode(String barcode);
    List<Product> findByActiveTrue();
    List<Product> findByStockQuantityLessThan(Integer threshold);

    @Query("SELECT p FROM Product p WHERE p.stockQuantity <= p.minStockAlert AND p.active = true ")
    List<Product> findLowStockProducts();



    boolean existsByBarcode(String barcode);
}
