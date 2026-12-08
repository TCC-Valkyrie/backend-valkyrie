package valkyrie.Backend.Repository;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import valkyrie.Backend.Models.Entities.Cameras;

import java.util.List;

public interface CameraRepository extends JpaRepository<Cameras, Integer> {

    @Query("""
        SELECT c
        FROM Cameras c
        ORDER BY c.id DESC
    """)
    List<Cameras> buscarTodasCameras(Pageable pageable);

    @Query(value = """
        SELECT COUNT(*)
        FROM cameras
    """, nativeQuery = true)
    Long quantidadeCameras();
}