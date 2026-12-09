package ru.itmo.sharely.core.entity.inspection;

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
import java.math.BigDecimal;

@Getter
@Setter
@Entity
@Table(name = "damage_item")
public class DamageItem {

    @EmbeddedId
    private Key id;

    @MapsId("inspectionId")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "inspection_id")
    private Inspection inspection;

    @MapsId("damagePriceId")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "damage_price_id")
    private DamagePrice damagePrice;

    @Column(name = "quantity", nullable = false)
    private Integer quantity = 1;

    @Column(name = "amount", precision = 12, scale = 2)
    private BigDecimal amount;

    @Column(name = "photo_url", nullable = false, length = 500)
    private String photoUrl;

    @Column(name = "comment")
    private String comment;

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @EqualsAndHashCode
    @ToString
    @Embeddable
    public static class Key implements Serializable {

        @Column(name = "inspection_id")
        private Long inspectionId;

        @Column(name = "damage_price_id")
        private Long damagePriceId;

        public static Key valueOf(String value) {
            String[] parts = value.split("-");
            return new Key(Long.valueOf(parts[0]), Long.valueOf(parts[1]));
        }
    }
}
