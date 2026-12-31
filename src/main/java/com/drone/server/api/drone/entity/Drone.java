package com.drone.server.api.drone.entity;

import com.drone.server.common.consts.DroneState;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

@Entity
@Getter
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class Drone {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Integer id;

    String serialNumber;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "model", nullable = false)
    DroneModel model;

    Integer batteryCapacity;

    @Enumerated(EnumType.STRING)
    DroneState state;

    public void decreaseBattery(Integer deduction) {
        this.batteryCapacity = Math.max(0, batteryCapacity-deduction);
    }
}
