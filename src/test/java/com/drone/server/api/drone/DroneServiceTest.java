package com.drone.server.api.drone;

import com.drone.server.api.drone.dto.form.DroneCreateForm;
import com.drone.server.api.drone.dto.form.LoadForm;
import com.drone.server.api.drone.dto.response.DroneResponse;
import com.drone.server.api.drone.dto.response.LoadResponse;
import com.drone.server.api.drone.entity.Drone;
import com.drone.server.api.drone.entity.DroneModel;
import com.drone.server.api.drone.repository.DroneModelRepository;
import com.drone.server.api.drone.repository.DroneRepository;
import com.drone.server.api.drone.service.DroneService;
import com.drone.server.api.medication.entity.Medication;
import com.drone.server.api.medication.repository.MedicationRepository;
import com.drone.server.common.ServiceException;
import com.drone.server.common.consts.DroneState;
import com.drone.server.common.consts.ErrorCode;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
public class DroneServiceTest {
    @Mock
    private DroneRepository droneRepository;

    @Mock
    private DroneModelRepository droneModelRepository;

    @Mock
    private MedicationRepository medicationRepository;

    @InjectMocks
    private DroneService droneService;

    private void mockDroneDoesNotExist() {
        Mockito.when(droneRepository.findBySerialNumber(Mockito.anyString()))
                .thenReturn(null);
    }

    private DroneModel createDroneModel() {
        DroneModel droneModel = new DroneModel();
        droneModel.setModel("LIGHTWEIGHT");
        droneModel.setWeightLimit(250);

        return droneModel;
    }

    private void mockGetDroneBySerialNumber(String serialNumber) {
        Drone entity = new Drone();
        entity.setId(1);
        entity.setSerialNumber(serialNumber);
        entity.setModel(createDroneModel());

        Mockito.when(droneRepository.findBySerialNumber(Mockito.anyString()))
                .thenReturn(entity);
    }

    @Test
    public void get_whenDroneExists_success() {
        String serialNumber = "DRONE001";
        mockGetDroneBySerialNumber(serialNumber);
        DroneResponse response = droneService.get(serialNumber);

        assertEquals(serialNumber, response.getSerialNumber());
        verify(droneRepository).findBySerialNumber(serialNumber);
    }

    @Test
    public void get_whenDroneDoesNotExist_shouldThrow() {
        mockDroneDoesNotExist();

        ServiceException ex = assertThrows(
                ServiceException.class,
                () -> droneService.get("DRONE001")
        );

        assertEquals(ErrorCode.DRONE_NOT_FOUND, ex.getCode());
        verify(droneRepository).findBySerialNumber("DRONE001");
    }

    private Drone createDrone(Integer id, String serialNumber, Integer batteryCapacity, DroneState state) {
        Drone drone = new Drone();
        drone.setId(id);
        drone.setSerialNumber(serialNumber);
        drone.setModel(createDroneModel());
        drone.setBatteryCapacity(batteryCapacity);
        drone.setState(state);

        return drone;
    }

    @Test
    public void listAvailable_shouldGetIdleOrLoadingOnly() {
        List<Drone> droneList = List.of(
                createDrone(1, "DRONE001", 100, DroneState.IDLE),
                createDrone(2, "DRONE002", 100, DroneState.LOADING)
        );

        Mockito.when(droneRepository.findByStateIn(any()))
                .thenReturn(droneList);

        List<DroneResponse> response = droneService.listAvailable();
        assertEquals("DRONE001", response.get(0).getSerialNumber());
        assertEquals("DRONE002", response.get(1).getSerialNumber());

        verify(droneRepository).findByStateIn(
                List.of(DroneState.IDLE, DroneState.LOADING));
    }

    @Test
    public void create_shouldSucceed() {
        DroneModel model = createDroneModel();

        DroneCreateForm form = new DroneCreateForm();
        form.setSerialNumber("DRONE001");
        form.setModel(model.getModel());

        Drone drone = form.toEntity(model);

        Mockito.when(droneModelRepository.findById(any())).thenReturn(Optional.of(model));
        Mockito.when(droneRepository.findBySerialNumber(any())).thenReturn(null);
        Mockito.when(droneRepository.save(any())).thenReturn(drone);

        DroneResponse response = droneService.create(form);
        assertEquals("DRONE001", response.getSerialNumber());
        assertEquals(model.getModel(), response.getModel());
        assertEquals(model.getWeightLimit(), response.getWeightLimit());
        assertEquals(100, response.getBatteryCapacity());
        assertEquals(DroneState.IDLE, response.getState());

        verify(droneModelRepository).findById(model.getModel());
    }

