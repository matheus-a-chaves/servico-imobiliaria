package srvimobiliaria.com.br.adapters.security;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.web.servlet.HandlerExceptionResolver;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
class LoginRateLimitFilterTest {

    @Autowired
    private WebApplicationContext context;

    @Autowired
    @Qualifier("handlerExceptionResolver")
    private HandlerExceptionResolver resolver;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        LoginRateLimitFilter filter = new LoginRateLimitFilter();
        ReflectionTestUtils.setField(filter, "resolver", resolver);
        ReflectionTestUtils.setField(filter, "maxRequests", 1);
        filter.init();

        mockMvc = MockMvcBuilders.webAppContextSetup(context).addFilters(filter).build();
    }

    private static MockHttpServletRequestBuilder login() {
        return post("/auth/login").servletPath("/auth/login").contentType(MediaType.APPLICATION_JSON).content("{}");
    }

    @Test
    @DisplayName("deve responder 429 no padrão da API, com Retry-After, ao passar do limite por IP")
    void shouldReturnTooManyRequestsThroughGlobalHandler() throws Exception {
        mockMvc.perform(login()).andExpect(status().isBadRequest());

        mockMvc.perform(login())
                .andExpect(status().isTooManyRequests())
                .andExpect(header().string(HttpHeaders.RETRY_AFTER, "60"))
                .andExpect(jsonPath("$.status").value(429))
                .andExpect(jsonPath("$.error.code").value("MSE008"));
    }
}
