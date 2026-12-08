package valkyrie.Backend.Models.Entities;

import jakarta.persistence.*;

@Entity
@Table(name = "cameras")
public class Cameras {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "endereco_camera")
    private String EnderecoCamera;

    public Cameras() {
    }

    public Cameras(Integer id, String enderecoCamera) {
        this.id = id;
        EnderecoCamera = enderecoCamera;
    }

    public String getEnderecoCamera() {
        return EnderecoCamera;
    }

    public void setEnderecoCamera(String enderecoCamera) {
        EnderecoCamera = enderecoCamera;
    }
}
