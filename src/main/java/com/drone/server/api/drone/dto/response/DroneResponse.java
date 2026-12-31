package com.drone.server.api.drone.dto.response;

import com.drone.server.api.drone.entity.Drone;
import com.drone.server.api.drone.entity.DroneModel;
import com.drone.server.common.consts.DroneState;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.experimental.FieldDefaults;

@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
@AllArgsConstructor
public class DroneResponse {

    String serialNumber;

    String model;

    Integer weightLimit;

    Integer batteryCapacity;

    DroneState state;
    
    public DroneResponse(Drone entity) {
        this.serialNumber = entity.getSerialNumber();

        DroneModel droneModel = entity.getModel();
        this.model = droneModel.getModel();
        this.weightLimit = droneModel.getWeightLimit();

        this.batteryCapacity = entity.getBatteryCapacity();
        this.state = entity.getState();
    }

}
