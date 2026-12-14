package fr.fms.TodoList.config;

import java.time.LocalDate;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import fr.fms.TodoList.dao.CategoryRepository;
import fr.fms.TodoList.dao.TaskRepository;
import fr.fms.TodoList.entities.Category;
import fr.fms.TodoList.entities.Status;
import fr.fms.TodoList.entities.Task;

/**
 * Remplit la base au premier démarrage (quand elle est vide)
 * avec quelques catégories et tâches pour avoir du contenu à afficher dans l'appli
 */
@Component //dit à Spring : « crée cet objet au démarrage »
public class DataInitializer implements CommandLineRunner { //le code de run s'exécute une fois, juste après le démarrage

    private final CategoryRepository categoryRepository;
    private final TaskRepository taskRepository;

//Le constructeur, Spring y injecte les deux repositories
    public DataInitializer(CategoryRepository categoryRepository, TaskRepository taskRepository) {
        this.categoryRepository = categoryRepository;
        this.taskRepository = taskRepository;
    }

    @Override
    public void run(String... args) {
        //si la base n'est pas vide, on sort tout de suite
        if (categoryRepository.count() > 0) {
            return;
        }

        //dans l'ordre des attributs de Task. null pour l'id, la base le choisit
        Category travail = categoryRepository.save(new Category(null, "Travail", null));
        Category perso = categoryRepository.save(new Category(null, "Personnel", null));
        Category courses = categoryRepository.save(new Category(null, "Courses", null));

        taskRepository.save(new Task(null, "Rendre le dossier Spring", "Dossier de conception TodoList",
                LocalDate.of(2026, 12, 18), true, Status.IN_PROGRESS, travail));
        taskRepository.save(new Task(null, "Préparer l'oral", "Relire les diagrammes UML",
                LocalDate.of(2026, 12, 20), true, Status.TODO, travail));
        taskRepository.save(new Task(null, "Réunion d'équipe", null,
                LocalDate.of(2026, 12, 16), false, Status.DONE, travail));
        taskRepository.save(new Task(null, "Appeler le médecin", "Prendre rendez-vous",
                LocalDate.of(2026, 12, 15), true, Status.TODO, perso));
        taskRepository.save(new Task(null, "Ranger le bureau", null,
                LocalDate.of(2026, 12, 27), false, Status.TODO, perso));
        taskRepository.save(new Task(null, "Acheter du pain", null,
                LocalDate.of(2026, 12, 14), false, Status.DONE, courses));
        taskRepository.save(new Task(null, "Cadeaux de Noël", "Liste dans le carnet",
                LocalDate.of(2026, 12, 22), true, Status.TODO, courses));
    }
}