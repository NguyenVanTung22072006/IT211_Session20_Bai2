package ra.edu.IT211_Session20_Bai2.repository;

import ra.edu.IT211_Session20_Bai2.entity.Account;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AccountRepository extends JpaRepository<Account, Long> {
    Optional<Account> findByUsername(String username);
}
