package fr.fms.TodoList.dao; //On met le test dans le même package (dao) que le repository qu'il teste

import static org.assertj.core.api.Assertions.assertThat; //Il donne accès à assertThat, l'outil qui vérifie les résultats

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.BeforeEach; //Les annotations de JUnit, l'outil qui lance les tests
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired; //Ce qui vient de Spring : l'injection, le test de base de données, et la pagination
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;

import fr.fms.TodoList.entities.Category; //Mes classes, pour créer des catégories et des tâches
import fr.fms.TodoList.entities.Status;
import fr.fms.TodoList.entities.Task;

/**
 * Tests unitaires de TaskRepository et CategoryRepository.
 * Base H2 en mémoire : elle est vidée après chaque test, MariaDB n'est pas touchée
 */
@DataJpaTest //pour ce test, démarre seulement la partie base de données, avec H2 à la place de MariaDB
class TaskRepositoryTest {

    @Autowired // « Spring, donne-moi celui que tu as fabriqué » ; Dans l'application, on passe par le constructeur. Dans un test, c'est plus simple de mettre @Autowired directement sur l'attribut
    private TaskRepository taskRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    //Deux cases vides pour l'instant. On les remplira dans setUp(). 
    //Elles sont déclarées ici, en haut, pour que tous les tests puissent les utiliser
    private Category travail;
    private Category perso;

    /** Petite méthode raccourcie pour créer et enregistrer une tâche en une ligne
     * outil qui évite de répéter une longue ligne
     * Ainsi, creerTache("Acheter du pain", 14, false, Status.DONE, perso) veut dire : « crée et enregistre la tâche Acheter du pain, pour le 14 décembre, non urgente, terminée, dans Perso ».
     */
    private Task creerTache(String nom, int jour, boolean urgent, Status status, Category category) {
        return taskRepository.save(
                new Task(null, nom, null, LocalDate.of(2026, 12, jour), urgent, status, category));
    }

    /** Avant CHAQUE test, la preparation : 2 catégories et 6 tâches. */
    @BeforeEach
    void setUp() {
        travail = categoryRepository.save(new Category(null, "Travail", null)); //on enregistre la catégorie, puis on la range dans la case travail du morceau 5. Elle a maintenant un id.
        perso = categoryRepository.save(new Category(null, "Perso", null));

        //Les 6 creerTache(...) mettent 6 tâches dans H2
        creerTache("Rendre le dossier Spring", 18, true, Status.IN_PROGRESS, travail);
        creerTache("Préparer l'oral", 20, true, Status.TODO, travail);
        creerTache("Réunion d'équipe", 16, false, Status.DONE, travail);
        creerTache("Appeler le médecin", 15, false, Status.TODO, perso);
        creerTache("Ranger le bureau", 27, false, Status.TODO, perso);
        creerTache("Acheter du pain", 14, false, Status.DONE, perso);
    }

    @Test
    void save_doitDonnerUnIdALaTache() {
        // Given / When : on enregistre une nouvelle tâche
        Task saved = creerTache("Nouvelle tâche", 30, false, Status.TODO, perso);

        // Then : la base lui a donné un id, et il y a 7 tâches
        assertThat(saved.getId()).isNotNull();
        assertThat(taskRepository.count()).isEqualTo(7);
    }

    @Test
    void findAll_doitDonner5TachesTrieesParDate() {
        // When
        Page<Task> page = taskRepository.findAllByOrderByDueDateAsc(PageRequest.of(0, 5));
        page.getContent().forEach(System.out::println);

        // Then : 5 sur la page, 6 en tout, 2 pages, la plus proche en premier
        assertThat(page.getContent()).hasSize(5);
        assertThat(page.getTotalElements()).isEqualTo(6);
        assertThat(page.getTotalPages()).isEqualTo(2);
        assertThat(page.getContent().get(0).getName()).isEqualTo("Acheter du pain");
    }

    @Test
    void recherche_doitIgnorerLesMajuscules() {
        // When : on cherche en MAJUSCULES
        Page<Task> page = taskRepository
                .findByNameContainingIgnoreCaseOrderByDueDateAsc("DOSSIER", PageRequest.of(0, 5));
        page.getContent().forEach(System.out::println);

        // Then
        assertThat(page.getContent()).hasSize(1);
        assertThat(page.getContent().get(0).getName()).isEqualTo("Rendre le dossier Spring");
    }

    @Test
    void filtreCategorie_doitDonnerLesTachesDeTravail() {
        Page<Task> page = taskRepository
                .findByCategory_IdOrderByDueDateAsc(travail.getId(), PageRequest.of(0, 5));
        page.getContent().forEach(System.out::println);

        assertThat(page.getContent()).hasSize(3);
    }

    @Test
    void filtreUrgence_doitDonnerSeulementLesUrgentes() {
        Page<Task> page = taskRepository.findByUrgentOrderByDueDateAsc(true, PageRequest.of(0, 5));
        page.getContent().forEach(System.out::println);

        assertThat(page.getContent()).hasSize(2);
        assertThat(page.getContent()).allMatch(Task::isUrgent);
    }

    @Test
    void existsByCategory_doitDireSiLaCategorieContientDesTaches() {
        // Given : une catégorie neuve, vide
        Category vide = categoryRepository.save(new Category(null, "Courses", null));

        // Then
        assertThat(taskRepository.existsByCategory_Id(travail.getId())).isTrue();
        assertThat(taskRepository.existsByCategory_Id(vide.getId())).isFalse();
    }

    @Test
    void findByStatus_doitDonnerLesTachesAFaire() {
        List<Task> todo = taskRepository.findByStatusOrderByDueDateAsc(Status.TODO);
        todo.forEach(System.out::println);

        assertThat(todo).hasSize(3);
    }

    @Test
    void existsByName_doitIgnorerLesMajuscules() {
        assertThat(categoryRepository.existsByNameIgnoreCase("travail")).isTrue();
        assertThat(categoryRepository.existsByNameIgnoreCase("Loisirs")).isFalse();
    }
}