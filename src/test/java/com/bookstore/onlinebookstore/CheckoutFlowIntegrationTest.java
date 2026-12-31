package com.bookstore.onlinebookstore;

import com.bookstore.onlinebookstore.entity.Book;
import com.bookstore.onlinebookstore.entity.Order;
import com.bookstore.onlinebookstore.entity.User;
import com.bookstore.onlinebookstore.repository.BookRepository;
import com.bookstore.onlinebookstore.repository.OrderRepository;
import com.bookstore.onlinebookstore.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.setup.MockMvcBuilders.webAppContextSetup;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:checkout-flow;MODE=MySQL;DB_CLOSE_DELAY=-1",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.flyway.enabled=false",
        "app.bootstrap.admin-password=IntegrationTestAdmin2026!"
})
class CheckoutFlowIntegrationTest {
    private static final String CUSTOMER = "checkout-customer";
    private static final String OTHER_CUSTOMER = "other-customer";

    @Autowired
    private WebApplicationContext applicationContext;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private BookRepository bookRepository;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = webAppContextSetup(applicationContext)
                .apply(springSecurity())
                .build();

        userRepository.saveAll(List.of(
                testUser(CUSTOMER, "checkout-customer@example.test"),
                testUser(OTHER_CUSTOMER, "other-customer@example.test")));
    }

    @Test
    @Transactional
    void errorEndpointDoesNotRedirectUnauthenticatedRequestsToLogin() throws Exception {
        mockMvc.perform(get("/error?continue"))
                .andExpect(header().doesNotExist("Location"));
    }

    @Test
    @Transactional
    void categoriesIndexListsCategories() throws Exception {
        mockMvc.perform(get("/categories"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Browse Categories")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("/categories/")));
    }

    @Test
    @Transactional
    void checkoutReservesStockCreatesPendingOrderAndRestrictsOrderAccess() throws Exception {
        Book book = bookRepository.findAll().get(0);
        int originalStock = book.getStock();
        BigDecimal price = book.getPrice();
        MockHttpSession session = new MockHttpSession();

        mockMvc.perform(post("/cart/add")
                        .with(user(CUSTOMER).roles("USER"))
                        .with(csrf())
                        .session(session)
                        .param("bookId", book.getId().toString())
                        .param("quantity", "2"))
                .andExpect(status().is3xxRedirection());

        String redirect = mockMvc.perform(post("/checkout/process")
                        .with(user(CUSTOMER).roles("USER"))
                        .with(csrf())
                        .session(session)
                        .param("fullName", "Checkout Customer")
                        .param("address", "12 Test Street")
                        .param("city", "Test City")
                        .param("postalCode", "12345"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("/orders/success?id=*"))
                .andReturn()
                .getResponse()
                .getRedirectedUrl();
        Long orderId = Long.valueOf(redirect.substring(redirect.indexOf('=') + 1));

        mockMvc.perform(get("/orders/success")
                        .with(user(CUSTOMER).roles("USER"))
                        .session(session)
                        .param("id", orderId.toString()))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Demo Order Recorded")));

        mockMvc.perform(get("/orders/success")
                        .with(user(OTHER_CUSTOMER).roles("USER"))
                        .session(session)
                        .param("id", orderId.toString()))
                .andExpect(status().isNotFound());

        Order order = orderRepository.findById(orderId).orElseThrow();
        assertEquals("PENDING", order.getStatus());
        assertEquals(price.multiply(BigDecimal.valueOf(2)), order.getTotalAmount());
        assertEquals(originalStock - 2, bookRepository.findById(book.getId()).orElseThrow().getStock());
    }

    private User testUser(String username, String email) {
        return User.builder()
                .username(username)
                .password(passwordEncoder.encode("IntegrationTestPassword2026!"))
                .email(email)
                .fullName(username)
                .role("ROLE_USER")
                .build();
    }
}
