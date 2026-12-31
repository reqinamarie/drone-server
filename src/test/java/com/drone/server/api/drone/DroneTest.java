package com.drone.server.api.drone;

import com.drone.server.api.drone.entity.Drone;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;

@ExtendWith(MockitoExtension.class)
public class DroneTest {
    @Test
    public void decreaseBattery_shouldDeduct() {
        Drone drone = new Drone();
        drone.setBatteryCapacity(100);

        drone.decreaseBattery(10);
        assertEquals(90, drone.getBatteryCapacity());

    }

    @Test
    public void decreaseBattery_shouldNotGoBelowZero() {
        Drone drone = new Drone();
        drone.setBatteryCapacity(5);

        drone.decreaseBattery(10);
        assertEquals(0, drone.getBatteryCapacity());

    }
}
