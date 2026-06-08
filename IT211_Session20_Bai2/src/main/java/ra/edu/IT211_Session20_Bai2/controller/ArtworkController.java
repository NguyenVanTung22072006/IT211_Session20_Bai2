package ra.edu.IT211_Session20_Bai2.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ra.edu.IT211_Session20_Bai2.dto.ApiResponse;
import ra.edu.IT211_Session20_Bai2.dto.ArtworkDTO;
import ra.edu.IT211_Session20_Bai2.service.ArtworkService;

import java.util.List;

@RestController
@RequestMapping("/api/gallery/artworks")
public class ArtworkController {
    private final ArtworkService artworkService;

    public ArtworkController(ArtworkService artworkService) {
        this.artworkService = artworkService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<ArtworkDTO>>> list() {
        return ResponseEntity.ok(new ApiResponse<>("OK", artworkService.findVisibleArtworks()));
    }
}
