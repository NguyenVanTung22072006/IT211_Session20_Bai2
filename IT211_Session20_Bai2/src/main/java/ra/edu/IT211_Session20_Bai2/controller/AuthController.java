package ra.edu.IT211_Session20_Bai2.controller;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ra.edu.IT211_Session20_Bai2.dto.ApiResponse;
import ra.edu.IT211_Session20_Bai2.dto.AuthResponse;
import ra.edu.IT211_Session20_Bai2.dto.LoginRequest;
import ra.edu.IT211_Session20_Bai2.dto.RefreshRequest;
import ra.edu.IT211_Session20_Bai2.service.AuthService;

@RestController
@RequestMapping("/api/gallery/auth")
public class AuthController {
    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthResponse>> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(new ApiResponse<>("Login success", authService.login(request)));
    }

    @PostMapping("/refresh")
    public ResponseEntity<ApiResponse<AuthResponse>> refresh(@Valid @RequestBody RefreshRequest request) {
        return ResponseEntity.ok(new ApiResponse<>("Refresh success", authService.refresh(request)));
    }

    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<Void>> logout(@Valid @RequestBody RefreshRequest request) {
        authService.logout(request);
        return ResponseEntity.ok(new ApiResponse<>("Logout success", null));
    }
}
