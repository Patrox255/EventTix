package com.eventtix.user.entities;

import com.eventtix.locationSectionSubdivision.entities.LocationSectionSubdivision;
import com.eventtix.order.entities.Order;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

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
    private List<LocationSectionSubdivision> createdSectionSubdivisions;

    @OneToMany(mappedBy = "user")
    private Set<Order> orders;
}