package locali.database.service;

import io.quarkus.elytron.security.common.BcryptUtil;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;
import locali.database.persistence.entity.Category;
import locali.database.persistence.entity.Photo;
import locali.database.persistence.entity.Place;
import locali.database.persistence.repository.CategoryRepository;
import locali.database.persistence.repository.PhotoRepository;
import locali.database.persistence.repository.PlaceRepository;
import locali.database.persistence.repository.UserRepository;
import locali.database.persistence.entity.User;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@ApplicationScoped
public class UserServices {
    private final UserRepository userRepository;
    private final PlaceRepository placeRepository;
    private final CategoryRepository categoryRepository;
    private final PhotoRepository photoRepository;
    @Inject
    io.quarkus.security.identity.SecurityIdentity identity;

    public UserServices(UserRepository userRepository, PlaceRepository placeRepository,
                        CategoryRepository categoryRepository, PhotoRepository photoRepository) {
        this.userRepository = userRepository;
        this.placeRepository = placeRepository;
        this.categoryRepository = categoryRepository;
        this.photoRepository = photoRepository;
    }

    @Transactional
    public String register(String username, String password, String confirmPassword) {
        if (!password.equals(confirmPassword)) return "Le password non coincidono!";
        if (userRepository.existsByUsername(username)) return "Utente gia esistente!";
        String passwordHash = BcryptUtil.bcryptHash(password);
        User nuovoUtente = new User();
        nuovoUtente.setUsername(username);
        nuovoUtente.setPasswordHash(passwordHash);
        nuovoUtente.setRole(User.UserRole.user);
        userRepository.persist(nuovoUtente);
        return "SUCCESS";
    }

    public String login(String username, String password) {
        Optional<User> utenteOpt = userRepository.findByUsername(username);
        if (utenteOpt.isEmpty()) return "Utente non trovato!";
        User utente = utenteOpt.get();
        if (!BcryptUtil.matches(password, utente.getPasswordHash())) return "Password errata!";
        return "SUCCESS";
    }

    public String getLoggedUsername() {
        if (identity.isAnonymous()) return null;
        return identity.getPrincipal().getName();
    }

    public Map<Integer, String> getMapUserNames() {
        Map<Integer, String> mappa = new HashMap<>();
        for (User u : userRepository.listAll()) {
            mappa.put(u.getId(), u.getUsername());
        }
        return mappa;
    }

    public List<Place> searchPlaces(String query) {
        if (query == null || query.isBlank()) return placeRepository.listAll();
        return placeRepository.findByQuery(query.trim());
    }

    public User findByUsername(String username) {
        return userRepository.findByUsername(username).orElse(null);
    }

    public Place findPlaceById(Integer id) {
        return placeRepository.findById(Long.valueOf(id));
    }

    public List<Category> getCategories() {
        return categoryRepository.listAll();
    }

    public List<Photo> getPhotosByPlace(int idPlace) {
        return photoRepository.findByIdPlace(idPlace);
    }

    public List<Integer> getCategoryIdsByPlace(int idPlace) {
        Place place = placeRepository.findById(Long.valueOf(idPlace));
        return place.categories.stream()
                .map(Category::getId)
                .collect(Collectors.toList());
    }

    @Transactional
    public void deleteAllCategoriesForPlace(int idPlace) {
        Place place = placeRepository.findById(Long.valueOf(idPlace));
        if (place != null) {
            place.categories.clear();
        }
    }

    @Transactional
    public void deletePhoto(int photoId) {
        photoRepository.deleteById((long) photoId);
    }

    @Transactional
    public String createPlace(String name, String address, String city, int iduser,
                              Double latitude, Double longitude) {
        if (name == null || name.isBlank()) return "Il nome è obbligatorio!";
        if (address == null || address.isBlank()) return "L'indirizzo è obbligatorio!";
        if (city == null || city.isBlank()) return "La città è obbligatoria!";

        Place place = new Place();
        place.setName(name.trim());
        place.setAddress(address.trim());
        place.setCity(city.trim());
        place.setIduser(iduser);
        place.setLatitude(latitude);
        place.setLongitude(longitude);
        placeRepository.persist(place);
        return "SUCCESS";
    }

    public Integer getLastPlaceIdForUser(int iduser) {
        return placeRepository.find("iduser = ?1 ORDER BY id DESC", iduser)
                .firstResultOptional()
                .map(Place::getId)
                .orElse(null);
    }

    @Transactional
    public void addPlaceCategory(int idPlace, int idCategory) {
        Place place = placeRepository.findById(Long.valueOf(idPlace));
        Category category = categoryRepository.findById(Long.valueOf(idCategory));

        if (place != null && category != null) {
            if (!place.categories.contains(category)) {
                place.categories.add(category);
            }
        }
    }

    @Transactional
    public void addPhoto(int idPlace, String path) {
        if (path == null || path.isBlank()) return;
        Photo photo = new Photo();
        photo.setIdPlace(idPlace);
        photo.setPath(path.trim());
        photoRepository.persist(photo);
    }

    @Transactional
    public String updatePlace(Integer id, String name, String address, String city,
                              Double latitude, Double longitude) {
        Place place = placeRepository.findById(Long.valueOf(id));
        if (place == null) return "Locale non trovato!";
        if (name == null || name.isBlank()) return "Il nome è obbligatorio!";
        if (address == null || address.isBlank()) return "L'indirizzo è obbligatorio!";
        if (city == null || city.isBlank()) return "La città è obbligatoria!";

        place.setName(name.trim());
        place.setAddress(address.trim());
        place.setCity(city.trim());
        place.setLatitude(latitude);
        place.setLongitude(longitude);
        return "SUCCESS";
    }

    @Transactional
    public void deletePlace(Integer id) {
        placeRepository.deleteById(Long.valueOf(id));
    }
}