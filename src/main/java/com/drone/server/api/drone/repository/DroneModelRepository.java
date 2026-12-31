package com.drone.server.api.drone.repository;

import com.drone.server.api.drone.entity.DroneModel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DroneModelRepository extends JpaRepository<DroneModel, String> {
}
