package com.example.bankingsecuritytest.controller;

import com.example.bankingsecuritytest.SecurityConfig;
import com.example.bankingsecuritytest.entity.Account;
import com.example.bankingsecuritytest.service.AccountService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AccountController.class)
@Import(SecurityConfig.class)
class AccountSecurityTest {

    private static final String NEW_ACCOUNT_JSON =
            "{\"accountNumber\":\"ACC1001\",\"holderName\":\"Ravi Kumar\",\"balance\":5000}";
    private static final String DEPOSIT_JSON = "{\"amount\":1500}";

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private AccountService accountService;

    private Account sampleAccount;

    @BeforeEach
    void setUp() {
        sampleAccount = new Account(1L, "ACC1001", "Ravi Kumar", new BigDecimal("5000"));
        when(accountService.getById(1L)).thenReturn(sampleAccount);
        when(accountService.getAllAccounts()).thenReturn(List.of(sampleAccount));
        when(accountService.createAccount(any(Account.class))).thenReturn(sampleAccount);
        when(accountService.deposit(eq(1L), any(BigDecimal.class)))
                .thenReturn(new Account(1L, "ACC1001", "Ravi Kumar", new BigDecimal("6500")));
    }

    // ---------- 1. AUTHENTICATION ----------

    @Test
    @DisplayName("No credentials -> 401 Unauthorized")
    void unauthenticatedRequest_returns401() throws Exception {
        mockMvc.perform(get("/api/accounts/1"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("Wrong password -> 401 Unauthorized")
    void wrongPassword_returns401() throws Exception {
        mockMvc.perform(get("/api/accounts/1").with(httpBasic("customer", "wrong-password")))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("Valid HTTP Basic credentials -> 200 OK")
    void validCredentials_returns200() throws Exception {
        mockMvc.perform(get("/api/accounts/1").with(httpBasic("customer", "customer123")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accountNumber").value("ACC1001"));
    }

    // ---------- 2. AUTHORIZATION ----------

    @Test
    @WithMockUser(username = "manager", roles = "MANAGER")
    @DisplayName("MANAGER can list all accounts -> 200 OK")
    void manager_canListAllAccounts() throws Exception {
        mockMvc.perform(get("/api/accounts"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].holderName").value("Ravi Kumar"));
    }

    @Test
    @WithMockUser(username = "customer", roles = "CUSTOMER")
    @DisplayName("CUSTOMER can deposit with a CSRF token -> 200 OK")
    void customer_canDeposit_withCsrf() throws Exception {
        mockMvc.perform(post("/api/accounts/1/deposit")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(DEPOSIT_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.balance").value(6500));
    }

    // ---------- 3. ACCESS DENIAL ----------

    @Test
    @WithMockUser(username = "customer", roles = "CUSTOMER")
    @DisplayName("CUSTOMER cannot list all accounts -> 403 Forbidden")
    void customer_cannotListAllAccounts() throws Exception {
        mockMvc.perform(get("/api/accounts"))
                .andExpect(status().isForbidden());
        verify(accountService, never()).getAllAccounts();
    }

    @Test
    @WithMockUser(username = "customer", roles = "CUSTOMER")
    @DisplayName("CUSTOMER cannot create an account (even with CSRF) -> 403 Forbidden")
    void customer_cannotCreateAccount() throws Exception {
        mockMvc.perform(post("/api/accounts")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(NEW_ACCOUNT_JSON))
                .andExpect(status().isForbidden());
        verify(accountService, never()).createAccount(any(Account.class));
    }

    @Test
    @WithMockUser(username = "customer", roles = "CUSTOMER")
    @DisplayName("CUSTOMER cannot delete an account (even with CSRF) -> 403 Forbidden")
    void customer_cannotDeleteAccount() throws Exception {
        mockMvc.perform(delete("/api/accounts/1").with(csrf()))
                .andExpect(status().isForbidden());
        verify(accountService, never()).deleteAccount(anyLong());
    }

    // ---------- 4. CSRF PROTECTION ----------

    @Test
    @WithMockUser(username = "manager", roles = "MANAGER")
    @DisplayName("POST without CSRF token -> 403 Forbidden")
    void post_withoutCsrf_returns403() throws Exception {
        mockMvc.perform(post("/api/accounts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(NEW_ACCOUNT_JSON))
                .andExpect(status().isForbidden());
        verify(accountService, never()).createAccount(any(Account.class));
    }

    @Test
    @WithMockUser(username = "manager", roles = "MANAGER")
    @DisplayName("POST with valid CSRF token -> 201 Created")
    void post_withCsrf_returns201() throws Exception {
        mockMvc.perform(post("/api/accounts")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(NEW_ACCOUNT_JSON))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.accountNumber").value("ACC1001"));
    }

    @Test
    @WithMockUser(username = "manager", roles = "MANAGER")
    @DisplayName("POST with invalid CSRF token -> 403 Forbidden")
    void post_withInvalidCsrf_returns403() throws Exception {
        mockMvc.perform(post("/api/accounts")
                        .with(csrf().useInvalidToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(NEW_ACCOUNT_JSON))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "manager", roles = "MANAGER")
    @DisplayName("MANAGER can delete with CSRF token -> 204 No Content")
    void manager_canDelete_withCsrf() throws Exception {
        mockMvc.perform(delete("/api/accounts/1").with(csrf()))
                .andExpect(status().isNoContent());
        verify(accountService).deleteAccount(1L);
    }
}
