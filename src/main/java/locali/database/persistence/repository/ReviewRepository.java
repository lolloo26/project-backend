package locali.database.persistence.repository;

import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import jakarta.enterprise.context.ApplicationScoped;
import locali.database.persistence.entity.Review;

import java.util.List;

@ApplicationScoped
public class ReviewRepository implements PanacheRepositoryBase<Review, Long> {

    public List<Review> findByIdPlace(int idPlace) {
        return find("idPlace = ?1 AND approved = true ORDER BY createdAt DESC", idPlace).list();
    }

    public List<Review> findAllByIdPlace(int idPlace) {
        return find("idPlace = ?1 ORDER BY createdAt DESC", idPlace).list();
    }

    public List<Review> findPendingReviews() {
        return find("approved = false ORDER BY createdAt DESC").list();
    }

    public List<Review> findByIdUser(int idUser) {
        return find("idUser", idUser).list();
    }

    public boolean hasReviewedPlace(int idUser, int idPlace) {
        return count("idUser = ?1 AND idPlace = ?2", idUser, idPlace) > 0;
    }

    public double getAverageRating(int idPlace) {
        Double avg = (Double) getEntityManager()
                .createQuery("SELECT AVG(r.rating) FROM Review r WHERE r.idPlace = :idPlace AND r.approved = true")
                .setParameter("idPlace", idPlace)
                .getSingleResult();
        return avg != null ? avg : 0.0;
    }

    public long countByIdPlace(int idPlace) {
        return count("idPlace = ?1 AND approved = true", idPlace);
    }
}