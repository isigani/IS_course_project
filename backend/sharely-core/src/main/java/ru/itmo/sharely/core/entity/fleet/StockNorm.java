package ru.itmo.sharely.core.entity.fleet;

import ru.itmo.sharely.core.entity.catalog.EquipmentModel;
import ru.itmo.sharely.core.entity.catalog.PickupPoint;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MapsId;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.io.Serializable;

@Getter
@Setter
@Entity
@Table(name = "stock_norm")
public class StockNorm {

    @EmbeddedId
    private Key id;

    @MapsId("modelId")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "model_id")
    private EquipmentModel model;

    @MapsId("pointId")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "point_id")
    private PickupPoint point;

    @Column(name = "min_stock", nullable = false)
    private Integer minStock;

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @EqualsAndHashCode
    @ToString
    @Embeddable
    public static class Key implements Serializable {

        @Column(name = "model_id")
        private Long modelId;

        @Column(name = "point_id")
        private Long pointId;

        public static Key valueOf(String value) {
            String[] parts = value.split("-");
            return new Key(Long.valueOf(parts[0]), Long.valueOf(parts[1]));
        }
    }
}
