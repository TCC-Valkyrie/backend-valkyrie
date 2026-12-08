package valkyrie.Backend.Service;

import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import valkyrie.Backend.Connectors.ModeloConnector;
import valkyrie.Backend.Models.Entities.Cameras;
import valkyrie.Backend.Repository.CameraRepository;
import valkyrie.Backend.Repository.ResultadoCrimeRepository;

import java.util.List;

@Service
public class CameraService {

    private final CameraRepository repository;


    public CameraService(CameraRepository repository) {
        this.repository = repository;
    }


    public List<Cameras> consultaTodas() {
        return this.repository.buscarTodasCameras(PageRequest.of(0, 100));
    }

    public Object consultaQuantidade() {
        return this.repository.quantidadeCameras();
    }
}
