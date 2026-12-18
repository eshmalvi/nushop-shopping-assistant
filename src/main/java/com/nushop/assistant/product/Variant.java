package com.nushop.assistant.product;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "variants")
public class Variant {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;

    String productId;
    String sku;
    String title;
    String category;
    String material;
    String occasion;
    String sleeve;
    String fit;
    String pattern;
    String decoration;
    String color;
    String size;
    Integer waist;
    Integer inseam;
    int price;
    int stock;

    protected Variant() {
    }

    public String getProductId() {
        return productId;
    }

    public String getSku() {
        return sku;
    }

    public String getTitle() {
        return title;
    }

    public String getColor() {
        return color;
    }

    public String getSize() {
        return size;
    }

    public Integer getWaist() {
        return waist;
    }

    public Integer getInseam() {
        return inseam;
    }

    public int getPrice() {
        return price;
    }

    public int getStock() {
        return stock;
    }
}
