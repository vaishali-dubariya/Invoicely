package com.example.Invoicely.model;

import com.example.Invoicely.enums.Status;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "invoice")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Invoice {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String invoiceNumber;

    @Column(nullable = false)
    private LocalDate issueDate;

    @Column(nullable = false)
    private LocalDate dueDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Status status;

    @Column(precision = 5, scale = 2)
    private BigDecimal taxRate;

    @Column(precision = 12, scale = 2)
    private BigDecimal discount;

    @Column(precision = 12, scale = 2)
    private BigDecimal subtotal;

    @Column(precision = 12, scale = 2)
    private BigDecimal totalAmount;

    @Column(nullable = true)
    private String notes;

    @Builder.Default
    @Column(updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    @ManyToOne
    @JoinColumn(name="user_id", nullable = false)
    private User user;

    @ManyToOne
    @JoinColumn(name="client_id",nullable =false)
    private Client client;

    @Builder.Default
    @OneToMany(mappedBy = "invoice", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<InvoiceItem> items = new ArrayList<>();

    public void recalculateTotals(){
        BigDecimal sub = BigDecimal.ZERO;
        for(InvoiceItem item : items){
            sub = sub.add(item.getLineTotal());
        }
        this.subtotal=sub;

        BigDecimal disc = discount != null ? discount : BigDecimal.ZERO;
        BigDecimal rate = taxRate != null ? taxRate :BigDecimal.ZERO;

        BigDecimal taxable = sub.subtract(disc);
        if(taxable.compareTo(BigDecimal.ZERO)<0){
            taxable = BigDecimal.ZERO;
        }

        BigDecimal tax = taxable.multiply(rate)
                .divide(BigDecimal.valueOf(100),2,RoundingMode.HALF_UP);

        this.totalAmount = taxable.add(tax);
    }
}
