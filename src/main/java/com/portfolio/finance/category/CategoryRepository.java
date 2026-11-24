package com.portfolio.finance.category;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoryRepository extends JpaRepository<Category, Long> {

    Page<Category> findByType(CategoryType type, Pageable pageable);

    boolean existsByNameIgnoreCaseAndType(String name, CategoryType type);

    boolean existsByNameIgnoreCaseAndTypeAndIdNot(String name, CategoryType type, Long id);
}
