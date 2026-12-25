package com.example.planeo_back.application.service.expense;

import com.example.planeo_back.application.service.IGenericService;
import com.example.planeo_back.web.dto.ExpenseDTO;
import com.example.planeo_back.web.dto.expense.ExpenseAmountByCategoryDTO;
import com.example.planeo_back.web.dto.expense.ExpensePerMonthDTO;

import java.util.List;

public interface IExpenseService extends IGenericService<ExpenseDTO, ExpenseDTO> {
    List<ExpensePerMonthDTO> getExpensePerMonths();
    List<ExpenseAmountByCategoryDTO> getExpenseByTags();
}
