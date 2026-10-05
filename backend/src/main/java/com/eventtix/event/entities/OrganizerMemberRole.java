package com.eventtix.event.entities;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name="organizer_member_role")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class OrganizerMemberRole {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name="id")
    private Integer id;

    @Column(name="name")
    @Enumerated(EnumType.STRING)
    private OrganizerMemberRoleEnum name;
}
