package com.example.app.entity;

import javax.persistence.*;
import lombok.Data;
import java.util.Date;

@Entity
@Table(name = "products")
@Data
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "title", nullable = false, length = 200)
    private String title;

    @Column(name = "price", nullable = false, precision = 10, scale = 2)
    private Double price;

    @Column(name = "original_price", precision = 10, scale = 2)
    private Double originalPrice;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "images", columnDefinition = "TEXT")
    private String images;

    @Column(name = "category_id")
    private Long categoryId;

    @Column(name = "status")
    private Integer status;

    @Column(name = "stock")
    private Integer stock;

    @Column(name = "version")
    private Integer version;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "contact_info", length = 200)
    private String contactInfo;

    @Column(name = "views")
    private Integer views;

    @Column(name = "created_at")
    private Date createdAt;

    @Column(name = "updated_at")
    private Date updatedAt;

    @Transient
    private String categoryName;

    @Transient
    private String userName;

    @Transient
    private String userAvatar;

    @PrePersist
    protected void onCreate() {
        createdAt = new Date();
        updatedAt = new Date();
        if (status == null) {
            status = 1;
        }
        if (stock == null) {
            stock = 1;
        }
        if (version == null) {
            version = 1;
        }
        if (views == null) {
            views = 0;
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = new Date();
    }
}