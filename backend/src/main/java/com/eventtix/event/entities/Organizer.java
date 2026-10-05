package com.eventtix.event.entities;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.LinkedHashSet;
import java.util.Set;
import java.util.UUID;

@Getter
@Setter
@Entity
@Table(name = "organizer")
public class Organizer {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private UUID id;

    @Column(name = "name")
    private String name;

    @Column(name = "summary")
    private String summary;

    @OneToMany(mappedBy = "organizer", cascade = {CascadeType.PERSIST, CascadeType.REMOVE}, orphanRemoval = true)
    private Set<EventInformation> eventInformations = new LinkedHashSet<>();

    @OneToMany(mappedBy="organizer", cascade = {CascadeType.PERSIST, CascadeType.REMOVE}, orphanRemoval = true)
    private Set<OrganizerMember> organizerMembers = new LinkedHashSet<>();

    public void addMember(OrganizerMember organizerMember) {
        organizerMembers.add(organizerMember);
        organizerMember.setOrganizer(this);
    }
    public void removeMember(OrganizerMember organizerMember) {
        organizerMembers.remove(organizerMember);
        organizerMember.setOrganizer(null);
    }
}