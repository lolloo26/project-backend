package locali.database.persistence.entity;


import jakarta.persistence.*;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

@Entity
@Table(name="review")
public class Review {
    @Id
    @Column(name = "id")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    @Column(name = "description", nullable = false)
    private String description;
    @Min(value = 1)
    @Max(value = 5)
    @Column(name = "rating", nullable = false)
    private int rating;
    @Column(name = "id_place")
    private int idPlace;
    @Column(name = "id_user")
    private int idUser;

    public Review() {
    }

    public Review(Integer id, String description, int rating, int idPlace, int idUser) {
        this.id = id;
        this.description = description;
        this.rating = rating;
        this.idPlace = idPlace;
        this.idUser = idUser;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public int getRating() {
        return rating;
    }

    public void setRating(int rating) {
        this.rating = rating;
    }

    public int getIdPlace() {
        return idPlace;
    }

    public void setIdPlace(int idPlace) {
        this.idPlace = idPlace;
    }

    public int getIdUser() {
        return idUser;
    }

    public void setIdUser(int idUser) {
        this.idUser = idUser;
    }
}
