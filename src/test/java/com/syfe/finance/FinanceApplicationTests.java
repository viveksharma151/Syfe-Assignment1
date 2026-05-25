package com.syfe.finance;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.syfe.finance.dto.*;
import com.syfe.finance.entity.User;
import com.syfe.finance.enums.TransactionType;
import com.syfe.finance.repository.GoalRepository;
import com.syfe.finance.repository.TransactionRepository;
import com.syfe.finance.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
public class FinanceApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private TransactionRepository transactionRepository;

    @Autowired
    private GoalRepository goalRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        goalRepository.deleteAll();
        transactionRepository.deleteAll();
        userRepository.deleteAll();
    }

    @Test
    void testFullWorkflow() throws Exception {
        // 1. Register User
        RegisterRequest registerReq = new RegisterRequest("testuser", "test@example.com", "password123");
        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(registerReq)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.token", notNullValue()))
                .andExpect(jsonPath("$.username", is("testuser")));

        // Try registering again with same username -> expect error
        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(registerReq)))
                .andExpect(status().isBadRequest());

        // 2. Login User
        LoginRequest loginReq = new LoginRequest("testuser", "password123");
        MvcResult loginResult = mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(loginReq)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token", notNullValue()))
                .andReturn();

        String responseString = loginResult.getResponse().getContentAsString();
        AuthResponse authResponse = objectMapper.readValue(responseString, AuthResponse.class);
        String token = "Bearer " + authResponse.token();

        // 3. Transactions CRUD
        // Create Income
        TransactionRequest incomeReq = new TransactionRequest(
                new BigDecimal("5000.00"),
                TransactionType.INCOME,
                "Salary",
                "Monthly Salary",
                LocalDate.now()
        );
        MvcResult incomeResult = mockMvc.perform(post("/api/transactions")
                .header("Authorization", token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(incomeReq)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id", notNullValue()))
                .andExpect(jsonPath("$.amount", is(5000.00)))
                .andExpect(jsonPath("$.type", is("INCOME")))
                .andReturn();

        // Create Expense
        TransactionRequest expenseReq = new TransactionRequest(
                new BigDecimal("1500.00"),
                TransactionType.EXPENSE,
                "Rent",
                "Monthly Rent",
                LocalDate.now()
        );
        mockMvc.perform(post("/api/transactions")
                .header("Authorization", token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(expenseReq)))
                .andExpect(status().isCreated());

        // Create another Expense
        TransactionRequest expenseReq2 = new TransactionRequest(
                new BigDecimal("200.00"),
                TransactionType.EXPENSE,
                "Food",
                "Groceries",
                LocalDate.now()
        );
        mockMvc.perform(post("/api/transactions")
                .header("Authorization", token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(expenseReq2)))
                .andExpect(status().isCreated());

        // List Transactions (Filtered by INCOME)
        mockMvc.perform(get("/api/transactions")
                .header("Authorization", token)
                .param("type", "INCOME"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].category", is("Salary")));

        // List Transactions (Filtered by Category Rent)
        mockMvc.perform(get("/api/transactions")
                .header("Authorization", token)
                .param("category", "Rent"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].amount", is(1500.00)));

        // 4. Savings Goals CRUD
        GoalRequest goalReq = new GoalRequest(
                "New Car",
                new BigDecimal("20000.00"),
                new BigDecimal("1000.00"),
                LocalDate.now().plusMonths(6)
        );
        MvcResult goalResult = mockMvc.perform(post("/api/goals")
                .header("Authorization", token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(goalReq)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id", notNullValue()))
                .andExpect(jsonPath("$.name", is("New Car")))
                .andReturn();

        String goalResponseStr = goalResult.getResponse().getContentAsString();
        GoalResponse goalResponse = objectMapper.readValue(goalResponseStr, GoalResponse.class);
        Long goalId = goalResponse.id();

        // Get savings goal by ID
        mockMvc.perform(get("/api/goals/" + goalId)
                .header("Authorization", token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name", is("New Car")));

        // Update savings goal
        GoalRequest goalUpdateReq = new GoalRequest(
                "New Car Updated",
                new BigDecimal("25000.00"),
                new BigDecimal("1500.00"),
                LocalDate.now().plusMonths(12)
        );
        mockMvc.perform(put("/api/goals/" + goalId)
                .header("Authorization", token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(goalUpdateReq)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name", is("New Car Updated")))
                .andExpect(jsonPath("$.targetAmount", is(25000.00)));

        // 5. Reports verification
        String currentMonthStr = LocalDate.now().toString().substring(0, 7);

        // Monthly Summary
        mockMvc.perform(get("/api/reports/monthly-summary")
                .header("Authorization", token)
                .param("month", currentMonthStr))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.month", is(currentMonthStr)))
                .andExpect(jsonPath("$.totalIncome", is(5000.00)))
                .andExpect(jsonPath("$.totalExpense", is(1700.00))) // 1500 + 200
                .andExpect(jsonPath("$.netSavings", is(3300.00)));

        // Category Summary
        mockMvc.perform(get("/api/reports/category-summary")
                .header("Authorization", token)
                .param("month", currentMonthStr))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2))) // Rent and Food
                .andExpect(jsonPath("$[0].category", anyOf(is("Rent"), is("Food"))));
    }
}
