package com.round3.realestate.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "auction")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuctionDao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "current_highest_bid", precision = 10, scale = 2)
    private BigDecimal currentHighestBid;

    @Column(name = "end_time")
    private LocalDateTime endTime;

    @Column(name = "min_increment", precision = 10, scale = 2)
    private BigDecimal minIncrement;

    @Column(name = "start_time")
    private LocalDateTime startTime;

    @Column(name = "starting_price", precision = 10, scale = 2)
    private BigDecimal startingPrice;

    @Column(name = "status")
    private String status;

    @OneToOne
    @JoinColumn(name = "property_id", nullable = false, unique = true)
    private PropertyDao property;

}
