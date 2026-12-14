package fr.fms.TodoList.dao;

import org.springframework.data.jpa.repository.JpaRepository;

import fr.fms.TodoList.entities.Category;

/**
 * Accès aux catégories en base de données.
 * Hérite de JpaRepository : save, findAll, findById, deleteById… sont déjà fournis.
 */
public interface CategoryRepository extends JpaRepository<Category, Long> {

    /** Vrai si une catégorie porte déjà ce nom, sans tenir compte des majuscules ("travail" = "Travail"). */
    boolean existsByNameIgnoreCase(String name);
}