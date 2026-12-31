package com.drone.server.api.drone.dto.response;

import com.drone.server.api.medication.entity.Medication;
import lombok.Data;

@Data
public class MedicationResponse {
    String name;

    Integer weight;

    String code;

    String image;

    public MedicationResponse(Medication entity) {
        this.name = entity.getName();
        this.weight = entity.getWeight();
        this.code = entity.getCode();
        this.image = entity.getImage();
    }
}
