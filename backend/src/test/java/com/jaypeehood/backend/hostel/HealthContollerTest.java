package com.jaypeehood.backend.hostel;

import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(HostelController.class)
class HostelControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private HostelService hostelService;

    @Test
    void listHostelsReturnsOkWithHostelCodes() throws Exception {
        when(hostelService.listHostels()).thenReturn(List.of(
                new HostelResponse(UUID.randomUUID(), "H1"),
                new HostelResponse(UUID.randomUUID(), "H2")
        ));

        mockMvc.perform(get("/api/v1/hostels"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].code").value("H1"))
                .andExpect(jsonPath("$[1].code").value("H2"));
    }
}
