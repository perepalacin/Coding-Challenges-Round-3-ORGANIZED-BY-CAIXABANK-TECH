package com.round3.realestate.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;

@Entity
@Table(name = "properties")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PropertyDao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private String rooms;
    private String size;

    @Column(precision = 38, scale = 2)
    private BigDecimal price;

    private String location;
    private String availability;
    private String type;
    private String url;

    @PrePersist
    public void setDefaultAvailability() {
        if (this.availability == null || this.availability.isEmpty()) {
            this.availability = "Available";
        }
    }
}