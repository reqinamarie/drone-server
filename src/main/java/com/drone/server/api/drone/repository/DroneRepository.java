package com.drone.server.api.drone.repository;

import com.drone.server.api.drone.entity.Drone;
import com.drone.server.common.consts.DroneState;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DroneRepository extends JpaRepository<Drone, Integer> {
    List<Drone> findByStateIn(List<DroneState> state);
    List<Drone> findByStateNot(DroneState state);
    Drone findBySerialNumber(String serialNumber);
}
