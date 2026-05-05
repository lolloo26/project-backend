package locali.database.service;

import io.quarkus.elytron.security.common.BcryptUtil;
import io.quarkus.panache.common.Sort;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import locali.database.persistence.entity.Category;
import locali.database.persistence.entity.Photo;
import locali.database.persistence.entity.Place;
import locali.database.persistence.entity.Review;
import locali.database.persistence.repository.CategoryRepository;
import locali.database.persistence.repository.PhotoRepository;
import locali.database.persistence.repository.PlaceRepository;
import locali.database.persistence.repository.ReviewRepository;
import locali.database.persistence.repository.UserRepository;
import locali.database.persistence.entity.User;

import java.time.LocalDateTime;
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
    private final ReviewRepository reviewRepository;
    @Inject
    io.quarkus.security.identity.SecurityIdentity identity;

    public UserServices(UserRepository userRepository, PlaceRepository placeRepository,
                        CategoryRepository categoryRepository, PhotoRepository photoRepository,
                        ReviewRepository reviewRepository) {
        this.userRepository = userRepository;
        this.placeRepository = placeRepository;
        this.categoryRepository = categoryRepository;
        this.photoRepository = photoRepository;
        this.reviewRepository = reviewRepository;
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
        if (query == null || query.isBlank()) return placeRepository.listAll(Sort.by("id").descending());
        return placeRepository.findByQuery(query.trim());
    }

    public List<Place> findNearby(double lat, double lon, double radiusKm) {
        return placeRepository.findNearby(lat, lon, radiusKm);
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

    public List<Review> getReviewsByPlace(int idPlace) {
        return reviewRepository.findByIdPlace(idPlace);
    }

    public List<Review> getAllReviewsByPlace(int idPlace) {
        return reviewRepository.findAllByIdPlace(idPlace);
    }

    public double getAverageRating(int idPlace) {
        return reviewRepository.getAverageRating(idPlace);
    }

    public long getReviewCount(int idPlace) {
        return reviewRepository.countByIdPlace(idPlace);
    }

    public boolean hasReviewedPlace(int idUser, int idPlace) {
        return reviewRepository.hasReviewedPlace(idUser, idPlace);
    }

    @Transactional
    public String addReview(int idPlace, int idUser, String description, int rating) {
        if (rating < 1 || rating > 5) return "La valutazione deve essere tra 1 e 5!";
        if (reviewRepository.hasReviewedPlace(idUser, idPlace)) return "Hai già recensito questo locale!";
        Review review = new Review();
        review.setIdPlace(idPlace);
        review.setIdUser(idUser);
        review.setDescription(description != null ? description.trim() : "");
        review.setRating(rating);
        review.setCreatedAt(LocalDateTime.now());
        review.setApproved(false); // richiede approvazione del moderatore
        reviewRepository.persist(review);
        return "SUCCESS";
    }

    @Transactional
    public boolean deleteReview(int reviewId, User user) {
        Review review = reviewRepository.findById((long) reviewId);
        if (review == null) return false;
        if (!"admin".equals(user.getRole())) return false;
        reviewRepository.delete(review);
        return true;
    }

    public Map<Integer, Double> getAverageRatingsMap(List<Place> places) {
        Map<Integer, Double> map = new HashMap<>();
        for (Place p : places) {
            map.put(p.getId(), reviewRepository.getAverageRating(p.getId()));
        }
        return map;
    }

    public Map<Integer, Long> getReviewCountsMap(List<Place> places) {
        Map<Integer, Long> map = new HashMap<>();
        for (Place p : places) {
            map.put(p.getId(), reviewRepository.countByIdPlace(p.getId()));
        }
        return map;
    }

    public List<Review> getPendingReviews() {
        return reviewRepository.findPendingReviews();
    }

    @Transactional
    public void approveReview(int reviewId) {
        Review review = reviewRepository.findById((long) reviewId);
        if (review != null) {
            review.setApproved(true);
        }
    }

    public List<User> getAllUsers() {
        return userRepository.listAll();
    }

    @Transactional
    public String updateUser(int userId, String newUsername, String newRole) {
        User target = userRepository.findById(userId);
        if (target == null) return "Utente non trovato!";
        if (newUsername != null && !newUsername.isBlank() && !newUsername.equals(target.getUsername())) {
            if (userRepository.existsByUsername(newUsername.trim())) return "Username già in uso!";
            target.setUsername(newUsername.trim());
        }
        if (newRole != null && !newRole.isBlank()) {
            try {
                target.setRole(User.UserRole.valueOf(newRole.trim()));
            } catch (IllegalArgumentException e) {
                return "Ruolo non valido!";
            }
        }
        return "SUCCESS";
    }

    public Map<Integer, String> getPlaceNamesMap() {
        Map<Integer, String> map = new HashMap<>();
        for (Place p : placeRepository.listAll()) {
            map.put(p.getId(), p.getName());
        }
        return map;
    }
}