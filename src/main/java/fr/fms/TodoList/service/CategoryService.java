package fr.fms.TodoList.service;

import java.util.List;

import org.springframework.stereotype.Service;

import fr.fms.TodoList.dao.CategoryRepository;
import fr.fms.TodoList.dao.TaskRepository;
import fr.fms.TodoList.entities.Category;
import fr.fms.TodoList.exceptions.CategoryException;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class CategoryService {

    private final TaskRepository taskRepository;   //ne sert qu'à poser une question : savoir si il y'a des tâches dans cette catégorie pas à modifier les tâches
 
    private final CategoryRepository categoryRepository;

    public CategoryService(CategoryRepository categoryRepository, TaskRepository taskRepository) {
        this.categoryRepository = categoryRepository;
        this.taskRepository = taskRepository;
    }

    /**
     * Toutes les catégories, pour la liste déroulante du formulaire et la page Catégories.
     * @return la liste de toutes les catégories
     */
    public List<Category> getAllCategories() {
        return categoryRepository.findAll();
    }

    /**
     * Enregistre une nouvelle catégorie, si son nom n'est pas déjà utilisé.
     * @param category la catégorie à enregistrer
     * @return la catégorie enregistrée, avec son id
     * @throws CategoryException si une catégorie porte déjà ce nom
     */
    public Category saveCategory(Category category) {
        if (categoryRepository.existsByNameIgnoreCase(category.getName())) {
            log.warn("Création refusée : la catégorie {} existe déjà", category.getName());
            throw new CategoryException("Une catégorie porte déjà ce nom");
        }
        Category saved = categoryRepository.save(category);
        log.info("Catégorie enregistrée : {}", saved.getName());
        return saved;
    }

}
