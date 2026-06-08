package ra.edu.IT211_Session20_Bai2.service;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import ra.edu.IT211_Session20_Bai2.dto.ArtworkDTO;
import ra.edu.IT211_Session20_Bai2.entity.Artwork;
import ra.edu.IT211_Session20_Bai2.repository.AccountRepository;
import ra.edu.IT211_Session20_Bai2.repository.ArtworkRepository;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ArtworkService {
    private final ArtworkRepository artworkRepository;
    private final AccountRepository accountRepository;

    public ArtworkService(ArtworkRepository artworkRepository, AccountRepository accountRepository) {
        this.artworkRepository = artworkRepository;
        this.accountRepository = accountRepository;
    }

    public List<ArtworkDTO> findVisibleArtworks() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        var account = accountRepository.findByUsername(username).orElseThrow();
        boolean isAdmin = account.getRoles().stream().anyMatch(role -> "ROLE_ADMIN".equals(role.getRoleName()));
        boolean isArtist = account.getRoles().stream().anyMatch(role -> "ROLE_ARTIST".equals(role.getRoleName()));
        return artworkRepository.findAll().stream()
                .filter(artwork -> isAdmin || artwork.getPublished() || (isArtist && artwork.getOwner().getId().equals(account.getId())))
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    private ArtworkDTO toDto(Artwork artwork) {
        return new ArtworkDTO(
                artwork.getId(),
                artwork.getTitle(),
                artwork.getDescription(),
                artwork.getPublished(),
                artwork.getOwner().getId(),
                artwork.getOwner().getUsername()
        );
    }
}
