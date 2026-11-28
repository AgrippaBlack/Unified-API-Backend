package com.example.UnifiedAPI;

import com.example.UnifiedAPI.entity.Tenant;
import com.example.UnifiedAPI.entity.User;
import com.example.UnifiedAPI.repository.TenantRepository;
import com.example.UnifiedAPI.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@AutoConfigureMockMvc
public class AuthControllerIntegrationTest extends IntegrationTestBase{
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private TenantRepository tenantRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private Tenant tenant ;

    @BeforeEach
    void setup()
    {
        userRepository.deleteAll();;
        tenantRepository.deleteAll();

        tenant = new Tenant();

        tenant.setName("Test Tenant");
        tenant = tenantRepository.save(tenant);

        User user = new User();
        user.setEmail("test@example.com");

        user.setPassword(passwordEncoder.encode("password123"));
        user.setTenant(tenant);
        user.setRole("ADMIN");
        userRepository.save(user);
    }

    @Test
    void login_withValidCredentials_returnsToken() throws Exception{
        String requestBody = """
            {
              "email": "test@example.com",
              "password": "password123"
            }
            """;

        mockMvc.perform(post("/api/auth/login")
                .contentType("application/json")
                .content(requestBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").exists())
                .andExpect(jsonPath("$.email").value("test@example.com"));
    }

    @Test
    void login_withWrongPassword_returnsError() throws Exception
    {
        String requestBody = """
            {
              "email": "test@example.com",
              "password": "password1234"
            }
            """;

        mockMvc.perform(post("/api/auth/login")
                .contentType("application/json")
                .content(requestBody))
                .andExpect(status().is4xxClientError());
    }


}
