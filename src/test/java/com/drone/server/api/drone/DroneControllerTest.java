package com.drone.server.api.drone;

import com.drone.server.api.drone.controller.DroneController;
import com.drone.server.api.drone.dto.form.DroneCreateForm;
import com.drone.server.api.drone.dto.form.LoadForm;
import com.drone.server.api.drone.dto.response.DroneResponse;
import com.drone.server.api.drone.dto.response.LoadResponse;
import com.drone.server.api.drone.service.DroneService;
import com.drone.server.api.medication.entity.Medication;
import com.drone.server.api.drone.dto.response.MedicationResponse;
import com.drone.server.common.ServiceException;
import com.drone.server.common.consts.DroneState;
import com.drone.server.common.consts.ErrorCode;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(DroneController.class)
public class DroneControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private DroneService droneService;

    private DroneResponse createDroneResponse(String serialNumber) {
        return new DroneResponse(serialNumber, "LIGHTWEIGHT", 250, 100, DroneState.IDLE);
    }

    @Test
    public void register_shouldReturn200() throws Exception {
        when(droneService.create(any(DroneCreateForm.class)))
                .thenReturn(createDroneResponse("DRONE001"));

        String requestBody = """
                {
                    "serialNumber": "DRONE001",
                    "model": "LIGHTWEIGHT"
                }
        """;

        mockMvc.perform(post("/v1/drones")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.serialNumber").value("DRONE001"));

        verify(droneService).create(any(DroneCreateForm.class));
    }

    @Test
    public void register_invalidModel_shouldReturn400() throws Exception {
        String requestBody = """
                {
                    "serialNumber": "DRONE001",
                    "model": "INVALID"
                }
        """;

        mockMvc.perform(post("/v1/drones")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest());
        
        verifyNoInteractions(droneService);
    }

    @Test
    public void register_missingSerialNumber_shouldReturn400() throws Exception {
        String requestBody = """
                {
                    "model": "LIGHTWEIGHT"
                }
        """;

        mockMvc.perform(post("/v1/drones")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(droneService);
    }

    @Test
    public void register_duplicateSerialNumber_shouldReturn409() throws Exception {
        String requestBody = """
                {
                    "serialNumber": "DRONE001",
                    "model": "LIGHTWEIGHT"
                }
        """;

        when(droneService.create(any(DroneCreateForm.class)))
                .thenThrow(new ServiceException(ErrorCode.DUPLICATE_DRONE_SERIAL_NUMBER));

        mockMvc.perform(post("/v1/drones")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isConflict());
    }

    @Test
    public void listAvailable_shouldReturn200() throws Exception {
        when(droneService.listAvailable())
                .thenReturn(List.of(createDroneResponse("DRONE001")));

        mockMvc.perform(get("/v1/drones/available"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].serialNumber").value("DRONE001"))
                .andExpect(jsonPath("$[0].state").value("IDLE"));

        verify(droneService).listAvailable();
    }

    @Test
    public void detail_shouldReturn200() throws Exception {
        when(droneService.get("DRONE001"))
                .thenReturn(createDroneResponse("DRONE001"));

        mockMvc.perform(get("/v1/drones/DRONE001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.serialNumber").value("DRONE001"));

        verify(droneService).get("DRONE001");
    }

    @Test
    public void detail_doesNotExist_shouldReturn404() throws Exception {
        when(droneService.get("DRONE001"))
                .thenThrow(new ServiceException(ErrorCode.DRONE_NOT_FOUND));

        mockMvc.perform(get("/v1/drones/DRONE001"))
                .andExpect(status().isNotFound());
    }

    @Test
    public void getLoad_shouldReturn200() throws Exception {
        Medication medication = new Medication();
        medication.setWeight(10);

        when(droneService.getDroneLoad("DRONE001"))
                .thenReturn(new LoadResponse(10, List.of(new MedicationResponse(medication))));

        mockMvc.perform(get("/v1/drones/DRONE001/load"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalWeight").value(10))
                .andExpect(jsonPath("$.medications[0].weight").value(10));

        verify(droneService).getDroneLoad("DRONE001");
    }

    @Test
    public void getLoad_doesNotExist_shouldReturn404() throws Exception {
        when(droneService.getDroneLoad("DRONE001"))
                .thenThrow(new ServiceException(ErrorCode.DRONE_NOT_FOUND));

        mockMvc.perform(get("/v1/drones/DRONE001/load"))
                .andExpect(status().isNotFound());
    }

    @Test
    public void load_shouldReturn200() throws Exception {
        String requestBody = """
                {
                    "name": "NAME",
                    "weight": 10,
                    "code": "CODE",
                    "image": "image.png"
                }
        """;

        mockMvc.perform(post("/v1/drones/DRONE001/load")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isOk());

        verify(droneService).addDroneLoad(eq("DRONE001"), any(LoadForm.class));
    }

    @Test
    public void load_missingField_shouldReturn400() throws Exception {
        String requestBody = """
                {
                    "name": "NAME",
                    "weight": 10,
                    "code": "CODE"
                }
        """;

        mockMvc.perform(post("/v1/drones/DRONE001/load")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest());
        
        verifyNoInteractions(droneService);
    }

    @Test
    public void load_invalidPattern_shouldReturn400() throws Exception {
        String requestBody = """
                {
                    "name": "!!!",
                    "weight": 10,
                    "code": "CODE",
                    "image": "image.png"
                }
        """;

        mockMvc.perform(post("/v1/drones/DRONE001/load")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest());
        
        verifyNoInteractions(droneService);
    }

    @Test
    public void load_invalidWeight_shouldReturn400() throws Exception {
        String requestBody = """
                {
                    "name": "NAME",
                    "weight": -10,
                    "code": "CODE",
                    "image": "image.png"
                }
        """;

        mockMvc.perform(post("/v1/drones/DRONE001/load")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest());
        
        verifyNoInteractions(droneService);
    }


    @Test
    public void load_doesNotExist_shouldReturn404() throws Exception {
        String requestBody = """
                {
                    "name": "NAME",
                    "weight": 10,
                    "code": "CODE",
                    "image": "image.png"
                }
        """;

        doThrow(new ServiceException(ErrorCode.DRONE_NOT_FOUND))
                .when(droneService)
                .addDroneLoad(eq("DRONE001"), any(LoadForm.class));

        mockMvc.perform(post("/v1/drones/DRONE001/load")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isNotFound());
    }

    @Test
    public void load_insufficientBattery_shouldReturn409() throws Exception {
        String requestBody = """
                {
                    "name": "NAME",
                    "weight": 10,
                    "code": "CODE",
                    "image": "image.png"
                }
        """;

        doThrow(new ServiceException(ErrorCode.INSUFFICIENT_BATTERY))
                .when(droneService)
                .addDroneLoad(eq("DRONE001"), any(LoadForm.class));

        mockMvc.perform(post("/v1/drones/DRONE001/load")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isConflict());
    }

    @Test
    public void load_droneNotAvailable_shouldReturn409() throws Exception {
        String requestBody = """
                {
                    "name": "NAME",
                    "weight": 10,
                    "code": "CODE",
                    "image": "image.png"
                }
        """;

        doThrow(new ServiceException(ErrorCode.DRONE_NOT_AVAILABLE))
                .when(droneService)
                .addDroneLoad(eq("DRONE001"), any(LoadForm.class));

        mockMvc.perform(post("/v1/drones/DRONE001/load")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isConflict());
    }

    @Test
    public void load_overCapacity_shouldReturn409() throws Exception {
        String requestBody = """
                {
                    "name": "NAME",
                    "weight": 10,
                    "code": "CODE",
                    "image": "image.png"
                }
        """;

        doThrow(new ServiceException(ErrorCode.LOAD_LIMIT_EXCEEDED))
                .when(droneService)
                .addDroneLoad(eq("DRONE001"), any(LoadForm.class));

        mockMvc.perform(post("/v1/drones/DRONE001/load")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isConflict());
    }
}
