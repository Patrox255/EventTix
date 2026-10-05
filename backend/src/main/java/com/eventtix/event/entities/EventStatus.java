package com.eventtix.event.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name="event_status")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class EventStatus {
    @Id
    @Column(name = "id")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    @Column(name="name")
    @Enumerated(EnumType.STRING)
    private EventStatusEnum name;
}
