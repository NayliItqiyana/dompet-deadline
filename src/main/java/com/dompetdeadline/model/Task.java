package com.dompetdeadline.model;
import java.time.LocalDateTime;
public class Task {
    private int id; private String title; private String course; private LocalDateTime dueDate; private Priority priority; private boolean completed; private long totalCost;
    public Task() {}
    public Task(int id,String title,String course,LocalDateTime dueDate,Priority priority,boolean completed){this.id=id;this.title=title;this.course=course;this.dueDate=dueDate;this.priority=priority;this.completed=completed;}
    public int getId(){return id;} public void setId(int id){this.id=id;}
    public String getTitle(){return title;} public void setTitle(String title){this.title=title;}
    public String getCourse(){return course;} public void setCourse(String course){this.course=course;}
    public LocalDateTime getDueDate(){return dueDate;} public void setDueDate(LocalDateTime dueDate){this.dueDate=dueDate;}
    public Priority getPriority(){return priority;} public void setPriority(Priority priority){this.priority=priority;}
    public boolean isCompleted(){return completed;} public void setCompleted(boolean completed){this.completed=completed;}
    public long getTotalCost(){return totalCost;} public void setTotalCost(long totalCost){this.totalCost=totalCost;}
}
