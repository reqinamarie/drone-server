package com.drone.server.api.drone.dto.form;

import com.drone.server.api.drone.entity.Drone;
import com.drone.server.api.drone.entity.DroneModel;
import com.drone.server.api.medication.entity.Medication;
import com.drone.server.common.consts.DroneState;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Data;
import org.hibernate.validator.constraints.Length;

@Data
public class LoadForm {
    @Pattern(regexp = "[A-Za-z0-9\\-_]+")
    @NotEmpty
    String name;

    @Min(1)
    @NotNull
    Integer weight;

    @Pattern(regexp = "[A-Z0-9_]+")
    @NotEmpty
    String code;

    @NotEmpty
    String image;

    public Medication toEntity (Integer droneId) {
        Medication entity = new Medication();
        entity.setName(name);
        entity.setWeight(weight);
        entity.setCode(code);
        entity.setImage(image);
        entity.setDroneId(droneId);

        return entity;
    }
}
