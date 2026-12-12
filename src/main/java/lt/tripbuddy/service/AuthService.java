package lt.tripbuddy.service;

import lombok.RequiredArgsConstructor;
import lt.tripbuddy.auth.TokenService;
import lt.tripbuddy.model.dto.LoginRequest;
import lt.tripbuddy.model.dto.LoginResponse;
import lt.tripbuddy.model.entity.AppUser;
import lt.tripbuddy.repository.AppUserRepository;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AppUserRepository appUserRepository;
    private final PasswordEncoder passwordEncoder;
    private final TokenService tokenService;

    @Transactional(readOnly = true)
    public LoginResponse login(LoginRequest request) {
        AppUser user = appUserRepository.findByUsername(request.username())
                .filter(found -> passwordEncoder.matches(request.password(), found.getPasswordHash()))
                .orElseThrow(() -> new BadCredentialsException("Neteisingas naudotojo vardas arba slaptažodis"));
        return new LoginResponse(tokenService.issue(user), user.getUsername(), user.getTenant().getName(), user.getRole());
    }
}
