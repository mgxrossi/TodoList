package fr.fms.TodoList.dao;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import fr.fms.TodoList.entities.Status;
import fr.fms.TodoList.entities.Task;


/**
 * Accès aux tâches en base de données.
 * Hérite de JpaRepository : save, findAll, findById, deleteById… sont déjà fournis.
 */
public interface TaskRepository extends JpaRepository<Task, Long> {

     /** F1 - Toutes les tâches, page par page, de la date d'échéance la plus proche à la plus lointaine. */
    Page<Task> findAllByOrderByDueDateAsc(Pageable pageable);

    /** F2 - Les tâches dont le nom contient le mot-clé, sans tenir compte des majuscules. */
    Page<Task> findByNameContainingIgnoreCaseOrderByDueDateAsc(String keyword, Pageable pageable);

    /** F3 - Les tâches d'une catégorie, à partir de l'id de la catégorie. */
    Page<Task> findByCategory_IdOrderByDueDateAsc(Long categoryId, Pageable pageable);

    /** F4 - Les tâches urgentes (urgent = true) ou non urgentes (urgent = false). */
    Page<Task> findByUrgentOrderByDueDateAsc(boolean urgent, Pageable pageable);

    /** F9 - Vrai si la catégorie contient au moins une tâche (sa suppression doit alors être refusée). */
    boolean existsByCategory_Id(Long categoryId);

    /** F10 (bonus) - Toutes les tâches d'un état donné, pour remplir une colonne. */
    List<Task> findByStatusOrderByDueDateAsc(Status status);
}