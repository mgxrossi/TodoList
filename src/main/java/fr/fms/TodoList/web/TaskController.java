package fr.fms.TodoList.web;

import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;

import fr.fms.TodoList.entities.Task;
import fr.fms.TodoList.exceptions.TaskNotFoundException;
import fr.fms.TodoList.service.CategoryService;
import fr.fms.TodoList.service.TaskService;
import jakarta.validation.Valid;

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
    * @param keyword le mot recherché (facultatif)
    * @param categoryId l'id de la catégorie choisie (facultatif)
    * @param urgent true = urgentes, false = non urgentes, rien = toutes (facultatif)
     * @return le nom de la page HTML à afficher
     */
    @GetMapping("/tasks")
    public String tasks(Model model, 
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(required = false) String keyword,
        @RequestParam(required = false) Long categoryId,
        @RequestParam(required = false) Boolean urgent) {   // Spring vous donne une boite vide (model) et un colis (page) qui contient le numéro de la page demandée. Si le navigateur ne donne pas de numéro, Spring met 0 par défaut
        
            // 1. Choisir la bonne méthode du service, selon le filtre rempli
    Page<Task> tasks;
    if (keyword != null && !keyword.isBlank()) {
        tasks = taskService.searchTasks(keyword.trim(), page);        // F2
    } else if (categoryId != null) {
        tasks = taskService.getTasksByCategory(categoryId, page);     // F3
    } else if (urgent != null) {
        tasks = taskService.getTasksByUrgent(urgent, page);           // F4
    } else {
        tasks = taskService.getAllTasks(page);                        // F1
    }
        
        model.addAttribute("listTasks", tasks.getContent()); // sort les 5 tâches de la Page et met les tâches dans le colis, sous le nom "listTask"
        model.addAttribute("pages", new int[tasks.getTotalPages()]); // on met le nombre de pages dans le colis, sous le nom "pages", 2 pour 7 tâches
                                           //on s'en sert seulement pour compter, avec th:each, et dessiner autant de boutons que de pages
        model.addAttribute("currentPage", page); // on met le numéro de la page affichée dans le colis
        model.addAttribute("categories", categoryService.getAllCategories()); // pour la liste déroulante
        model.addAttribute("totalTasks", tasks.getTotalElements());           // le nombre total de tâches

        // 3. On renvoie les filtres à la page, pour les garder affichés
        model.addAttribute("keyword", keyword);
        model.addAttribute("categoryId", categoryId);
        model.addAttribute("urgent", urgent);

        return "tasks";
        //Spring (avec Thymeleaf) va chercher le fichier src/main/resources/templates/tasks.html pour l'afficher dans le navigateur
    }

    /**
     * F5 - Affiche le formulaire vide pour ajouter une tâche.
     * @param model le colis envoyé à la page
     * @return la page du formulaire
     */
    @GetMapping("/task/new") //quand on clique sur « Ajouter une tâche » : afficher le formulaire
    public String newTask(Model model) { //une tâche vide, que le formulaire va remplir. Son état vaut déjà todo, grâce à = Status.todo dans l'entité
        model.addAttribute("task", new Task());                                // une tâche vide à remplir
        model.addAttribute("categories", categoryService.getAllCategories());  // pour la liste déroulante
        return "task-form";
    }

    /**
     * F5/F8 - Reçoit le formulaire rempli, le vérifie, puis enregistre la tâche.
     * @param task la tâche remplie par l'utilisateur
     * @param bindingResult le carnet où Spring note les erreurs de validation
     * @param model le colis envoyé à la page
     * @return le formulaire avec les erreurs, ou la liste si tout est bon
     */
    @PostMapping("/task/save") //quand on clique sur « Enregistrer » : recevoir le formulaire
    public String saveTask(@Valid @ModelAttribute("task") Task task, //Spring remplit tout seul une Task avec les champs du formulaire
                        BindingResult bindingResult, //le carnet des erreurs
                        Model model) {
        if (bindingResult.hasErrors()) {    //« y a-t-il des erreurs dans le carnet ? » : si oui, on renvoie le formulaire                                    // une règle n'est pas respectée
            model.addAttribute("categories", categoryService.getAllCategories()); //le formulaire réaffiché a de nouveau besoin de la liste déroulante
            return "task-form";                                                // on réaffiche le formulaire
        }
        taskService.saveTask(task);                                            // tout est bon : on enregistre
        return "redirect:/tasks";    //si tout va bien, on renvoie le navigateur vers la liste                                           // et on retourne à la liste
    }

    /**
     * F6 - Affiche le formulaire pré-rempli pour modifier une tâche.
     * @param id l'identifiant de la tâche à modifier
     * @param model le colis envoyé à la page
     * @param redirectAttributes pour passer un message à la liste en cas d'erreur
     * @return le formulaire, ou la liste si la tâche n'existe pas
     */
    @GetMapping("/task/edit")
    public String editTask(@RequestParam Long id, Model model, RedirectAttributes redirectAttributes) { ////lit l'id dans l'adresse : /task/edit?id=3 donne id = 3
        try {
            model.addAttribute("task", taskService.getTaskById(id));               // la tâche existante
            model.addAttribute("categories", categoryService.getAllCategories());
            return "task-form";        //on réutilise le formulaire de l'ajout. Comme la tâche a un id, le titre devient « Modifier la tâche », le champ caché contient l'id, et save() fera un UPDATE                                            // le MÊME formulaire que pour l'ajout
        } catch (TaskNotFoundException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());         // //relit le message écrit dans l'exception « La tâche n°… n'existe pas »
            return "redirect:/tasks"; // on reste sur la même page
        }
    }

    /**
     * F7 - Supprime une tâche, puis revient sur la même page de la liste.
     * @param id l'identifiant de la tâche à supprimer
     * @param page la page de la liste où se trouvait l'utilisateur
     * @param redirectAttributes pour passer le message de résultat à la liste
     * @return la redirection vers la liste
     */
    @GetMapping("/task/delete")
    public String deleteTask(@RequestParam Long id, 
                            @RequestParam(defaultValue = "0") int page,
                            RedirectAttributes redirectAttributes) {
        try { //c'est ici qu'on rattrape l'exception lancée par le service
            taskService.deleteTask(id);
            redirectAttributes.addFlashAttribute("success", "Tâche supprimée");
        } catch (TaskNotFoundException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage()); 
        }
        redirectAttributes.addFlashAttribute("success", "Tâche enregistrée");
        return "redirect:/tasks?page=" + page;                                     
    }

}
