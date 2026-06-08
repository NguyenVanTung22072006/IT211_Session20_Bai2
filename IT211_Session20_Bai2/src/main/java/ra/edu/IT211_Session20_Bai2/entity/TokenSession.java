package ra.edu.IT211_Session20_Bai2.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "token_sessions")
@Getter
@Setter
public class TokenSession {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "refresh_token_value", nullable = false, length = 1000)
    private String refreshTokenValue;

    @Column(name = "is_revoked", nullable = false)
    private Boolean revoked = false;

    @Column(name = "is_expired", nullable = false)
    private Boolean expired = false;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "account_id", nullable = false)
    private Account account;
}
