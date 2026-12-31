package com.drone.server.api.drone.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity
@Setter
@Getter
@Table(name = "drone_model")
public class DroneModel {

    @Id
    private String model;

    @Column(nullable = false)
    private Integer weightLimit;
}