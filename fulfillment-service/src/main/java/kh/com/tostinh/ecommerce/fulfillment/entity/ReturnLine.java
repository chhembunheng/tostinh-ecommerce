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
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;

import org.hibernate.annotations.ColumnDefault;

@Entity
@Table(name = "return_lines",
    uniqueConstraints = {
        @UniqueConstraint(name = "uq_return_lines_1", columnNames = {"return_id", "shipment_line_id"})
    },
    indexes = {
        @Index(name = "idx_return_lines_1", columnList = "shipment_line_id")
    },
    check = {
        @CheckConstraint(name = "ck_return_lines_1", constraint =
            "requested_qty > 0 AND received_qty BETWEEN 0 AND requested_qty AND restocked_qty BETWEEN 0 AND "
                + "received_qty")
    }
)
@Getter
@Setter
public class ReturnLine {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @Version
    @Column(name = "version", nullable = false)
    private Long version;

    @Column(name = "return_id", nullable = false)
    @NotNull
    @Positive
    private Long returnId;

    @Column(name = "shipment_line_id", nullable = false)
    @NotNull
    @Positive
    private Long shipmentLineId;

    @Column(name = "requested_qty", nullable = false)
    @NotNull
    private Integer requestedQty;

    @ColumnDefault("0")
    @Column(name = "received_qty", nullable = false)
    @NotNull
    private Integer receivedQty = 0;

    @ColumnDefault("0")
    @Column(name = "restocked_qty", nullable = false)
    @NotNull
    private Integer restockedQty = 0;

    @Column(name = "reason", nullable = false, columnDefinition = "text")
    @NotBlank
    private String reason;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "return_id", insertable = false, updatable = false)
    @Setter(AccessLevel.NONE)
    private ReturnRequest returnRequest;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "shipment_line_id", insertable = false, updatable = false)
    @Setter(AccessLevel.NONE)
    private ShipmentLine shipmentLine;
}
