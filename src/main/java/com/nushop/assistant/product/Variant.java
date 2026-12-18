package com.nushop.assistant.product;

import static com.nushop.assistant.constants.ProductConstants.VARIANT_TABLE;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(name = VARIANT_TABLE)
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
}