    @Test
    public void create_modelDoesNotExist_shouldThrow() {
        Mockito.when(droneModelRepository.findById(any())).thenReturn(Optional.empty());

        DroneCreateForm form = new DroneCreateForm();
        form.setSerialNumber("DRONE001");
        form.setModel("INVALID");

        ServiceException ex = assertThrows(
                ServiceException.class,
                () -> droneService.create(form)
        );

        assertEquals(ErrorCode.VALIDATION_FAILED, ex.getCode());
    }

    @Test
    public void create_duplicateSerialNumber_shouldThrow() {
        DroneModel model = createDroneModel();

        DroneCreateForm form = new DroneCreateForm();
        form.setSerialNumber("DRONE001");
        form.setModel(model.getModel());

        Drone drone = form.toEntity(model);

        Mockito.when(droneModelRepository.findById(any())).thenReturn(Optional.of(model));
        Mockito.when(droneRepository.findBySerialNumber(any())).thenReturn(drone);

        ServiceException ex = assertThrows(
                ServiceException.class,
                () -> droneService.create(form)
        );

        assertEquals(ErrorCode.DUPLICATE_DRONE_SERIAL_NUMBER, ex.getCode());
        verify(droneRepository, never()).save(any());
    }

    @Test
    public void getDroneLoad_emptyLoad_success() {
        String serialNumber = "DRONE001";
        mockGetDroneBySerialNumber(serialNumber);

        Mockito.when(medicationRepository.findByDroneId(any())).thenReturn(List.of());

        LoadResponse response = droneService.getDroneLoad(serialNumber);
        assertEquals(0, response.getTotalWeight());
        assertEquals(0, response.getMedications().size());

        verify(droneRepository).findBySerialNumber(serialNumber);
        verify(medicationRepository).findByDroneId(1);
    }

    private Medication createMedication(Integer weight) {
        Medication medication = new Medication();
        medication.setName("MED");
        medication.setWeight(weight);
        medication.setCode("CODE");
        medication.setImage("image.png");
        medication.setDroneId(1);

        return medication;
    }

    @Test
    public void getDroneLoad_hasLoad_success() {
        String serialNumber = "DRONE001";
        mockGetDroneBySerialNumber(serialNumber);

        List<Medication> medicationList = List.of(
                createMedication(10),
                createMedication(20),
                createMedication(5)
        );

        Mockito.when(medicationRepository.findByDroneId(any())).thenReturn(medicationList);

        LoadResponse response = droneService.getDroneLoad(serialNumber);
        assertEquals(35, response.getTotalWeight());
        assertEquals(3, response.getMedications().size());

        verify(droneRepository).findBySerialNumber(serialNumber);
        verify(medicationRepository).findByDroneId(1);
    }

    private LoadForm createLoadForm(Integer weight) {
        LoadForm form = new LoadForm();
        form.setCode("CODE");
        form.setName("NAME");
        form.setImage("image.png");
        form.setWeight(weight);

        return form;
    }

    @Test
    public void addDroneLoad_idle_shouldTransitionToLoading() {
        String serialNumber = "DRONE001";
        Drone drone = createDrone(1, serialNumber, 25, DroneState.IDLE);
        LoadForm form = createLoadForm(100);

        Mockito.when(droneRepository.findBySerialNumber(any())).thenReturn(drone);
        Mockito.when(medicationRepository.findByDroneId(any())).thenReturn(List.of());

        droneService.addDroneLoad(serialNumber, form);
        assertEquals(DroneState.LOADING, drone.getState());

        ArgumentCaptor<Medication> captor = ArgumentCaptor.forClass(Medication.class);
        verify(medicationRepository).save(captor.capture());
        Medication savedMedication = captor.getValue();

        assertEquals(drone.getId(), savedMedication.getDroneId());
        assertEquals(form.getWeight(), savedMedication.getWeight());
    }

    @Test
    public void addDroneLoad_loading_shouldStayLoading() {
        String serialNumber = "DRONE001";
        Drone drone = createDrone(1, serialNumber, 25, DroneState.LOADING);
        LoadForm form = createLoadForm(250);

        Mockito.when(droneRepository.findBySerialNumber(any())).thenReturn(drone);
        Mockito.when(medicationRepository.findByDroneId(any())).thenReturn(List.of());

        droneService.addDroneLoad(serialNumber, form);
        assertEquals(DroneState.LOADING, drone.getState());

        ArgumentCaptor<Medication> captor = ArgumentCaptor.forClass(Medication.class);
        verify(medicationRepository).save(captor.capture());
        Medication savedMedication = captor.getValue();

        assertEquals(drone.getId(), savedMedication.getDroneId());
        assertEquals(form.getWeight(), savedMedication.getWeight());
    }

