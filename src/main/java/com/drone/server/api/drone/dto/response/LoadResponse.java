package com.drone.server.api.drone.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

@Data
@AllArgsConstructor
public class LoadResponse {
    Integer totalWeight;

    List<MedicationResponse> medications;
}
