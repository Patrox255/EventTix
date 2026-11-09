package com.eventtix.user.entities;

import com.eventtix.locationSectionSubdivision.entities.LocationSectionSubdivision;
import com.eventtix.order.entities.Order;
import com.eventtix.orderBillingDetails.entities.OrderBillingDetails;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@Getter
@Setter
@Entity
@Table(name = "\"user\"")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    @Column(name = "username")
    private String username;

    @Column(name = "password")
    private String password;

    @Column(name = "email")
    private String email;

    @ManyToOne
    @JoinColumn(name = "role_id")
    private Role role;

    @OneToOne(mappedBy = "user")
    private UserProfile userProfile;

    @OneToMany(mappedBy = "creator")
    private List<LocationSectionSubdivision> createdSectionSubdivisions = new ArrayList<>();

    @OneToMany(mappedBy = "user")
    private Set<Order> orders;

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<OrderBillingDetails> orderBillingDetails = new ArrayList<>();

    @ManyToOne
    @JoinColumn(name = "default_order_billing_details")
    private OrderBillingDetails defaultOrderBillingDetails;

    public void addOrderBillingDetails(OrderBillingDetails orderBillingDetails) {
        this.orderBillingDetails.add(orderBillingDetails);
        orderBillingDetails.setUser(this);
    }

    public void removeOrderBillingDetails(OrderBillingDetails orderBillingDetails) {
        this.orderBillingDetails.remove(orderBillingDetails);

        if (defaultOrderBillingDetails != null && defaultOrderBillingDetails.getId().equals(orderBillingDetails.getId())) {
            defaultOrderBillingDetails = null;
        }

        orderBillingDetails.setUser(null);
    }
}