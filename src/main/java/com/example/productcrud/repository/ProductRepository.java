package com.example.productcrud.repository;

import com.example.productcrud.model.Category;
import com.example.productcrud.model.Product;
import com.example.productcrud.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

    List<Product> findByOwner(User owner);

    Page<Product> findByOwner(User owner, Pageable pageable);

    Optional<Product> findByIdAndOwner(Long id, User owner);

    @Query("SELECT p FROM Product p WHERE p.owner = :owner " +
            "AND (:keyword IS NULL OR :keyword = '' OR LOWER(p.name) LIKE LOWER(CONCAT('%', :keyword, '%'))) " +
            "AND (:category IS NULL OR p.category = :category)")
    Page<Product> findByOwnerWithFilter(@Param("owner") User owner,
                                        @Param("keyword") String keyword,
                                        @Param("category") Category category,
                                        Pageable pageable);

    long countByOwnerAndActive(User owner, boolean active);

    long countByOwnerAndCategory(User owner, Category category);

    @Query("SELECT p FROM Product p WHERE p.owner = :owner AND p.stock < 5")
    List<Product> findLowStockByOwner(@Param("owner") User owner);

    @Query("SELECT SUM(p.price * p.stock) FROM Product p WHERE p.owner = :owner")
    Long sumInventoryValueByOwner(@Param("owner") User owner);
}