    @Test
    public void addDroneLoad_loaded_shouldThrow() {
        String serialNumber = "DRONE001";
        Drone drone = createDrone(1, serialNumber, 25, DroneState.LOADED);
        LoadForm form = createLoadForm(10);

        Mockito.when(droneRepository.findBySerialNumber(any())).thenReturn(drone);

        ServiceException ex = assertThrows(
                ServiceException.class,
                () -> droneService.addDroneLoad(serialNumber, form)
        );

        assertEquals(ErrorCode.DRONE_NOT_AVAILABLE, ex.getCode());
        verify(medicationRepository, never()).save(any());

    }

    @Test
    public void addDroneLoad_batteryLessThan25_shouldThrow() {
        String serialNumber = "DRONE001";
        Drone drone = createDrone(1, serialNumber, 24, DroneState.IDLE);
        LoadForm form = createLoadForm(10);

        Mockito.when(droneRepository.findBySerialNumber(any())).thenReturn(drone);

        ServiceException ex = assertThrows(
                ServiceException.class,
                () -> droneService.addDroneLoad(serialNumber, form)
        );

        assertEquals(ErrorCode.INSUFFICIENT_BATTERY, ex.getCode());
        verify(medicationRepository, never()).save(any());
    }

    @Test
    public void addDroneLoad_loadTooHeavy_shouldThrow() {
        String serialNumber = "DRONE001";
        Drone drone = createDrone(1, serialNumber, 100, DroneState.IDLE);
        LoadForm form = createLoadForm(100);

        Mockito.when(droneRepository.findBySerialNumber(any())).thenReturn(drone);
        Mockito.when(medicationRepository.findByDroneId(any())).thenReturn(
                List.of(createMedication(100), createMedication(100)));

        ServiceException ex = assertThrows(
                ServiceException.class,
                () -> droneService.addDroneLoad(serialNumber, form)
        );

        assertEquals(ErrorCode.LOAD_LIMIT_EXCEEDED, ex.getCode());
        verify(medicationRepository, never()).save(any());
    }

    @Test
    public void addDroneLoad_exactAdditionalCapacity_success() {
        String serialNumber = "DRONE001";
        Drone drone = createDrone(1, serialNumber, 100, DroneState.IDLE);
        LoadForm form = createLoadForm(100);

        Mockito.when(droneRepository.findBySerialNumber(any())).thenReturn(drone);
        Mockito.when(medicationRepository.findByDroneId(any())).thenReturn(
                List.of(createMedication(100), createMedication(50)));

        droneService.addDroneLoad(serialNumber, form);
        assertEquals(DroneState.LOADING, drone.getState());

        ArgumentCaptor<Medication> captor = ArgumentCaptor.forClass(Medication.class);
        verify(medicationRepository).save(captor.capture());
        Medication savedMedication = captor.getValue();

        assertEquals(drone.getId(), savedMedication.getDroneId());
        assertEquals(form.getWeight(), savedMedication.getWeight());
    }

    @Test
    public void processDroneStates_success() {
        List<Drone> droneList = new ArrayList<>();
        droneList.add(createDrone(1, "DRONE001", 100, DroneState.LOADING));
        droneList.add(createDrone(2, "DRONE002", 100, DroneState.LOADED));
        droneList.add(createDrone(3, "DRONE003", 100, DroneState.DELIVERED));
        droneList.add(createDrone(4, "DRONE004", 100, DroneState.RETURNING));

        Mockito.when(droneRepository.findByStateNot(DroneState.IDLE)).thenReturn(droneList);

        droneService.processDroneStates();

        assertEquals(DroneState.LOADED, droneList.get(0).getState());
        assertEquals(DroneState.DELIVERING, droneList.get(1).getState());
        assertEquals(DroneState.RETURNING, droneList.get(2).getState());
        assertEquals(DroneState.IDLE, droneList.get(3).getState());
    }

    @Test
    public void processDroneStates_deliveringToDelivered_success() {
        List<Drone> droneList = new ArrayList<>();
        Drone drone = createDrone(1, "DRONE001", 100, DroneState.DELIVERING);
        droneList.add(drone);

        List<Medication> medicationList = new ArrayList<>();
        medicationList.add(createMedication(10));
        medicationList.add(createMedication(20));

        Mockito.when(droneRepository.findByStateNot(DroneState.IDLE)).thenReturn(droneList);
        Mockito.when(medicationRepository.findByDroneId(1)).thenReturn(medicationList);

        droneService.processDroneStates();

        assertEquals(DroneState.DELIVERED, drone.getState());
        assertEquals(90, drone.getBatteryCapacity());

        assertNull(medicationList.get(0).getDroneId());
        assertNull(medicationList.get(1).getDroneId());
    }
}
