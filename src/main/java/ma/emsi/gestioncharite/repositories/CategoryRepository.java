package ma.emsi.gestioncharite.repositories;

import ma.emsi.gestioncharite.entities.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface CategoryRepository extends JpaRepository<Category, Long> {

    Optional<Category> findByNom(String nom);
    // trouver une catégorie par son nom

    boolean existsByNom(String nom);
    // vérifie si la catégorie existe déjà
}