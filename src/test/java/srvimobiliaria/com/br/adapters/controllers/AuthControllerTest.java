package srvimobiliaria.com.br.adapters.controllers;

import srvimobiliaria.com.br.application.exceptions.InvalidCredentialsException;
import srvimobiliaria.com.br.application.exceptions.enums.ErrorMessagesEnum;
import srvimobiliaria.com.br.application.interfaces.AuthUseCase;
import srvimobiliaria.com.br.adapters.controllers.dto.request.AuthRequest;
import srvimobiliaria.com.br.adapters.controllers.dto.response.AuthResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static srvimobiliaria.com.br.Fixtures.AuthFixture.EMAIL;
import static srvimobiliaria.com.br.Fixtures.AuthFixture.PASSWORD;
import static srvimobiliaria.com.br.Fixtures.AuthFixture.buildRequest;
import static srvimobiliaria.com.br.Fixtures.AuthFixture.buildResponse;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class AuthControllerTest {

    private static final String LOGIN_URL = "/auth/login";

    @Mock
    private AuthUseCase authUseCase;

    @InjectMocks
    private AuthController authController;

    @Nested
    @DisplayName("login - chamada direta")
    class LoginDirect {

        @Test
        @DisplayName("deve retornar 200 com a resposta de autenticação no corpo")
        void shouldReturnOkWithBody() {
            AuthRequest request = buildRequest();
            AuthResponse expected = buildResponse();
            when(authUseCase.authenticate(request)).thenReturn(expected);

            ResponseEntity<AuthResponse> response = authController.login(request);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
            assertThat(response.getBody()).isSameAs(expected);
        }

        @Test
        @DisplayName("deve repassar a requisição recebida para o caso de uso")
        void shouldDelegateRequestToUseCase() {
            AuthRequest request = buildRequest();
            when(authUseCase.authenticate(any())).thenReturn(buildResponse());

            authController.login(request);

            ArgumentCaptor<AuthRequest> captor = ArgumentCaptor.forClass(AuthRequest.class);
            verify(authUseCase).authenticate(captor.capture());
            assertThat(captor.getValue()).isSameAs(request);
        }

        @Test
        @DisplayName("deve propagar a exceção lançada pelo caso de uso")
        void shouldPropagateUseCaseException() {
            AuthRequest request = buildRequest();
            when(authUseCase.authenticate(request)).thenThrow(new InvalidCredentialsException());

            assertThatThrownBy(() -> authController.login(request))
                    .isInstanceOf(InvalidCredentialsException.class)
                    .hasMessage(ErrorMessagesEnum.MSE004.getMessage());
        }
    }

    @Nested
    @DisplayName("POST /auth/login - contrato HTTP")
    class LoginHttp {

        private MockMvc mockMvc;

        @BeforeEach
        void setUp() {
            mockMvc = MockMvcBuilders.standaloneSetup(authController)
                    .setControllerAdvice(new GlobalExeptionHandler())
                    .build();
        }

        private String json(String email, String password) {
            return """
                    {"email": %s, "password": %s}
                    """.formatted(quote(email), quote(password));
        }

        private String quote(String value) {
            return value == null ? "null" : "\"" + value + "\"";
        }

        @Test
        @DisplayName("deve retornar 200 quando as credenciais forem válidas")
        void shouldReturnOk() throws Exception {
            when(authUseCase.authenticate(any(AuthRequest.class))).thenReturn(buildResponse());

            mockMvc.perform(post(LOGIN_URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(json(EMAIL, PASSWORD)))
                    .andExpect(status().isOk());

            ArgumentCaptor<AuthRequest> captor = ArgumentCaptor.forClass(AuthRequest.class);
            verify(authUseCase).authenticate(captor.capture());
            assertThat(captor.getValue().getEmail()).isEqualTo(EMAIL);
            assertThat(captor.getValue().getPassword()).isEqualTo(PASSWORD);
        }

        @Test
        @DisplayName("deve retornar 400 quando o e-mail estiver em branco")
        void shouldReturnBadRequestWhenEmailIsBlank() throws Exception {
            mockMvc.perform(post(LOGIN_URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(json("", PASSWORD)))
                    .andExpect(status().isBadRequest());

            verifyNoInteractions(authUseCase);
        }

        @Test
        @DisplayName("deve retornar 400 quando o e-mail for nulo")
        void shouldReturnBadRequestWhenEmailIsNull() throws Exception {
            mockMvc.perform(post(LOGIN_URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(json(null, PASSWORD)))
                    .andExpect(status().isBadRequest());

            verifyNoInteractions(authUseCase);
        }

        @Test
        @DisplayName("deve retornar 400 quando o e-mail for inválido")
        void shouldReturnBadRequestWhenEmailIsInvalid() throws Exception {
            mockMvc.perform(post(LOGIN_URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(json("email-invalido", PASSWORD)))
                    .andExpect(status().isBadRequest());

            verifyNoInteractions(authUseCase);
        }

        @Test
        @DisplayName("deve retornar 400 quando a senha estiver em branco")
        void shouldReturnBadRequestWhenPasswordIsBlank() throws Exception {
            mockMvc.perform(post(LOGIN_URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(json(EMAIL, "  ")))
                    .andExpect(status().isBadRequest());

            verifyNoInteractions(authUseCase);
        }

        @Test
        @DisplayName("deve retornar 400 quando o corpo estiver ausente")
        void shouldReturnBadRequestWhenBodyIsMissing() throws Exception {
            mockMvc.perform(post(LOGIN_URL)
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isBadRequest());

            verify(authUseCase, never()).authenticate(any());
        }

        @Test
        @DisplayName("deve retornar 401 quando as credenciais forem inválidas")
        void shouldReturnUnauthorizedWhenCredentialsAreInvalid() throws Exception {
            when(authUseCase.authenticate(any(AuthRequest.class)))
                    .thenThrow(new InvalidCredentialsException());

            mockMvc.perform(post(LOGIN_URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(json(EMAIL, PASSWORD)))
                    .andExpect(status().isUnauthorized())
                    .andExpect(jsonPath("$.status").value(HttpStatus.UNAUTHORIZED.value()))
                    .andExpect(jsonPath("$.error.code").value(ErrorMessagesEnum.MSE004.getCode()))
                    .andExpect(jsonPath("$.error.message").value(ErrorMessagesEnum.MSE004.getMessage()));
        }
    }
}
