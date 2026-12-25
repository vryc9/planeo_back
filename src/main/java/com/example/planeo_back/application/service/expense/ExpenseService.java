package com.example.planeo_back.application.service.expense;
import com.example.planeo_back.application.service.security.AuthService;
import com.example.planeo_back.domain.enums.ExpenseStatus;
import com.example.planeo_back.domain.models.account.AccountDomain;
import com.example.planeo_back.domain.models.category.CategoryDomain;
import com.example.planeo_back.domain.models.expense.ExpenseDomain;
import com.example.planeo_back.domain.ports.AccountRepository;
import com.example.planeo_back.domain.ports.ExpenseRepository;
import com.example.planeo_back.domain.ports.ExpenseSchedulerPort;
import com.example.planeo_back.domain.service.WeeklyExpensesCalculator;
import com.example.planeo_back.infrastructure.mapper.ExpenseMapper;
import com.example.planeo_back.web.dto.ExpenseDTO;
import com.example.planeo_back.web.dto.expense.*;
import jakarta.transaction.Transactional;
import org.quartz.SchedulerException;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;

@Service
public class ExpenseService{

    private final ExpenseRepository repository;
    private final ExpenseMapper mapper;
    private final AccountRepository accountRepository;
    private final AuthService authService;
    private final ExpenseSchedulerPort scheduler;

    public ExpenseService(ExpenseRepository repository, ExpenseMapper mapper, AccountRepository accountRepository, AuthService authService, ExpenseSchedulerPort scheduler) {
        this.repository = repository;
        this.mapper = mapper;
        this.accountRepository = accountRepository;
        this.authService = authService;
        this.scheduler = scheduler;
    }

    public ExpenseDTO findById(Long id) {
        return repository.findById(id).map(mapper::fromDomainToDTO).orElseThrow(NoSuchElementException::new);
    }

    public List<ExpenseDTO> getExpensesForCurrentMonth() {
        return repository.findExpenseForCurrentMonth(authService.getUsername())
                .stream()
                .map(mapper::fromDomainToDTO)
                .toList();
    }

    public List<ExpenseDTO> getExpensesForLastMonths(int monthsCount) {
        if (monthsCount < 1) {
            throw new IllegalArgumentException("monthsCount must be >= 1, got: " + monthsCount);
        }
        return repository.findExpenseForLastMonths(authService.getUsername(), monthsCount)
                .stream()
                .map(mapper::fromDomainToDTO)
                .toList();
    }


    @Transactional
    public ExpenseDTO save(ExpenseCreateRequestDTO dto) throws SchedulerException {
        ExpenseDomain expenseDomain = new ExpenseDomain(null, authService.getUsername(), dto.amount(), dto.label(), CategoryDomain.buildWithId(dto.category().id(), dto.category().name(), dto.category().icon(), authService.getUsername()),
                isBeforeOfToday(dto.date()) ? ExpenseStatus.PROCESSED : ExpenseStatus.PENDING
                , dto.recurring(), dto.date(), dto.accountId());

        if (expenseDomain.isProcessed()) {
            adjustAccountAmount(expenseDomain.accountId(), expenseDomain.amount().negate());
        }
        ExpenseDomain savedExpense = repository.save(expenseDomain);
        scheduler.schedule(savedExpense, authService.getUsername());
        return mapper.fromDomainToDTO(savedExpense);
    }

    @Transactional
    public void delete(ExpenseDTO expenseDTO) {
        ExpenseDomain expense = mapper.fromDtoToDomain(expenseDTO);
        if (expense.isProcessed()) {
            adjustAccountAmount(expense.accountId(), expense.amount());
        }
        repository.delete(expense);
    }


    @Transactional
    public ExpenseDTO update(ExpenseDTO dto) {
        if (dto.id() == null) {
            throw new NoSuchElementException();
        }
        ExpenseDomain existing = repository.findById(dto.id())
                .orElseThrow(() -> new NoSuchElementException("Dépense introuvable : " + dto.id()));

        CategoryDomain category = CategoryDomain.buildWithId(dto.category().id(), authService.getUsername(),
                dto.category().icon(), dto.category().name());

        boolean wasProcessed = existing.isProcessed();
        boolean movingToFuture = !isBeforeOfToday(dto.date());

        if (wasProcessed && !movingToFuture) {
            ExpenseDomain domain = existing.withUpdatedDetails(dto.amount(), dto.label(), category, dto.recurring(), dto.date());
            ExpenseDomain saved = repository.update(domain);
            return mapper.fromDomainToDTO(saved);
        }

        ExpenseDomain domain;
        if (wasProcessed) {
            domain = existing.withUpdatedDetails(dto.amount(), dto.label(), category, dto.recurring(), dto.date())
                    .reopen();
            adjustAccountAmount(existing.accountId(), existing.amount());
        } else if (movingToFuture) {
            domain = existing.withUpdatedDetails(dto.amount(), dto.label(), category, dto.recurring(), dto.date());
        } else {
            domain = existing.withUpdatedDetails(dto.amount(), dto.label(), category, dto.recurring(), dto.date())
                    .markAsProcessed();
            adjustAccountAmount(existing.accountId(), dto.amount().negate());
        }

        ExpenseDomain saved = repository.update(domain);

        if (saved.isProcessed()) {
            scheduler.cancel(saved.id());
        } else {
            scheduler.schedule(saved, authService.getUsername());
        }
        return mapper.fromDomainToDTO(saved);
    }


    public List<ExpensePerMonthDTO> getExpensePerMonths() {
        return mapper.transformExpensePerMonthDTO(repository.getExpensePerMonthByUser(authService.getUsername()));
    }

    public List<ExpenseAmountByCategoryDTO> getExpenseAmountByCategory() {
        return mapper.transformExpenseAmountByCategories(repository.getExpenseAmountByCategory(authService.getUsername()));
    }

    public List<ExpensesByCategoryDTO> getExpensesByCategory() {
        return mapper.transformExpensesCategoryToDTO(repository.getExpensesByCategory(authService.getUsername()));
    }

    public List<MonthlyExpensesByCategoryDTO> getExpensesByCategoryForLastTwoMonths() {
        return mapper.transformMonthlyExpensesCategoryToDTO(repository.getExpensesByCategoryForLastTwoMonths(authService.getUsername()));
    }

    public ExpenseWeekDTO getExpenseWeeks() {
        LocalDate today = LocalDate.now();
        List<ExpenseDomain> expenses = repository.findExpenseSince(
                authService.getUsername(), WeeklyExpensesCalculator.firstMondayOfMonth(today)).stream().filter(expense -> !"Abonnement".equals(expense.category().name())).toList();
        return mapper.fromWeekDomainToDTO(WeeklyExpensesCalculator.compute(expenses, today));
    }

    private boolean isBeforeOfToday (LocalDate date) {
        return !date.isAfter(LocalDate.now());
    }

    private void adjustAccountAmount(Long accountId, BigDecimal delta) {
        if (accountId == null) {
            return;
        }
        AccountDomain account = accountRepository.findById(accountId)
                .orElseThrow(() -> new NoSuchElementException("Compte introuvable : " + accountId));
        accountRepository.update(account.withAmount(account.amount().add(delta)));
    }
}
