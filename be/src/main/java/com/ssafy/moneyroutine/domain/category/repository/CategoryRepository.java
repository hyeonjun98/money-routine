package com.ssafy.moneyroutine.domain.category.repository;

import com.ssafy.moneyroutine.domain.category.entity.Category;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoryRepository extends JpaRepository<Category, Long> {

    boolean existsByCategoryId(String categoryId);

    Optional<Category> findByCategoryId(String categoryId);
}
