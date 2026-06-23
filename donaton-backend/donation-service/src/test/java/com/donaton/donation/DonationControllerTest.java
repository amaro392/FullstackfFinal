package com.donaton.donation;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
public class DonationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    public void testGetAllDonations_ShouldReturnOk() throws Exception {
        mockMvc.perform(get("/api/donations")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());
    }

    @Test
    public void testCreateDonation_ShouldReturnCreated() throws Exception {
        mockMvc.perform(post("/api/donations/individual")
                .contentType(MediaType.TEXT_PLAIN)
                .content("Donación de prueba"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.description").value("Donación de prueba"));
    }

    @Test
    public void testGetDonationById_ShouldReturnOk() throws Exception {
        String response = mockMvc.perform(post("/api/donations/individual")
                .contentType(MediaType.TEXT_PLAIN)
                .content("Ropa de invierno"))
                .andReturn().getResponse().getContentAsString();

        Long id = Long.valueOf(((Number) com.jayway.jsonpath.JsonPath.read(response, "$.id")).longValue());

        mockMvc.perform(get("/api/donations/" + id)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.description").value("Ropa de invierno"));
    }

    @Test
    public void testGetDonationById_NotFound_ShouldReturn404() throws Exception {
        mockMvc.perform(get("/api/donations/999999")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());
    }

    @Test
    public void testUpdateDonation_ShouldReturnOk() throws Exception {
        String response = mockMvc.perform(post("/api/donations/corporate")
                .contentType(MediaType.TEXT_PLAIN)
                .content("Donación inicial"))
                .andReturn().getResponse().getContentAsString();

        Long id = Long.valueOf(((Number) com.jayway.jsonpath.JsonPath.read(response, "$.id")).longValue());

        mockMvc.perform(put("/api/donations/" + id)
                .contentType(MediaType.TEXT_PLAIN)
                .content("Donación actualizada"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.description").value("Donación actualizada"));
    }

    @Test
    public void testDeleteDonation_ShouldReturnNoContent() throws Exception {
        String response = mockMvc.perform(post("/api/donations/individual")
                .contentType(MediaType.TEXT_PLAIN)
                .content("Donación a eliminar"))
                .andReturn().getResponse().getContentAsString();

        Long id = Long.valueOf(((Number) com.jayway.jsonpath.JsonPath.read(response, "$.id")).longValue());

        mockMvc.perform(delete("/api/donations/" + id))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/donations/" + id))
                .andExpect(status().isNotFound());
    }

    @Test
    public void testGetDonations_ContentTypeIsJson() throws Exception {
        mockMvc.perform(get("/api/donations")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(content().contentType(MediaType.APPLICATION_JSON));
    }
}