package com.example.planeo_back.domain.service;

import com.example.planeo_back.domain.models.expense.*;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

public final class WeeklyExpensesCalculator {

    private WeeklyExpensesCalculator() {}

    public static LocalDate firstMondayOfMonth(LocalDate today) {
        return mondayOf(today.withDayOfMonth(1));
    }

    public static ExpenseWeekDomain compute(List<ExpenseDomain> expenses, LocalDate today) {
        LocalDate currentMonday = mondayOf(today);
        LocalDate firstMonday = firstMondayOfMonth(today);

        Map<LocalDate, List<ExpenseDomain>> byWeek = expenses.stream()
                .filter(ExpenseDomain::isProcessed)
                .filter(e -> !e.date().isBefore(firstMonday))
                .collect(Collectors.groupingBy(e -> mondayOf(e.date())));

        CurrentWeekDomain current = currentWeek(currentMonday, byWeek.getOrDefault(currentMonday, List.of()));

        List<WeekSummaryDomain> previous = new ArrayList<>();
        for (LocalDate monday = currentMonday.minusWeeks(1); !monday.isBefore(firstMonday); monday = monday.minusWeeks(1)) {
            previous.add(summary(monday, byWeek.getOrDefault(monday, List.of())));
        }
        return new ExpenseWeekDomain(current, previous);
    }

    private static CurrentWeekDomain currentWeek(LocalDate monday, List<ExpenseDomain> week) {
        Map<LocalDate, List<ExpenseDomain>> byDay = week.stream()
                .collect(Collectors.groupingBy(ExpenseDomain::date));

        List<BigDecimal> daily = IntStream.range(0, 7)
                .mapToObj(i -> sum(byDay.getOrDefault(monday.plusDays(i), List.of())))
                .toList();

        List<DayExpensesDomain> days = byDay.entrySet().stream()
                .map(e -> new DayExpensesDomain(e.getKey(), sum(e.getValue()), e.getValue()))
                .sorted(Comparator.comparing(DayExpensesDomain::date).reversed())
                .toList();

        return new CurrentWeekDomain(monday, monday.plusDays(6), sum(week), week.size(), daily, days);
    }

    private static WeekSummaryDomain summary(LocalDate monday, List<ExpenseDomain> week) {
        return new WeekSummaryDomain(monday, monday.plusDays(6), sum(week), week.size());
    }

    private static BigDecimal sum(List<ExpenseDomain> expenses) {
        return expenses.stream().map(ExpenseDomain::amount).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private static LocalDate mondayOf(LocalDate date) {
        return date.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
    }
}
