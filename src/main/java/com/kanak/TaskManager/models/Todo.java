package com.kanak.TaskManager.models;

import com.fasterxml.jackson.annotation.JsonGetter;
import javax.persistence.*;
import java.time.LocalDateTime;
import java.util.Objects;

@Entity
public class Todo {

    @Id                             // Telling Hibernate that "id" property is the primary key
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "todo_seq")
    @SequenceGenerator(name = "todo_seq", sequenceName = "todo_sequence", initialValue = 1, allocationSize = 1)
    private long id;

    private String task;

    @Enumerated(EnumType.STRING)
    private TaskStatus status = TaskStatus.IN_PROGRESS;  // Default status is IN_PROGRESS

    @Column(name = "due_date")
    private LocalDateTime dueDate;  // Due date for the task (nullable)

    @ManyToOne
    private AppUser author;

    public Todo() {                 // Doing this because JPA requires a zero arg constructor
    }

    public Todo(String task, AppUser author) {
        this.task = task;
        this.author = author;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getTask() {
        return task;
    }

    public void setTask(String task) {
        this.task = task;
    }

    public AppUser getAuthor() {
        return author;
    }

    public void setAuthor(AppUser author) {
        this.author = author;
    }

    // This is the actual status stored in database
    public TaskStatus getStatus() {
        return status;
    }

    // This is what gets returned in JSON responses - computes PENDING (overdue) dynamically
    // PENDING means due date has passed
    @JsonGetter("status")
    public TaskStatus getComputedStatusForJson() {
        // If due date has passed and task is not done, show as PENDING (overdue)
        if (dueDate != null && 
            LocalDateTime.now().isAfter(dueDate) && 
            this.status != TaskStatus.DONE) {
            return TaskStatus.PENDING;
        }
        return this.status;
    }

    public void setStatus(TaskStatus status) {
        this.status = status;
    }

    public LocalDateTime getDueDate() {
        return dueDate;
    }

    public void setDueDate(LocalDateTime dueDate) {
        this.dueDate = dueDate;
    }


    @Override
    public boolean equals(Object o) {                               // implementing a custom equals method to make sure
    if (this == o) return true;                                     // that two objects of class "Todo" are compared based on their ids
        if (o == null || getClass() != o.getClass()) return false;  // so that Hibernate and Set will consider two objects with same id as equal
        Todo todo = (Todo) o;
        return id == todo.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Todo{" +
                "id=" + id +
                ", task='" + task + '\'' +
                ", status=" + status +
                ", dueDate=" + dueDate +
                ", author=" + author +
                '}';
    }
}
