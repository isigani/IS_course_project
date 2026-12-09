package ru.itmo.sharely.core.entity.user;

import ru.itmo.sharely.core.entity.catalog.EquipmentModel;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@Entity
@Table(name = "trust_level")
public class TrustLevel {

    @Id
    private Integer id;

    @Column(name = "code", nullable = false, length = 10)
    private String code;

    @Column(name = "name", nullable = false, length = 30)
    private String name;

    @Column(name = "min_rating", nullable = false)
    private Integer minRating;

    @Column(name = "max_rating", nullable = false)
    private Integer maxRating;

    @Column(name = "deposit_coef", nullable = false, precision = 3, scale = 2)
    private BigDecimal depositCoef;

    @Column(name = "max_days", nullable = false)
    private Integer maxDays;

    @Column(name = "max_active_rentals", nullable = false)
    private Integer maxActiveRentals;

    @Enumerated(EnumType.STRING)
    @Column(name = "max_cost_class", length = 1)
    private EquipmentModel.CostClass maxCostClass;

    @Column(name = "discount_percent", nullable = false)
    private Integer discountPercent = 0;
}
