package com.carrental.auth.controller;

import com.carrental.branch.dto.BranchResponseDTO;
import com.carrental.branch.dto.CreateBranchRequestDTO;
import com.carrental.branch.service.BranchService;
import com.carrental.tenant.TenantContext;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class BranchControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private BranchService branchService;

    private UUID tenantId;
    private UUID branchId;
    private BranchResponseDTO branchResponse;

    @BeforeEach
    void setUp() {
        tenantId = UUID.randomUUID();
        branchId = UUID.randomUUID();
        TenantContext.setTenantId(tenantId);

        branchResponse = BranchResponseDTO.builder()
                .id(branchId)
                .tenantId(tenantId)
                .code("CN01")
                .name("Chi nhánh Q1")
                .address("123 Nguyễn Huệ")
                .city("TP. HCM")
                .status("ACTIVE")
                .build();
    }

    @AfterEach
    void tearDown() {
        TenantContext.clear();
    }

    @Test
    @DisplayName("GET /api/v1/branches - Trả về 200 OK và danh sách phân trang")
    @WithMockUser(roles = "TENANT_ADMIN")
    void getBranches_shouldReturn200() throws Exception {
        when(branchService.getBranches(eq(tenantId), any(), any(), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(branchResponse)));

        mockMvc.perform(get("/api/v1/branches"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.content[0].code").value("CN01"));
    }

    @Test
    @DisplayName("POST /api/v1/branches - Trả về 201 Created khi tạo chi nhánh thành công")
    @WithMockUser(roles = "TENANT_ADMIN")
    void createBranch_shouldReturn201() throws Exception {
        CreateBranchRequestDTO request = new CreateBranchRequestDTO("CN01", "Chi nhánh Q1", "0901234567", "123 Nguyễn Huệ", "TP. HCM", "Quận 1", "Bến Nghé", "07:00 - 21:00");

        when(branchService.createBranch(eq(tenantId), any(CreateBranchRequestDTO.class)))
                .thenReturn(branchResponse);

        mockMvc.perform(post("/api/v1/branches")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.code").value("CN01"));
    }

    @Test
    @DisplayName("DELETE /api/v1/branches/{id} - Trả về 200 OK khi xóa thành công")
    @WithMockUser(roles = "TENANT_ADMIN")
    void deleteBranch_shouldReturn200() throws Exception {
        mockMvc.perform(delete("/api/v1/branches/{id}", branchId)
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
    }
}
