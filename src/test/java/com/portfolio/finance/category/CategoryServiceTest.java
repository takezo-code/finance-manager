package com.portfolio.finance.category;

import com.portfolio.finance.category.dto.CategoryRequest;
import com.portfolio.finance.category.dto.CategoryResponse;
import com.portfolio.finance.shared.exception.BusinessRuleException;
import com.portfolio.finance.shared.exception.ResourceNotFoundException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit test: business rules only, no Spring and no database.
 * The repository is a mock, so it runs in milliseconds.
 */
@ExtendWith(MockitoExtension.class)
class CategoryServiceTest {

    @Mock
    private CategoryRepository repository;

    @InjectMocks
    private CategoryService service;

    @Test
    @DisplayName("creates a category when no other one has the same name and type")
    void createsCategory() {
        var request = new CategoryRequest("  Groceries  ", CategoryType.EXPENSE);
        when(repository.existsByNameIgnoreCaseAndType("Groceries", CategoryType.EXPENSE)).thenReturn(false);
        when(repository.save(any(Category.class))).thenAnswer(invocation -> invocation.getArgument(0));

        CategoryResponse response = service.create(request);

        assertThat(response.name()).isEqualTo("Groceries");
        assertThat(response.type()).isEqualTo(CategoryType.EXPENSE);
    }

    @Test
    @DisplayName("does not create a duplicate category")
    void rejectsDuplicate() {
        var request = new CategoryRequest("Groceries", CategoryType.EXPENSE);
        when(repository.existsByNameIgnoreCaseAndType("Groceries", CategoryType.EXPENSE)).thenReturn(true);

        assertThatThrownBy(() -> service.create(request))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("Groceries");

        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("updates name and type of an existing category")
    void updatesCategory() {
        var existing = new Category("Groceries", CategoryType.EXPENSE);
        when(repository.findById(1L)).thenReturn(Optional.of(existing));
        when(repository.existsByNameIgnoreCaseAndTypeAndIdNot("Supermarket", CategoryType.EXPENSE, 1L))
                .thenReturn(false);

        CategoryResponse response = service.update(1L, new CategoryRequest("Supermarket", CategoryType.EXPENSE));

        assertThat(response.name()).isEqualTo("Supermarket");
    }

    @Test
    @DisplayName("does not delete a category that has transactions")
    void blocksDeleteWithTransactions() {
        var category = new Category("Groceries", CategoryType.EXPENSE);
        when(repository.findById(3L)).thenReturn(Optional.of(category));
        when(repository.hasTransactions(3L)).thenReturn(true);

        assertThatThrownBy(() -> service.delete(3L))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessage("Category 'Groceries' has transactions and cannot be deleted");

        verify(repository, never()).delete(any());
    }

    @Test
    @DisplayName("throws not found when the category does not exist")
    void notFound() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findById(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("99");
    }
}
