package fr.fms.TodoList.web;

import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import org.springframework.ui.Model;
import fr.fms.TodoList.entities.Task;
import fr.fms.TodoList.service.CategoryService;
import fr.fms.TodoList.service.TaskService;

//Le contrôleur parle au service, jamais directement au repository

@Controller
public class TaskController {

    private final TaskService taskService;
    private final CategoryService categoryService;

     // Spring livre le service (injection)
    public TaskController(TaskService taskService, CategoryService categoryService) {
        this.taskService = taskService;
        this.categoryService = categoryService;
    }

    // 1. Adresse "/" (l'accueil) : on renvoie le navigateur vers /index
    @GetMapping("/") //quand on ouvre l'adresse http://localhost:8080/
    public String accueil() {
        return "redirect:/tasks";
    }

    /**
     * Affiche la liste des tâches, 5 par page, triées par date d'échéance.
     * @param model le colis envoyé à la page
     * @param page le numéro de la page demandée (0 par défaut = la première)
     * @return le nom de la page HTML à afficher
     */
    @GetMapping("/tasks")
    public String tasks(Model model, @RequestParam(defaultValue = "0") int page) {   // Spring vous donne une boite vide (model) et un colis (page) qui contient le numéro de la page demandée. Si le navigateur ne donne pas de numéro, Spring met 0 par défaut
        Page<Task> tasks = taskService.getAllTasks(page); // la page demandée au service
        
        model.addAttribute("listTasks", tasks.getContent()); // sort les 5 tâches de la Page et met les tâches dans le colis, sous le nom "listTask"
        model.addAttribute("pages", new int[tasks.getTotalPages()]); // on met le nombre de pages dans le colis, sous le nom "pages", 2 pour 7 tâches
                                           //on s'en sert seulement pour compter, avec th:each, et dessiner autant de boutons que de pages
        model.addAttribute("currentPage", page); // on met le numéro de la page affichée dans le colis
        model.addAttribute("categories", categoryService.getAllCategories()); // pour la liste déroulante
        model.addAttribute("totalTasks", tasks.getTotalElements());           // le nombre total de tâches

        return "tasks";
        //Spring (avec Thymeleaf) va chercher le fichier src/main/resources/templates/tasks.html pour l'afficher dans le navigateur
    }

}
