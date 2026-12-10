package com.betacom.shop.models;

import jakarta.persistence.*;
import java.math.BigDecimal;
import com.betacom.shop.enums.Color;
import com.betacom.shop.enums.Size;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "products_variants",
       uniqueConstraints = @UniqueConstraint(columnNames = {"product_id", "size", "color"}))
@Getter
@Setter
public class ProductsVariant {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false)
    private Products product;

    @Enumerated(EnumType.STRING)
    @Column(name = "size", nullable = false)
    private Size size;

    @Enumerated(EnumType.STRING)
    @Column(name = "color", nullable = false)
    private Color color;

    @Column(name = "price", nullable = false)
    private BigDecimal price;

    @Column(name = "stock", nullable = false)
    private Integer stock;

    @Column(name = "sku", unique = true)
    private String sku;

    @Column(name = "active")
    private Boolean active;
}
