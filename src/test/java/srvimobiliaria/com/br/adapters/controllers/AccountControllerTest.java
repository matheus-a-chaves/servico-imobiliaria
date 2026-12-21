package srvimobiliaria.com.br.adapters.controllers;

import srvimobiliaria.com.br.application.exceptions.CreateAccountException;
import srvimobiliaria.com.br.application.exceptions.EmailAlreadyRegisteredException;
import srvimobiliaria.com.br.application.exceptions.enums.ErrorMessagesEnum;
import srvimobiliaria.com.br.application.interfaces.AccountUseCase;
import srvimobiliaria.com.br.adapters.controllers.dto.request.AccountRequest;
import srvimobiliaria.com.br.adapters.controllers.dto.response.AccountResponse;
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

import java.util.Date;

import static srvimobiliaria.com.br.Fixtures.AccountFixture.AVATAR;
import static srvimobiliaria.com.br.Fixtures.AccountFixture.EMAIL;
import static srvimobiliaria.com.br.Fixtures.AccountFixture.PASSWORD;
import static srvimobiliaria.com.br.Fixtures.AccountFixture.TERMS_ACCEPTED_IN_MILLIS;
import static srvimobiliaria.com.br.Fixtures.AccountFixture.buildRequest;
import static srvimobiliaria.com.br.Fixtures.AccountFixture.buildResponse;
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
class AccountControllerTest {

    private static final String CREATE_URL = "/accounts/create";

    @Mock
    private AccountUseCase accountUseCase;

    @InjectMocks
    private AccountController accountController;

    @Nested
    @DisplayName("create - chamada direta")
    class CreateDirect {

        @Test
        @DisplayName("deve retornar 201 com a conta criada no corpo")
        void shouldReturnCreatedWithBody() {
            AccountRequest request = buildRequest();
            AccountResponse expected = buildResponse();
            when(accountUseCase.createAccount(request)).thenReturn(expected);

            ResponseEntity<AccountResponse> response = accountController.create(request);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
            assertThat(response.getBody()).isSameAs(expected);
        }

        @Test
        @DisplayName("deve repassar a requisição recebida para o caso de uso")
        void shouldDelegateRequestToUseCase() {
            AccountRequest request = buildRequest();
            when(accountUseCase.createAccount(any())).thenReturn(buildResponse());

            accountController.create(request);

            ArgumentCaptor<AccountRequest> captor = ArgumentCaptor.forClass(AccountRequest.class);
            verify(accountUseCase).createAccount(captor.capture());
            assertThat(captor.getValue()).isSameAs(request);
        }

        @Test
        @DisplayName("deve propagar a exceção lançada pelo caso de uso")
        void shouldPropagateUseCaseException() {
            AccountRequest request = buildRequest();
            when(accountUseCase.createAccount(request)).thenThrow(new EmailAlreadyRegisteredException());

            assertThatThrownBy(() -> accountController.create(request))
                    .isInstanceOf(EmailAlreadyRegisteredException.class)
                    .hasMessage(ErrorMessagesEnum.MSE001.getMessage());
        }
    }

    @Nested
    @DisplayName("POST /accounts/create - contrato HTTP")
    class CreateHttp {

        private MockMvc mockMvc;

        @BeforeEach
        void setUp() {
            mockMvc = MockMvcBuilders.standaloneSetup(accountController)
                    .setControllerAdvice(new GlobalExeptionHandler())
                    .build();
        }

        private String json(String email, String password, String avatar, Long termsAcceptedIn) {
            return """
                    {"email": %s, "password": %s, "avatar": %s, "termsAcceptedIn": %s}
                    """.formatted(quote(email), quote(password), quote(avatar), termsAcceptedIn);
        }

        private String quote(String value) {
            return value == null ? "null" : "\"" + value + "\"";
        }

