package locali.database.persistence.repository;

import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import jakarta.enterprise.context.ApplicationScoped;
import locali.database.persistence.entity.Place;

import java.util.List;
import java.util.Map;

@ApplicationScoped
public class PlaceRepository implements PanacheRepositoryBase<Place, Long> {

    public List<Place> findByQuery(String searchTerm) {
        String pattern = "%" + searchTerm.toLowerCase() + "%";
        return find("LOWER(name) LIKE :name", Map.of("name", pattern)).list();
    }

    public List<Place> findByIduser(int iduser) {
        return find("iduser", iduser).list();
    }
}