package srvimobiliaria.com.br.application.usecases;

import srvimobiliaria.com.br.application.exceptions.InvalidCredentialsException;
import srvimobiliaria.com.br.application.interfaces.AuthUseCase;
import srvimobiliaria.com.br.domain.dto.Account;
import srvimobiliaria.com.br.adapters.controllers.dto.request.AuthRequest;
import srvimobiliaria.com.br.adapters.controllers.dto.response.AuthResponse;
import srvimobiliaria.com.br.domain.interfaces.repositories.AccountRepository;
import srvimobiliaria.com.br.domain.interfaces.security.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthUseCaseImpl implements AuthUseCase {

    private final PasswordEncoder passwordEncoder;
    private final AccountRepository accountRepository;

    public AuthUseCaseImpl(
            PasswordEncoder passwordEncoder,
            AccountRepository accountRepository
    ) {
        this.passwordEncoder = passwordEncoder;
        this.accountRepository = accountRepository;
    }

    @Override
    public AuthResponse authenticate(AuthRequest authRequest) {
        if (authRequest == null) {
            throw new InvalidCredentialsException();
        }

        Account account = accountRepository.findByEmail(authRequest.getEmail());

        if (account == null || isLoginValid(authRequest, account)) {
            throw new InvalidCredentialsException();
        }

        // Quando JWT/sessão for adicionado, o token deve compor esta resposta.
        return new AuthResponse();
    }

    private boolean isLoginValid(AuthRequest authRequest, Account account) {
        return !passwordEncoder.matches(authRequest.getPassword(), account.getPassword());
    }
}
