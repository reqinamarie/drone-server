package com.drone.server.api.drone.service;

import com.drone.server.api.drone.dto.form.LoadForm;
import com.drone.server.api.drone.dto.response.LoadResponse;
import com.drone.server.api.drone.entity.Drone;
import com.drone.server.api.drone.dto.response.DroneResponse;
import com.drone.server.api.drone.entity.DroneModel;
import com.drone.server.api.drone.dto.form.DroneCreateForm;
import com.drone.server.api.drone.repository.DroneModelRepository;
import com.drone.server.api.drone.repository.DroneRepository;
import com.drone.server.api.medication.entity.Medication;
import com.drone.server.api.drone.dto.response.MedicationResponse;
import com.drone.server.api.medication.repository.MedicationRepository;
import com.drone.server.common.consts.DroneState;
import com.drone.server.common.consts.ErrorCode;
import com.drone.server.common.ServiceException;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@AllArgsConstructor
@Slf4j
public class DroneService {

    private final DroneRepository droneRepository;

    private final DroneModelRepository droneModelRepository;

    private final MedicationRepository medicationRepository;

    private Drone getDroneBySerialNumber(String serialNumber) {
        Drone entity = droneRepository.findBySerialNumber(serialNumber);

        if (entity == null) {
            throw new ServiceException(ErrorCode.DRONE_NOT_FOUND);
        }

        return entity;
    }

    public DroneResponse get(String serialNumber) {
        Drone entity = getDroneBySerialNumber(serialNumber);
        return new DroneResponse(entity);
    }

    public List<DroneResponse> listAvailable() {
        List<Drone> droneList = droneRepository.findByStateIn(List.of(DroneState.IDLE, DroneState.LOADING));
        return droneList.stream().map(DroneResponse::new).toList();
    }

    public DroneResponse create(DroneCreateForm form) {
        DroneModel model = droneModelRepository
                .findById(form.getModel())
                .orElseThrow(() -> new ServiceException(ErrorCode.VALIDATION_FAILED, "Drone model does not exist"));

        validateUniqueSerialCode(form.getSerialNumber());

        Drone entity = droneRepository.save(form.toEntity(model));
        return new DroneResponse(entity);
    }

    private void validateUniqueSerialCode(String serialNumber) {
        Drone entity = droneRepository.findBySerialNumber(serialNumber);
        if (entity != null) {
            throw new ServiceException(ErrorCode.DUPLICATE_DRONE_SERIAL_NUMBER);
        }
    }

    public LoadResponse getDroneLoad(String serialNumber) {
        Drone drone = getDroneBySerialNumber(serialNumber);
        List<Medication> medicationList = medicationRepository.findByDroneId(drone.getId());

        Integer totalWeight = medicationList.stream().mapToInt(Medication::getWeight).sum();
        List<MedicationResponse> dtoList = medicationList.stream().map(MedicationResponse::new).toList();

        return new LoadResponse(totalWeight, dtoList);
    }

    @Transactional
    public void addDroneLoad(String serialNumber, LoadForm form) {
        Drone drone = getDroneBySerialNumber(serialNumber);

        validateDroneStateForLoading(drone);
        validateWeightCapacity(drone, form.getWeight());

        medicationRepository.save(form.toEntity(drone.getId()));
    }

    private void validateDroneStateForLoading(Drone drone) {
        if (DroneState.IDLE.equals(drone.getState())) {
            if (drone.getBatteryCapacity() < 25) {
                throw new ServiceException(ErrorCode.INSUFFICIENT_BATTERY);
            }

            drone.setState(DroneState.LOADING);
        } else if (!DroneState.LOADING.equals(drone.getState())) {
            throw new ServiceException(ErrorCode.DRONE_NOT_AVAILABLE);
        }
    }

    private Integer getTotalWeightByDroneId(Integer droneId) {
        return medicationRepository
                .findByDroneId(droneId)
                .stream()
                .mapToInt(Medication::getWeight)
                .sum();
    }

    private void validateWeightCapacity(Drone drone, Integer newLoadWeight) {
        Integer currentWeight = getTotalWeightByDroneId(drone.getId());
        Integer maxWeight = drone.getModel().getWeightLimit();

        if (currentWeight + newLoadWeight > maxWeight) {
            throw new ServiceException(ErrorCode.LOAD_LIMIT_EXCEEDED);
        }
    }

    @Transactional
    public void processDroneStates() {
        List<Drone> droneList = droneRepository.findByStateNot(DroneState.IDLE);

        for (Drone d : droneList) {
            transitionDroneState(d);
        }
    }

    private void transitionDroneState(Drone d) {
        if (DroneState.IDLE.equals(d.getState())) return;

        DroneState newState = switch (d.getState()) {
            case LOADING -> DroneState.LOADED;
            case LOADED -> DroneState.DELIVERING;
            case DELIVERING -> DroneState.DELIVERED;
            case DELIVERED -> DroneState.RETURNING;
            case RETURNING, IDLE -> DroneState.IDLE;
        };

        if (DroneState.DELIVERED.equals(newState)) {
            unassignDeliveredMedication(d.getId());
            d.decreaseBattery(10);
        }

        log.info("Drone {} state transitioned from {} to {}", d.getSerialNumber(), d.getState(), newState);
        d.setState(newState);
    }

    private void unassignDeliveredMedication(Integer droneId) {
        List<Medication> medicationList = medicationRepository.findByDroneId(droneId);
        medicationList.forEach(medication -> medication.setDroneId(null));
    }
}
