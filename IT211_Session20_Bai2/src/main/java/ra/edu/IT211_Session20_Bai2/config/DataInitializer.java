package ra.edu.IT211_Session20_Bai2.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;
import ra.edu.IT211_Session20_Bai2.entity.Account;
import ra.edu.IT211_Session20_Bai2.entity.Artwork;
import ra.edu.IT211_Session20_Bai2.entity.Role;
import ra.edu.IT211_Session20_Bai2.repository.AccountRepository;
import ra.edu.IT211_Session20_Bai2.repository.ArtworkRepository;
import ra.edu.IT211_Session20_Bai2.repository.RoleRepository;

import java.util.List;

@Configuration
public class DataInitializer {
    @Bean
    CommandLineRunner init(RoleRepository roleRepository,
                           AccountRepository accountRepository,
                           ArtworkRepository artworkRepository,
                           PasswordEncoder passwordEncoder) {
        return args -> {
            Role adminRole = roleRepository.findByRoleName("ROLE_ADMIN").orElseGet(() -> {
                Role role = new Role();
                role.setRoleName("ROLE_ADMIN");
                return roleRepository.save(role);
            });

            Role artistRole = roleRepository.findByRoleName("ROLE_ARTIST").orElseGet(() -> {
                Role role = new Role();
                role.setRoleName("ROLE_ARTIST");
                return roleRepository.save(role);
            });

            Account admin = accountRepository.findByUsername("admin").orElseGet(() -> {
                Account account = new Account();
                account.setUsername("admin");
                account.setPassword(passwordEncoder.encode("123456"));
                account.setActive(true);
                account.getRoles().add(adminRole);
                return accountRepository.save(account);
            });

            Account artist = accountRepository.findByUsername("artist").orElseGet(() -> {
                Account account = new Account();
                account.setUsername("artist");
                account.setPassword(passwordEncoder.encode("123456"));
                account.setActive(true);
                account.getRoles().add(artistRole);
                return accountRepository.save(account);
            });

            if (artworkRepository.count() == 0) {
                Artwork a1 = new Artwork();
                a1.setTitle("Sunrise");
                a1.setDescription("Public artwork");
                a1.setPublished(true);
                a1.setOwner(artist);

                Artwork a2 = new Artwork();
                a2.setTitle("Hidden Sketch");
                a2.setDescription("Private artist draft");
                a2.setPublished(false);
                a2.setOwner(artist);

                Artwork a3 = new Artwork();
                a3.setTitle("Curator Special");
                a3.setDescription("Admin private piece");
                a3.setPublished(false);
                a3.setOwner(admin);

                artworkRepository.saveAll(List.of(a1, a2, a3));
            }
        };
    }
}
