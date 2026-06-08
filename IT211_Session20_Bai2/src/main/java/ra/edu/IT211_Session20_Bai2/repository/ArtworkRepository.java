package ra.edu.IT211_Session20_Bai2.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ra.edu.IT211_Session20_Bai2.entity.Artwork;

public interface ArtworkRepository extends JpaRepository<Artwork, Long> {
}
