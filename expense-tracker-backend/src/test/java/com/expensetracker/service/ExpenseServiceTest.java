package com.expensetracker.service;

import com.expensetracker.dto.ExpenseListResponse;
import com.expensetracker.dto.ExpenseRequest;
import com.expensetracker.dto.ExpenseResponse;
import com.expensetracker.dto.ExpenseUpdateRequest;
import com.expensetracker.entity.Expense;
import com.expensetracker.exception.ExpenseNotFoundException;
import com.expensetracker.repository.ExpenseRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Pure unit tests: {@link ExpenseRepository} is mocked, no Spring context is
 * loaded. This tests {@link ExpenseService}'s own logic in isolation.
 */
@ExtendWith(MockitoExtension.class)
class ExpenseServiceTest {

    @Mock
    private ExpenseRepository expenseRepository;

    @InjectMocks
    private ExpenseService expenseService;

    @Test
    void addExpense_savesEntityAndReturnsMappedResponse() {
        ExpenseRequest request = new ExpenseRequest();
        request.setAmount(250L);
        request.setRemark("Groceries");

        when(expenseRepository.save(any(Expense.class))).thenReturn(new Expense(250L, "Groceries"));

        ExpenseResponse response = expenseService.addExpense(request);

        assertThat(response.getAmount()).isEqualTo(250L);
        assertThat(response.getRemark()).isEqualTo("Groceries");
        verify(expenseRepository).save(any(Expense.class));
    }

    @Test
    void getExpenses_combinesRunningTotalWithPaginatedPage() {
        Expense expense = new Expense(300L, "Rent");
        Page<Expense> page = new PageImpl<>(List.of(expense), PageRequest.of(0, 10), 1);

        when(expenseRepository.findAll(any(PageRequest.class))).thenReturn(page);
        when(expenseRepository.sumAllAmounts()).thenReturn(300L);

        ExpenseListResponse result = expenseService.getExpenses(0, 10);

        assertThat(result.getTotal()).isEqualTo(300L);
        assertThat(result.getExpenses().getItems()).hasSize(1);
        assertThat(result.getExpenses().getItems().get(0).getRemark()).isEqualTo("Rent");
        assertThat(result.getExpenses().getCurrentPage()).isEqualTo(0);
        assertThat(result.getExpenses().getTotalItems()).isEqualTo(1);
        assertThat(result.getExpenses().getPageNumber()).isEqualTo(1); // total pages
    }

    @Test
    void updateExpense_updatesDetailsAndReturnsMappedResponse() {
        Expense existing = new Expense(100L, "Old remark");
        ExpenseUpdateRequest request = new ExpenseUpdateRequest();
        request.setAmount(200L);
        request.setRemark("New remark");

        when(expenseRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(expenseRepository.save(existing)).thenReturn(existing);

        ExpenseResponse response = expenseService.updateExpense(1L, request);

        assertThat(response.getAmount()).isEqualTo(200L);
        assertThat(response.getRemark()).isEqualTo("New remark");
        verify(expenseRepository).save(existing);
    }

    @Test
    void updateExpense_throwsAndSkipsSaveWhenIdDoesNotExist() {
        ExpenseUpdateRequest request = new ExpenseUpdateRequest();
        request.setAmount(200L);
        request.setRemark("New remark");

        when(expenseRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> expenseService.updateExpense(999L, request))
                .isInstanceOf(ExpenseNotFoundException.class)
                .hasMessageContaining("999");

        verify(expenseRepository, never()).save(any());
    }

    @Test
    void deleteExpense_deletesWhenIdExists() {
        when(expenseRepository.existsById(1L)).thenReturn(true);

        expenseService.deleteExpense(1L);

        verify(expenseRepository).deleteById(1L);
    }

    @Test
    void deleteExpense_throwsAndSkipsDeleteWhenIdDoesNotExist() {
        when(expenseRepository.existsById(999L)).thenReturn(false);

        assertThatThrownBy(() -> expenseService.deleteExpense(999L))
                .isInstanceOf(ExpenseNotFoundException.class)
                .hasMessageContaining("999");

        verify(expenseRepository, never()).deleteById(any());
    }
}
