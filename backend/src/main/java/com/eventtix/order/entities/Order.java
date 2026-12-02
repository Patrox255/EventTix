package com.eventtix.order.entities;

import com.eventtix.orderBillingDetails.entities.OrderBillingDetailsSnapshot;
import com.eventtix.payment.PaymentProviderType;
import com.eventtix.ticket.entities.Ticket;
import com.eventtix.user.entities.User;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.Formula;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "\"order\"")
@Getter
@Setter
public class Order {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id")
    private UUID id;

    @ManyToOne
    @JoinColumn(name = "status_id")
    private OrderStatus status;

    @Column(name = "price")
    private BigDecimal totalPrice;

    @Column(name = "payment_session_id")
    private String paymentSessionId;

    @Column(name = "payment_provider")
    @Enumerated(EnumType.STRING)
    private PaymentProviderType paymentProvider;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;

    @Column(name = "expires_at")
    private Instant expiresAt;

    // Used to store a user-friendly order number for display or help desk purposes.
    @Column(name = "user_order_number")
    private String userOrderNumber;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "billing_details_snapshot", columnDefinition = "jsonb")
    private OrderBillingDetailsSnapshot billingDetailsSnapshot;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Ticket> tickets;

    // Basically this field is utilized when fetching a paged list of orders for a user. Instead of an approach with
    // @EntityGraph we can use this field for the pagination to be correctly applied instead of fetching all orders
    // and managing the pagination in memory.
    @Formula("""
                SELECT COUNT(t.id) FROM ticket t WHERE t.order_id = id
            """)
    private Long ticketsCount;
}
