package com.drone.server.api.medication.entity;

import com.drone.server.api.drone.entity.Drone;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class Medication {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Integer id;

    String name;

    Integer weight;

    String code;

    String image;

    Integer droneId;
}
