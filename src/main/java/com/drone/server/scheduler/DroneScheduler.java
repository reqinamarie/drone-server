package com.drone.server.scheduler;

import com.drone.server.api.drone.service.DroneService;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DroneScheduler {

    private final DroneService droneService;

    @Scheduled(cron = "0 * * * * *")
    public void processDroneStates() {
        droneService.processDroneStates();
    }
}
