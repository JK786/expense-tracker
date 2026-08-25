package com.expensetracker.service;

import com.expensetracker.dto.ExpenseListResponse;
import com.expensetracker.dto.ExpenseRequest;
import com.expensetracker.dto.ExpenseResponse;
import com.expensetracker.dto.ExpenseUpdateRequest;
import com.expensetracker.dto.SearchResponse;
import com.expensetracker.entity.Expense;
import com.expensetracker.exception.ExpenseNotFoundException;
import com.expensetracker.repository.ExpenseRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor // generates the constructor for the final field below (declarative DI)
public class ExpenseService {

    private final ExpenseRepository expenseRepository;

    public ExpenseResponse addExpense(ExpenseRequest request) {
        Expense saved = expenseRepository.save(new Expense(request.getAmount(), request.getRemark()));
        return ExpenseResponse.from(saved);
    }

    public ExpenseListResponse getExpenses(int page, int size) {
        PageRequest pageRequest = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt", "id"));
        Page<Expense> pageResult = expenseRepository.findAll(pageRequest);

        SearchResponse<ExpenseResponse> search = new SearchResponse<>(
                pageResult.getContent().stream().map(ExpenseResponse::from).toList(),
                pageResult.getTotalPages(),
                pageResult.getTotalElements(),
                pageResult.getNumber()
        );

        long total = expenseRepository.sumAllAmounts();
        return new ExpenseListResponse(total, search);
    }

    public ExpenseResponse updateExpense(Long id, ExpenseUpdateRequest request) {
        Expense expense = expenseRepository.findById(id)
                .orElseThrow(() -> new ExpenseNotFoundException(id));
        expense.updateDetails(request.getAmount(), request.getRemark());
        return ExpenseResponse.from(expenseRepository.save(expense));
    }

    public void deleteExpense(Long id) {
        if (!expenseRepository.existsById(id)) {
            throw new ExpenseNotFoundException(id);
        }
        expenseRepository.deleteById(id);
    }
}
