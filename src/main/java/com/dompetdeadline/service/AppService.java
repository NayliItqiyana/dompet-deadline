package com.dompetdeadline.service;

import com.dompetdeadline.model.*;
import com.dompetdeadline.repository.*;
import java.sql.SQLException;
import java.time.*;
import java.util.*;

/** Satu service utama untuk business logic dashboard, tugas, dan statistik. */
public class AppService {
    private final TransactionRepository tx;
    private final TaskRepository tasks;
    public AppService(TransactionRepository tx, TaskRepository tasks){this.tx=tx;this.tasks=tasks;}

    public MonthlySummary currentMonthSummary() throws SQLException {
        YearMonth m=YearMonth.now(); LocalDate start=m.atDay(1), end=m.plusMonths(1).atDay(1);
        long income=tx.sumByTypeBetween(TransactionType.PEMASUKAN,start,end);
        long expense=tx.sumByTypeBetween(TransactionType.PENGELUARAN,start,end);
        int active=0; for(Task t:tasks.findAll()) if(!t.isCompleted()) active++;
        return new MonthlySummary(income,expense,income-expense,tx.activeTaskCost(),active);
    }
    public List<Task> upcoming(int limit)throws SQLException{return tasks.findUpcoming(limit);}
    public List<Task> dueWithin24Hours()throws SQLException{return tasks.findDueWithin(LocalDateTime.now(),LocalDateTime.now().plusHours(24));}
    public List<CategoryExpense> categoryExpenses(YearMonth month)throws SQLException{return tx.expenseByCategory(month);}
    public static boolean isUrgent(Task t,LocalDateTime now){return !t.isCompleted()&&!t.getDueDate().isBefore(now)&&!t.getDueDate().isAfter(now.plusHours(24));}

    public static final class MonthlySummary {
        private final long income,expense,balance,activeTaskCost; private final int activeTasks;
        public MonthlySummary(long income,long expense,long balance,long activeTaskCost,int activeTasks){this.income=income;this.expense=expense;this.balance=balance;this.activeTaskCost=activeTaskCost;this.activeTasks=activeTasks;}
        public long getIncome(){return income;} public long getExpense(){return expense;} public long getBalance(){return balance;} public long getActiveTaskCost(){return activeTaskCost;} public int getActiveTasks(){return activeTasks;}
    }
    public static final class CategoryExpense {
        private final String category; private final long amount;
        public CategoryExpense(String category,long amount){this.category=category;this.amount=amount;}
        public String getCategory(){return category;} public long getAmount(){return amount;}
    }
}
