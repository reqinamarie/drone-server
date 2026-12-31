package com.drone.server.api.drone.dto.form;

import com.drone.server.api.drone.entity.Drone;
import com.drone.server.api.drone.entity.DroneModel;
import com.drone.server.common.consts.DroneState;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Data;
import org.hibernate.validator.constraints.Length;

@Data
public class DroneCreateForm {
    @Length(min=1, max=100)
    @NotNull
    String serialNumber;

    @NotNull
    @Pattern(regexp = "(LIGHTWEIGHT|MIDDLEWEIGHT|CRUISERWEIGHT|HEAVYWEIGHT)",
            message = "should be LIGHTWEIGHT, MIDDLEWEIGHT, CRUISERWEIGHT or HEAVYWEIGHT")
    String model;

    public Drone toEntity(DroneModel droneModel) {
        Drone entity = new Drone();
        entity.setSerialNumber(serialNumber);
        entity.setModel(droneModel);
        entity.setBatteryCapacity(100);
        entity.setState(DroneState.IDLE);

        return entity;
    }

    // TODO: Delete
    public String toString() {
        return serialNumber + ", " + model;
    }
}
