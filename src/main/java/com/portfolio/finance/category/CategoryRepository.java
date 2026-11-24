package com.portfolio.finance.category;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface CategoryRepository extends JpaRepository<Category, Long> {

    @Query("select count(t) > 0 from Transaction t where t.category.id = :categoryId")
    boolean hasTransactions(@Param("categoryId") Long categoryId);

    Page<Category> findByType(CategoryType type, Pageable pageable);

    boolean existsByNameIgnoreCaseAndType(String name, CategoryType type);

    boolean existsByNameIgnoreCaseAndTypeAndIdNot(String name, CategoryType type, Long id);
}
