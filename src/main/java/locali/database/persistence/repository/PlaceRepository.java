package locali.database.persistence.repository;

import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import locali.database.persistence.entity.Place;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@ApplicationScoped
public class PlaceRepository implements PanacheRepositoryBase<Place, Long> {

    public List<Place> findByQuery(String searchTerm) {
        String pattern = "%" + searchTerm.toLowerCase() + "%";
        return find("LOWER(name) LIKE :name OR LOWER(city) LIKE :city ORDER BY id DESC",
                Map.of("name", pattern, "city", pattern)).list();
    }

    public List<Place> findByIduser(int iduser) {
        return find("iduser", iduser).list();
    }

    public List<Place> findNearby(double lat, double lon, double radiusKm) {
        List<Place> all = listAll();
        List<Place> result = new ArrayList<>();
        for (Place p : all) {
            if (p.getLatitude() == null || p.getLongitude() == null) continue;
            double dist = haversine(lat, lon, p.getLatitude(), p.getLongitude());
            if (dist <= radiusKm) result.add(p);
        }
        return result;
    }

    private double haversine(double lat1, double lon1, double lat2, double lon2) {
        final double R = 6371.0;
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLon / 2) * Math.sin(dLon / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return R * c;
    }
}