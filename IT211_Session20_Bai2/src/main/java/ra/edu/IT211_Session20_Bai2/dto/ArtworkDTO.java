package ra.edu.IT211_Session20_Bai2.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class ArtworkDTO {
    private Long id;
    private String title;
    private String description;
    private Boolean published;
    private Long ownerId;
    private String ownerUsername;
}