        @Test
        @DisplayName("deve retornar 201 e o corpo da conta criada")
        void shouldReturnCreated() throws Exception {
            AccountResponse expected = buildResponse();
            when(accountUseCase.createAccount(any(AccountRequest.class))).thenReturn(expected);

            mockMvc.perform(post(CREATE_URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(json(EMAIL, PASSWORD, AVATAR, TERMS_ACCEPTED_IN_MILLIS)))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.uuid").value(expected.getUuid().toString()))
                    .andExpect(jsonPath("$.email").value(EMAIL))
                    .andExpect(jsonPath("$.avatar").value(AVATAR));

            ArgumentCaptor<AccountRequest> captor = ArgumentCaptor.forClass(AccountRequest.class);
            verify(accountUseCase).createAccount(captor.capture());
            assertThat(captor.getValue().getEmail()).isEqualTo(EMAIL);
            assertThat(captor.getValue().getPassword()).isEqualTo(PASSWORD);
            assertThat(captor.getValue().getAvatar()).isEqualTo(AVATAR);
            assertThat(captor.getValue().getTermsAcceptedIn()).isEqualTo(new Date(TERMS_ACCEPTED_IN_MILLIS));
        }

        @Test
        @DisplayName("deve aceitar requisição sem avatar")
        void shouldAcceptRequestWithoutAvatar() throws Exception {
            when(accountUseCase.createAccount(any(AccountRequest.class))).thenReturn(buildResponse());

            mockMvc.perform(post(CREATE_URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(json(EMAIL, PASSWORD, null, TERMS_ACCEPTED_IN_MILLIS)))
                    .andExpect(status().isCreated());
        }

        @Test
        @DisplayName("deve retornar 400 quando o e-mail estiver em branco")
        void shouldReturnBadRequestWhenEmailIsBlank() throws Exception {
            mockMvc.perform(post(CREATE_URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(json("", PASSWORD, AVATAR, TERMS_ACCEPTED_IN_MILLIS)))
                    .andExpect(status().isBadRequest());

            verifyNoInteractions(accountUseCase);
        }

        @Test
        @DisplayName("deve retornar 400 quando o e-mail for inválido")
        void shouldReturnBadRequestWhenEmailIsInvalid() throws Exception {
            mockMvc.perform(post(CREATE_URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(json("email-invalido", PASSWORD, AVATAR, TERMS_ACCEPTED_IN_MILLIS)))
                    .andExpect(status().isBadRequest());

            verifyNoInteractions(accountUseCase);
        }

        @Test
        @DisplayName("deve retornar 400 quando a senha estiver em branco")
        void shouldReturnBadRequestWhenPasswordIsBlank() throws Exception {
            mockMvc.perform(post(CREATE_URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(json(EMAIL, "  ", AVATAR, TERMS_ACCEPTED_IN_MILLIS)))
                    .andExpect(status().isBadRequest());

            verifyNoInteractions(accountUseCase);
        }

        @Test
        @DisplayName("deve retornar 400 quando os termos não forem aceitos")
        void shouldReturnBadRequestWhenTermsNotAccepted() throws Exception {
            mockMvc.perform(post(CREATE_URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(json(EMAIL, PASSWORD, AVATAR, null)))
                    .andExpect(status().isBadRequest());

            verifyNoInteractions(accountUseCase);
        }

        @Test
        @DisplayName("deve retornar 400 quando o corpo estiver ausente")
        void shouldReturnBadRequestWhenBodyIsMissing() throws Exception {
            mockMvc.perform(post(CREATE_URL)
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isBadRequest());

            verify(accountUseCase, never()).createAccount(any());
        }

        @Test
        @DisplayName("deve retornar 409 quando o e-mail já estiver cadastrado")
        void shouldReturnConflictWhenEmailAlreadyRegistered() throws Exception {
            when(accountUseCase.createAccount(any(AccountRequest.class)))
                    .thenThrow(new EmailAlreadyRegisteredException());

            mockMvc.perform(post(CREATE_URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(json(EMAIL, PASSWORD, AVATAR, TERMS_ACCEPTED_IN_MILLIS)))
                    .andExpect(status().isConflict())
                    .andExpect(jsonPath("$.status").value(HttpStatus.CONFLICT.value()))
                    .andExpect(jsonPath("$.error.code").value(ErrorMessagesEnum.MSE001.getCode()))
                    .andExpect(jsonPath("$.error.message").value(ErrorMessagesEnum.MSE001.getMessage()));
        }

        @Test
        @DisplayName("deve retornar 500 quando ocorrer erro ao criar a conta")
        void shouldReturnInternalServerErrorWhenCreateFails() throws Exception {
            when(accountUseCase.createAccount(any(AccountRequest.class)))
                    .thenThrow(new CreateAccountException(ErrorMessagesEnum.MSE002.getMessage()));

            mockMvc.perform(post(CREATE_URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(json(EMAIL, PASSWORD, AVATAR, TERMS_ACCEPTED_IN_MILLIS)))
                    .andExpect(status().isInternalServerError())
                    .andExpect(jsonPath("$.status").value(HttpStatus.INTERNAL_SERVER_ERROR.value()))
                    .andExpect(jsonPath("$.error.code").value(ErrorMessagesEnum.MSE002.getCode()))
                    .andExpect(jsonPath("$.error.message").value(ErrorMessagesEnum.MSE002.getMessage()));
        }
    }
}
