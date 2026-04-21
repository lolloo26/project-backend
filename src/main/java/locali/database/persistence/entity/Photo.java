package locali.database.persistence.entity;


import jakarta.persistence.*;

@Entity
@Table(name="photo")
public class Photo {
    @Id
    @Column(name = "id")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    @Column(name = "path", unique = true, nullable = false)
    private String path;
    @Column(name = "id_place")
    private int idPlace;

    public Photo() {
    }

    public Photo(Integer id, String path, int idPlace) {
        this.id = id;
        this.path = path;
        this.idPlace = idPlace;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getPath() {
        return path;
    }

    public void setPath(String path) {
        this.path = path;
    }

    public int getIdPlace() {
        return idPlace;
    }

    public void setIdPlace(int idPlace) {
        this.idPlace = idPlace;
    }
}