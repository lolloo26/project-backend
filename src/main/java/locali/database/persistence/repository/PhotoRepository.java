package locali.database.persistence.repository;

import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import jakarta.enterprise.context.ApplicationScoped;
import locali.database.persistence.entity.Photo;

import java.util.List;

@ApplicationScoped
public class PhotoRepository implements PanacheRepositoryBase<Photo, Long> {

    public List<Photo> findByIdPlace(int idPlace) {
        return find("idPlace", idPlace).list();
    }
}