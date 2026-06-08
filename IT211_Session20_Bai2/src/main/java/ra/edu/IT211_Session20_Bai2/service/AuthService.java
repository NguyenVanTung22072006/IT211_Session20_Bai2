package ra.edu.IT211_Session20_Bai2.service;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Service;
import ra.edu.IT211_Session20_Bai2.dto.AuthResponse;
import ra.edu.IT211_Session20_Bai2.dto.LoginRequest;
import ra.edu.IT211_Session20_Bai2.dto.RefreshRequest;
import ra.edu.IT211_Session20_Bai2.entity.TokenSession;
import ra.edu.IT211_Session20_Bai2.repository.AccountRepository;
import ra.edu.IT211_Session20_Bai2.repository.TokenSessionRepository;
import ra.edu.IT211_Session20_Bai2.security.JwtService;

import java.util.stream.Collectors;

@Service
public class AuthService {
    private final AuthenticationManager authenticationManager;
    private final AccountRepository accountRepository;
    private final TokenSessionRepository tokenSessionRepository;
    private final JwtService jwtService;

    public AuthService(AuthenticationManager authenticationManager, AccountRepository accountRepository, TokenSessionRepository tokenSessionRepository, JwtService jwtService) {
        this.authenticationManager = authenticationManager;
        this.accountRepository = accountRepository;
        this.tokenSessionRepository = tokenSessionRepository;
        this.jwtService = jwtService;
    }

    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword()));
        var account = accountRepository.findByUsername(request.getUsername()).orElseThrow();
        var roles = account.getRoles().stream().map(role -> role.getRoleName()).collect(Collectors.toList());
        String accessToken = jwtService.generateAccessToken(account.getUsername(), account.getId(), roles);
        String refreshToken = jwtService.generateRefreshToken(account.getUsername(), account.getId());
        TokenSession session = new TokenSession();
        session.setAccount(account);
        session.setRefreshTokenValue(refreshToken);
        session.setExpired(false);
        session.setRevoked(false);
        tokenSessionRepository.save(session);
        return new AuthResponse(accessToken, refreshToken);
    }

    public AuthResponse refresh(RefreshRequest request) {
        var claims = jwtService.parseClaims(request.getRefreshToken());
        Long accountId = jwtService.extractAccountId(request.getRefreshToken());
        var session = tokenSessionRepository.findByRefreshTokenValue(request.getRefreshToken())
                .filter(tokenSession -> !tokenSession.getRevoked() && !tokenSession.getExpired())
                .orElseThrow(() -> new IllegalArgumentException("Refresh token invalid"));
        var account = accountRepository.findById(accountId).filter(acc -> acc.getActive()).orElseThrow(() -> new IllegalArgumentException("Account invalid"));
        String accessToken = jwtService.generateAccessToken(account.getUsername(), account.getId(),
                account.getRoles().stream().map(role -> role.getRoleName()).collect(Collectors.toList()));
        return new AuthResponse(accessToken, session.getRefreshTokenValue());
    }

    public void logout(RefreshRequest request) {
        var session = tokenSessionRepository.findByRefreshTokenValue(request.getRefreshToken())
                .orElseThrow(() -> new IllegalArgumentException("Refresh token invalid"));
        var accountId = session.getAccount().getId();
        tokenSessionRepository.findAllByAccount_Id(accountId).stream()
                .peek(tokenSession -> {
                    tokenSession.setRevoked(true);
                    tokenSession.setExpired(true);
                })
                .forEach(tokenSessionRepository::save);
    }
}
