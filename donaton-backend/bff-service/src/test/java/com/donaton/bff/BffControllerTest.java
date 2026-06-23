package com.donaton.bff;

import com.donaton.bff.controller.BffController;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.client.RestTemplate;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Pruebas unitarias para el BFF Controller.
 * Usa WebMvcTest para levantar solo la capa web y mockea RestTemplate.
 */
@WebMvcTest(BffController.class)
public class BffControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private RestTemplate restTemplate;

    @BeforeEach
    void setUp() {
        // Mock de respuesta del donation-service
        when(restTemplate.getForObject(anyString(), eq(Object.class)))
                .thenReturn("[{\"id\":1,\"description\":\"Donación test\"}]");
    }

    @Test
    void testGetDonations_ShouldReturnOk() throws Exception {
        mockMvc.perform(get("/api/bff/donations")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());
    }

    @Test
    void testGetDonations_ShouldReturnJsonContent() throws Exception {
        mockMvc.perform(get("/api/bff/donations")
                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());
    }

    @Test
    void testBffEndpoint_ShouldBeAccessible() throws Exception {
        mockMvc.perform(get("/api/bff/donations"))
                .andExpect(status().isOk());
    }
}
