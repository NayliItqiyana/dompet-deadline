package com.dompetdeadline.model;
import java.time.LocalDate;
public class Transaction {
    private int id; private LocalDate date; private TransactionType type; private long amount; private int categoryId; private Integer taskId; private String note; private String categoryName; private String taskTitle;
    public Transaction() {}
    public Transaction(int id,LocalDate date,TransactionType type,long amount,int categoryId,Integer taskId,String note){this.id=id;this.date=date;this.type=type;this.amount=amount;this.categoryId=categoryId;this.taskId=taskId;this.note=note;}
    public int getId(){return id;} public void setId(int id){this.id=id;}
    public LocalDate getDate(){return date;} public void setDate(LocalDate date){this.date=date;}
    public TransactionType getType(){return type;} public void setType(TransactionType type){this.type=type;}
    public long getAmount(){return amount;} public void setAmount(long amount){this.amount=amount;}
    public int getCategoryId(){return categoryId;} public void setCategoryId(int categoryId){this.categoryId=categoryId;}
    public Integer getTaskId(){return taskId;} public void setTaskId(Integer taskId){this.taskId=taskId;}
    public String getNote(){return note;} public void setNote(String note){this.note=note;}
    public String getCategoryName(){return categoryName;} public void setCategoryName(String categoryName){this.categoryName=categoryName;}
    public String getTaskTitle(){return taskTitle;} public void setTaskTitle(String taskTitle){this.taskTitle=taskTitle;}
}
