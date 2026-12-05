package com.studentspend;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;
import java.time.ZoneId;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import com.studentspend.entity.Expense;
import com.studentspend.entity.ExpenseCategory;
import com.studentspend.entity.Tuition;
import com.studentspend.entity.User;
import com.studentspend.repository.ExpenseRepository;
import com.studentspend.repository.TuitionRepository;
import com.studentspend.repository.UserRepository;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class MoneyTrackerIntegrationTest {

    private static final String EMAIL = "student@example.com";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ExpenseRepository expenseRepository;

    @Autowired
    private TuitionRepository tuitionRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private User student;
    private Tuition tuition;

    @BeforeEach
    void setUp() {
        expenseRepository.deleteAll();
        tuitionRepository.deleteAll();
        userRepository.deleteAll();

        student = new User();
        student.setFullName("Ayesha Rahman");
        student.setEmail(EMAIL);
        student.setPassword(passwordEncoder.encode("password123"));
        student.setInstitution("University of Dhaka");
        student.setDepartment("Computer Science");
        student.setSemester("5th Semester");
        student.setWeeklyGoal(1000.0);
        student.setMonthlyBudget(8000.0);
        student = userRepository.save(student);

        tuition = new Tuition();
        tuition.setUser(student);
        tuition.setStudentOrBatchName("Class 9 - Rahim");
        tuition.setSubjectOrClass("Mathematics");
        tuition.setDaysPerWeek(3);
        tuition.setMonthlySalary(4000.0);
        tuition.setPaymentDayOfMonth(5);
        tuition.setCompletedClasses(4);
        tuition.setTargetClassesPerMonth(12);
        tuition = tuitionRepository.save(tuition);

        Expense expense = new Expense();
        expense.setUser(student);
        expense.setAmount(250.0);
        expense.setCategory(ExpenseCategory.FOOD);
        expense.setNote("Canteen lunch");
        expense.setExpenseDate(LocalDate.now(ZoneId.of("Asia/Dhaka")));
        expenseRepository.save(expense);
    }

    @Test
    void allAuthenticatedPagesRender() throws Exception {
        mockMvc.perform(get("/dashboard").with(user(EMAIL)))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Today's spending")));

        mockMvc.perform(get("/expenses").with(user(EMAIL)))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Filter your history")));

        mockMvc.perform(get("/expenses/new").with(user(EMAIL)))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Log it while it is fresh")));

        mockMvc.perform(get("/expenses/" + expenseRepository.findAll().get(0).getId() + "/edit").with(user(EMAIL)))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Make it accurate")));

        mockMvc.perform(get("/tuition").with(user(EMAIL)))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Your tuition batches")));

        mockMvc.perform(get("/tuition/new").with(user(EMAIL)))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Who are you teaching?")));

        mockMvc.perform(get("/tuition/" + tuition.getId() + "/edit").with(user(EMAIL)))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Adjust the details")));

        mockMvc.perform(get("/analytics").with(user(EMAIL)))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Where the money went")));

        mockMvc.perform(get("/profile").with(user(EMAIL)))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Keep your profile current")));
    }

    @Test
    void publicPagesRender() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Your taka")));

        mockMvc.perform(get("/login"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Sign in to your money")));

        mockMvc.perform(get("/register"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Start with a clear week")));
    }

    @Test
    void registrationCreatesAccountAndRedirectsToLogin() throws Exception {
        mockMvc.perform(post("/register")
                        .with(csrf())
                        .param("fullName", "New Student")
                        .param("email", "new.student@example.com")
                        .param("password", "password123")
                        .param("confirmPassword", "password123")
                        .param("institution", "BUET")
                        .param("department", "EEE")
                        .param("semester", "3rd Semester"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));

        assertThat(userRepository.findByEmailIgnoreCase("new.student@example.com")).isPresent();
    }

    @Test
    void addingExpenseBeyondWeeklyGoalShowsRedSignal() throws Exception {
        LocalDate today = LocalDate.now(ZoneId.of("Asia/Dhaka"));

        mockMvc.perform(post("/expenses")
                        .with(user(EMAIL))
                        .with(csrf())
                        .param("amount", "900.00")
                        .param("category", "FOOD")
                        .param("note", "Big grocery run")
                        .param("expenseDate", today.toString()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/dashboard"));

        mockMvc.perform(get("/dashboard").with(user(EMAIL)))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Weekly budget crossed")))
                .andExpect(content().string(containsString("Red signal")));
    }

    @Test
    void quickAddSplitsMultipleCategoriesIntoSeparateExpenses() throws Exception {
        LocalDate today = LocalDate.now(ZoneId.of("Asia/Dhaka"));

        mockMvc.perform(post("/expenses/quick")
                        .with(user(EMAIL))
                        .with(csrf())
                        .param("categories", "CHA_SNACKS")
                        .param("categories", "STUDY_PRINT")
                        .param("mode", "split")
                        .param("categoryAmounts[CHA_SNACKS]", "30.00")
                        .param("categoryAmounts[STUDY_PRINT]", "70.00")
                        .param("note", "Tea and photocopy")
                        .param("expenseDate", today.toString()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/dashboard"));

        assertThat(expenseRepository.findAll()).hasSize(3);
        assertThat(expenseRepository.findAll())
                .filteredOn(expense -> expense.getCategory() == ExpenseCategory.CHA_SNACKS)
                .singleElement()
                .satisfies(expense -> {
                    assertThat(expense.getAmount()).isEqualTo(30.0);
                    assertThat(expense.getNote()).isEqualTo("Tea and photocopy");
                });
        assertThat(expenseRepository.findAll())
                .filteredOn(expense -> expense.getCategory() == ExpenseCategory.STUDY_PRINT)
                .singleElement()
                .satisfies(expense -> assertThat(expense.getAmount()).isEqualTo(70.0));
    }

    @Test
    void quickAddWithSingleCategoryUsesMainAmount() throws Exception {
        LocalDate today = LocalDate.now(ZoneId.of("Asia/Dhaka"));

        mockMvc.perform(post("/expenses/quick")
                        .with(user(EMAIL))
                        .with(csrf())
                        .param("categories", "CHA_SNACKS")
                        .param("amount", "25.00")
                        .param("note", "Evening tea")
                        .param("expenseDate", today.toString()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/dashboard"));

        assertThat(expenseRepository.findAll())
                .filteredOn(expense -> expense.getCategory() == ExpenseCategory.CHA_SNACKS)
                .singleElement()
                .satisfies(expense -> assertThat(expense.getAmount()).isEqualTo(25.0));
    }

    @Test
    void quickAddRejectsMissingSplitAmounts() throws Exception {
        LocalDate today = LocalDate.now(ZoneId.of("Asia/Dhaka"));

        mockMvc.perform(post("/expenses/quick")
                        .with(user(EMAIL))
                        .with(csrf())
                        .param("categories", "CHA_SNACKS")
                        .param("categories", "STUDY_PRINT")
                        .param("mode", "split")
                        .param("categoryAmounts[CHA_SNACKS]", "30.00")
                        .param("expenseDate", today.toString()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/dashboard"));

        assertThat(expenseRepository.findAll()).hasSize(1);
    }

    @Test
    void quickAddCombinedMulticategoryCreatesSingleTaggedExpense() throws Exception {
        LocalDate today = LocalDate.now(ZoneId.of("Asia/Dhaka"));

        mockMvc.perform(post("/expenses/quick")
                        .with(user(EMAIL))
                        .with(csrf())
                        .param("categories", "CHA_SNACKS")
                        .param("categories", "STUDY_PRINT")
                        .param("amount", "100.00")
                        .param("note", "Combined tea run")
                        .param("expenseDate", today.toString()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/dashboard"));

        assertThat(expenseRepository.findAll()).hasSize(2);
        Expense combined = expenseRepository.findAll().stream()
                .filter(expense -> "Combined tea run".equals(expense.getNote()))
                .findFirst()
                .orElseThrow();
        assertThat(combined.getAmount()).isEqualTo(100.0);
        assertThat(combined.getCategoryTags())
                .containsExactly(ExpenseCategory.CHA_SNACKS, ExpenseCategory.STUDY_PRINT);

        mockMvc.perform(get("/expenses").param("category", "CHA_SNACKS").with(user(EMAIL)))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Combined tea run")));

        mockMvc.perform(get("/expenses").param("category", "STUDY_PRINT").with(user(EMAIL)))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Combined tea run")));
    }

    @Test
    void tuitionActionsWork() throws Exception {
        mockMvc.perform(post("/tuition/" + tuition.getId() + "/add-class").with(user(EMAIL)).with(csrf()))
                .andExpect(redirectedUrl("/tuition"));

        assertThat(tuitionRepository.findById(tuition.getId()).orElseThrow().getCompletedClasses())
                .isEqualTo(5);

        mockMvc.perform(post("/tuition/" + tuition.getId() + "/toggle-paid").with(user(EMAIL)).with(csrf()))
                .andExpect(redirectedUrl("/tuition"));

        assertThat(tuitionRepository.findById(tuition.getId()).orElseThrow().isPaidThisMonth()).isTrue();

        mockMvc.perform(post("/tuition/" + tuition.getId() + "/reset-classes").with(user(EMAIL)).with(csrf()))
                .andExpect(redirectedUrl("/tuition"));

        assertThat(tuitionRepository.findById(tuition.getId()).orElseThrow().getCompletedClasses())
                .isZero();
    }

    @Test
    void invalidExpenseFormRendersValidationMessage() throws Exception {
        mockMvc.perform(post("/expenses")
                        .with(user(EMAIL))
                        .with(csrf())
                        .param("amount", "")
                        .param("category", "")
                        .param("expenseDate", ""))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Enter an amount")))
                .andExpect(content().string(containsString("Choose a category")));
    }

    @Test
    void profileUpdatePersistsGoals() throws Exception {
        mockMvc.perform(post("/profile")
                        .with(user(EMAIL))
                        .with(csrf())
                        .param("fullName", "Ayesha R.")
                        .param("institution", "University of Dhaka")
                        .param("department", "CSE")
                        .param("semester", "6th Semester")
                        .param("weeklyGoal", "1500")
                        .param("monthlyBudget", "9000"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/profile"));

        User updated = userRepository.findById(student.getId()).orElseThrow();
        assertThat(updated.getFullName()).isEqualTo("Ayesha R.");
        assertThat(updated.getWeeklyGoal()).isEqualTo(1500.0);
        assertThat(updated.getMonthlyBudget()).isEqualTo(9000.0);
    }
}
