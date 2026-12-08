package valkyrie.Backend.Client;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import valkyrie.Backend.Models.Entities.Cameras;
import valkyrie.Backend.Models.Entities.ResultadoCrime;
import valkyrie.Backend.Service.CameraService;
import valkyrie.Backend.Service.FileService;

import java.util.List;

@Controller
@RequestMapping("/camera")
public class CamerasController {

    @Autowired
    private CameraService cameraService;

    @GetMapping()
    public ResponseEntity<?> ConsultaTodasCameras() {
        try {
            List<Cameras> retorno;
            retorno = cameraService.consultaTodas();
            if (retorno == null) {
                return ResponseEntity.noContent().build();
            }
            return ResponseEntity.ok(retorno);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(e);
        }
    }
    @GetMapping("/quantidade")
    public ResponseEntity<?> ConsultaQuantidadeCameras() {
        try {
            Object retorno;
            retorno = cameraService.consultaQuantidade();
            if (retorno == null) {
                return ResponseEntity.noContent().build();
            }
            return ResponseEntity.ok(retorno);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(e);
        }
    }

}
