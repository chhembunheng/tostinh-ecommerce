package kh.com.tostinh.ecommerce.fulfillment.entity;

import jakarta.persistence.CheckConstraint;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.persistence.Version;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "shipment_lines",
    uniqueConstraints = {
        @UniqueConstraint(name = "uq_shipment_lines_1", columnNames = {"shipment_id", "reservation_id"})
    },
    indexes = {
        @Index(name = "idx_shipment_lines_1", columnList = "reservation_id")
    },
    check = {
        @CheckConstraint(name = "ck_shipment_lines_1", constraint = "quantity > 0")
    }
)
@Getter
@Setter
public class ShipmentLine {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @Version
    @Column(name = "version", nullable = false)
    private Long version;

    @Column(name = "shipment_id", nullable = false)
    @NotNull
    @Positive
    private Long shipmentId;

    // References inventory data in stock_reservations.id.
    @Column(name = "reservation_id", nullable = false)
    @NotNull
    @Positive
    private Long reservationId;

    @Column(name = "quantity", nullable = false)
    @NotNull
    private Integer quantity;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "shipment_id", insertable = false, updatable = false)
    @Setter(AccessLevel.NONE)
    private Shipment shipment;
}
