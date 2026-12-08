package valkyrie.Backend.Repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import valkyrie.Backend.Models.Entities.Cameras;

import java.util.List;

public interface CameraRepository
        extends JpaRepository<Cameras, Integer> {

    @Query("""
        SELECT c
        FROM cameras c
        ORDER BY c.id DESC
        LIMIT 100
    """)
    List<Cameras> buscarTodasCameras();


    @Query(value = """
        SELECT 
            COUNT(*) AS quantidade
        FROM cameras
        """, nativeQuery = true)
    List<Object> quantidadeCameras();
}
