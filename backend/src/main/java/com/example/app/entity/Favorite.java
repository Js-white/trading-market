package com.example.app.entity;

import javax.persistence.*;
import lombok.Data;
import java.util.Date;

@Entity
@Table(name = "favorites")
@Data
public class Favorite {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "product_id", nullable = false)
    private Long productId;

    @Column(name = "created_at")
    private Date createdAt;

    @Transient
    private String productTitle;

    @Transient
    private String productImage;

    @Transient
    private Double productPrice;

    @Transient
    private Integer productStatus;

    @PrePersist
    protected void onCreate() {
        createdAt = new Date();
    }
}
