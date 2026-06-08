package ra.edu.IT211_Session20_Bai2.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import ra.edu.IT211_Session20_Bai2.repository.AccountRepository;
import ra.edu.IT211_Session20_Bai2.repository.TokenSessionRepository;

import java.io.IOException;
import java.util.stream.Collectors;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {
    private final JwtService jwtService;
    private final AccountRepository accountRepository;
    private final TokenSessionRepository tokenSessionRepository;

    public JwtAuthenticationFilter(JwtService jwtService,
                                   AccountRepository accountRepository,
                                   TokenSessionRepository tokenSessionRepository) {
        this.jwtService = jwtService;
        this.accountRepository = accountRepository;
        this.tokenSessionRepository = tokenSessionRepository;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        String header = request.getHeader("Authorization");
        if (header != null && header.startsWith("Bearer ")) {
            String token = header.substring(7);
            try {
                String username = jwtService.extractUsername(token);
                Long accountId = jwtService.extractAccountId(token);
                var account = accountRepository.findByUsername(username).orElse(null);
                boolean validSession = account != null && account.getId().equals(accountId)
                        && tokenSessionRepository.findAllByAccount_Id(accountId).stream()
                        .anyMatch(tokenSession -> !tokenSession.getRevoked() && !tokenSession.getExpired());
                if (validSession && SecurityContextHolder.getContext().getAuthentication() == null) {
                    var authorities = jwtService.extractRoles(token).stream()
                            .map(SimpleGrantedAuthority::new)
                            .collect(Collectors.toList());
                    var authentication = new UsernamePasswordAuthenticationToken(username, null, authorities);
                    authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                    SecurityContextHolder.getContext().setAuthentication(authentication);
                }
            } catch (Exception ignored) {
            }
        }
        filterChain.doFilter(request, response);
    }
}
