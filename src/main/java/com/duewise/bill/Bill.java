package com.duewise.bill;


import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

@Entity
@Table(name = "bills")
public class Bill {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    @Column(nullable = false, length = 120)
    private String title;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal amount;

    @Column(nullable = false)
    private LocalDate dueDate;

    @Column(nullable = false, length = 40)
    private String category;

    @Column(nullable = false)
    private boolean paid = false;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    protected Bill(){

    }

    public Bill(
            String title,
            BigDecimal amount,
            LocalDate dueDate,
            String category
    ){
        this.title = title;
        this.amount = amount;
        this.dueDate = dueDate;
        this.category = category;
    }

    @PrePersist
    void onCreate(){
        createdAt = Instant.now();
    }
    public Long getId(){
        return id;
    }
    public String getTitle(){
        return title;
    }
    public void setTitle(String title){
        this.title = title;
    }
    public BigDecimal getAmount(){
        return amount;
    }
    public void setAmount(BigDecimal amount){
        this.amount = amount;
    }
    public LocalDate getDueDate(){
        return dueDate;
    }
    public void setDueDate(LocalDate dueDate){
        this.dueDate = dueDate;
    }
    public String getCategory(){
        return category;
    }
    public void setCategory(String category){
        this.category = category;
    }
    public boolean isPaid(){
        return paid;
    }
    public void setPaid(boolean paid){
        this.paid = paid;
    }
    public Instant getCreatedAt(){
        return createdAt;
    }

}
