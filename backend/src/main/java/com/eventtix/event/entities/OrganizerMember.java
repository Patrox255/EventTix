package com.eventtix.event.entities;

import com.eventtix.user.entities.User;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name="organizer_member")
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class OrganizerMember {
    @Id
    @GeneratedValue(strategy = jakarta.persistence.GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    @ManyToOne()
    @JoinColumn(name = "organizer_id")
    private Organizer organizer;

    @ManyToOne
    @JoinColumn(name="user_id")
    private User user;

    @ManyToOne
    @JoinColumn(name="member_role_id")
    private OrganizerMemberRole memberRole;
}
