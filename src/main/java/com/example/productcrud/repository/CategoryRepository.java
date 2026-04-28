package com.example.productcrud.repository;

import com.example.productcrud.model.Category;
import com.example.productcrud.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CategoryRepository extends JpaRepository<Category, Long> {

    List<Category> findAllByOwner(User owner);

    Optional<Category> findByIdAndOwner(Long id, User owner);

    void deleteByIdAndOwner(Long id, User owner);
}