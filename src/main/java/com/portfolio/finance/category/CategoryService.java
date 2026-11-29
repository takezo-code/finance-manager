package com.portfolio.finance.category;

import com.portfolio.finance.category.dto.CategoryRequest;
import com.portfolio.finance.category.dto.CategoryResponse;
import com.portfolio.finance.shared.exception.BusinessRuleException;
import com.portfolio.finance.shared.exception.LocalizedException;
import com.portfolio.finance.shared.exception.ResourceNotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Category business rules.
 *
 * - @Transactional(readOnly = true) at class level: reads run in a read-only transaction
 *   (Hibernate skips dirty checking and the database can optimize).
 * - Write methods override it with a plain @Transactional (read-write).
 * - Constructor injection: explicit, immutable dependencies that are easy to mock in tests.
 */
@Service
@Transactional(readOnly = true)
public class CategoryService {

    private final CategoryRepository repository;

    public CategoryService(CategoryRepository repository) {
        this.repository = repository;
    }

    public Page<CategoryResponse> list(CategoryType type, Pageable pageable) {
        Page<Category> page = (type == null)
                ? repository.findAll(pageable)
                : repository.findByType(type, pageable);
        return page.map(CategoryResponse::from);
    }

    public CategoryResponse findById(Long id) {
        return CategoryResponse.from(findEntity(id));
    }

    @Transactional
    public CategoryResponse create(CategoryRequest request) {
        if (repository.existsByNameIgnoreCaseAndType(request.name().trim(), request.type())) {
            throw duplicateName(request);
        }
        Category category = repository.save(new Category(request.name(), request.type()));
        return CategoryResponse.from(category);
    }

    @Transactional
    public CategoryResponse update(Long id, CategoryRequest request) {
        Category category = findEntity(id);
        if (repository.existsByNameIgnoreCaseAndTypeAndIdNot(request.name().trim(), request.type(), id)) {
            throw duplicateName(request);
        }
        // No save() needed: the entity is managed by JPA and the change is
        // flushed when the transaction commits (dirty checking).
        category.update(request.name(), request.type());
        return CategoryResponse.from(category);
    }

    @Transactional
    public void delete(Long id) {
        Category category = findEntity(id);
        if (repository.hasTransactions(id)) {
            throw new BusinessRuleException("category.has-transactions", category.getName());
        }
        repository.delete(category);
    }

    private Category findEntity(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category", id));
    }

    /** The type is translated too: "An expense category..." / "Já existe uma categoria de despesa...". */
    private static BusinessRuleException duplicateName(CategoryRequest request) {
        return new BusinessRuleException("category.duplicate-name",
                LocalizedException.translatable("category-type." + request.type()), request.name().trim());
    }
}
