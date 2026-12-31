package com.drone.server.api.drone.controller;

import com.drone.server.api.drone.dto.form.LoadForm;
import com.drone.server.api.drone.dto.response.DroneResponse;
import com.drone.server.api.drone.dto.form.DroneCreateForm;
import com.drone.server.api.drone.dto.response.LoadResponse;
import com.drone.server.api.drone.service.DroneService;
import com.drone.server.common.consts.DroneState;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/v1/drones")
@AllArgsConstructor
public class DroneController {

    private final DroneService service;

    @PostMapping
    public DroneResponse register(@Valid @RequestBody DroneCreateForm form) throws Exception {
        return service.create(form);
    }

    @GetMapping("/available")
    public List<DroneResponse> listAvailable() {
        return service.listAvailable();
    }

    @GetMapping("/{serialNumber}")
    public DroneResponse detail(@PathVariable String serialNumber) {
        return service.get(serialNumber);
    }

    @GetMapping("/{serialNumber}/load")
    public LoadResponse getLoad(@PathVariable String serialNumber) {
        return service.getDroneLoad(serialNumber);
    }

    @PostMapping("/{serialNumber}/load")
    public void load(@PathVariable String serialNumber, @Valid @RequestBody LoadForm form) throws Exception {
        service.addDroneLoad(serialNumber, form);
    }
}
