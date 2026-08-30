package com.example.booking.entity;

import jakarta.persistence.*;

import java.math.BigDecimal;

@Entity
@Table(name = "resources")
public class BookableResource {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String name;

    @Column(nullable = false, length = 80)
    private String type;

    @Column(length = 500)
    private String description;

    @Column(nullable = false)
    private boolean available = true;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal pricePerDay;

    public BookableResource() {
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String v) {
        name = v;
    }

    public String getType() {
        return type;
    }

    public void setType(String v) {
        type = v;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String v) {
        description = v;
    }

    public boolean isAvailable() {
        return available;
    }

    public void setAvailable(boolean v) {
        available = v;
    }

    public BigDecimal getPricePerDay() {
        return pricePerDay;
    }

    public void setPricePerDay(BigDecimal v) {
        pricePerDay = v;
    }
}