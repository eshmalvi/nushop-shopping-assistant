package com.nushop.assistant;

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
}
