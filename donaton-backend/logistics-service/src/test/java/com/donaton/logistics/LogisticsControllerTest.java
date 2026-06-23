package com.donaton.logistics;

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
public class LogisticsControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    public void testGetInventory_ShouldReturnOk() throws Exception {
        mockMvc.perform(get("/api/logistics/inventory")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());
    }

    @Test
    public void testCreateInventoryItem_ShouldReturnCreated() throws Exception {
        String inventoryJson = "{\"itemName\":\"Frazadas\",\"quantity\":100}";

        mockMvc.perform(post("/api/logistics/inventory")
                .contentType(MediaType.APPLICATION_JSON)
                .content(inventoryJson))
                .andExpect(status().isCreated());
    }

    @Test
    public void testGetInventoryItem_ShouldReturnOk() throws Exception {
        String inventoryJson = "{\"itemName\":\"Conservas\",\"quantity\":50}";

        String response = mockMvc.perform(post("/api/logistics/inventory")
                .contentType(MediaType.APPLICATION_JSON)
                .content(inventoryJson))
                .andReturn().getResponse().getContentAsString();

        Long id = Long.valueOf(((Number) com.jayway.jsonpath.JsonPath.read(response, "$.id")).longValue());

        mockMvc.perform(get("/api/logistics/inventory/" + id)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.itemName").value("Conservas"));
    }

    @Test
    public void testGetInventoryItem_NotFound_ShouldReturn404() throws Exception {
        mockMvc.perform(get("/api/logistics/inventory/999999")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());
    }

    @Test
    public void testUpdateInventoryItem_ShouldReturnOk() throws Exception {
        String createJson = "{\"itemName\":\"Ropa\",\"quantity\":20}";
        String response = mockMvc.perform(post("/api/logistics/inventory")
                .contentType(MediaType.APPLICATION_JSON)
                .content(createJson))
                .andReturn().getResponse().getContentAsString();

        Long id = Long.valueOf(((Number) com.jayway.jsonpath.JsonPath.read(response, "$.id")).longValue());

        String updateJson = "{\"itemName\":\"Ropa de invierno\",\"quantity\":35}";
        mockMvc.perform(put("/api/logistics/inventory/" + id)
                .contentType(MediaType.APPLICATION_JSON)
                .content(updateJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.quantity").value(35));
    }

    @Test
    public void testDeleteInventoryItem_ShouldReturnNoContent() throws Exception {
        String createJson = "{\"itemName\":\"Agua embotellada\",\"quantity\":200}";
        String response = mockMvc.perform(post("/api/logistics/inventory")
                .contentType(MediaType.APPLICATION_JSON)
                .content(createJson))
                .andReturn().getResponse().getContentAsString();

        Long id = Long.valueOf(((Number) com.jayway.jsonpath.JsonPath.read(response, "$.id")).longValue());

        mockMvc.perform(delete("/api/logistics/inventory/" + id))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/logistics/inventory/" + id))
                .andExpect(status().isNotFound());
    }

    @Test
    public void testInventoryContentTypeIsJson() throws Exception {
        mockMvc.perform(get("/api/logistics/inventory")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(content().contentType(MediaType.APPLICATION_JSON));
    }
}