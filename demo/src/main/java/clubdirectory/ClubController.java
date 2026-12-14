package clubdirectory;

import java.util.List;

import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/clubs")
@CrossOrigin(origins = "*")
public class ClubController {

    private final ClubRepository clubRepository;

    public ClubController(ClubRepository clubRepository) {
        this.clubRepository = clubRepository;
    }

    // Get all clubs
    @GetMapping
    public List<Club> getAllClubs() {
        return clubRepository.findAll();
    }

    // Add new club
    @PostMapping
    public Club addClub(@RequestBody Club club) {
        return clubRepository.save(club);
    }

    // Update club
    @PutMapping("/{id}")
    public Club updateClub(@PathVariable Long id,
                           @RequestBody Club club) {

        Club existingClub = clubRepository.findById(id)
                .orElseThrow(() ->
                    new RuntimeException("Club not found"));

        existingClub.setClubName(club.getClubName());
        existingClub.setDescription(club.getDescription());
        existingClub.setCoordinator(club.getCoordinator());
        existingClub.setCategory(club.getCategory());

        return clubRepository.save(existingClub);
    }

    // Delete club
    @DeleteMapping("/{id}")
    public String deleteClub(@PathVariable Long id) {

        clubRepository.deleteById(id);

        return "Club deleted successfully!";
    }
}
