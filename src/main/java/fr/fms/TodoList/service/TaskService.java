package fr.fms.TodoList.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import fr.fms.TodoList.dao.TaskRepository;
import fr.fms.TodoList.entities.Task;
import fr.fms.TodoList.exceptions.TaskNotFoundException;
import lombok.extern.slf4j.Slf4j;

/**
 * Service des tâches : contient les règles métier
 * et fait le lien entre le contrôleur et TaskRepository.
 */

@Service // dit à Spring c'est le chef donc fabrique-le au démarrage
@Slf4j //une annotation Lombok qui crée pour vous un objet log, pour écrire dans la console
public class TaskService {

    private static final int PAGE_SIZE = 5; //*

     // les magasiniers dont le vendeur a besoin
    private final TaskRepository taskRepository;
      // attribut ; On installe une boîte dans la classe. Elle s'appelle taskRepository, et pour l'instant, elle est vide. Elle restera là tant que l'objet existe

    public TaskService(TaskRepository taskRepository) { //constructeur : on reçoit les magasiniers du vendeur
        this.taskRepository = taskRepository; //on met le magasinier dans la boîte de la classe
    }

    //Les développeurs donnent le même nom à la boîte et au colis par habitude, parce que c'est la même « chose » qui passe de l'un à l'autre
    
    /**
     * Cherche une tâche par son id.
     * @param id l'identifiant de la tâche
     * @return la tâche trouvée
     * @throws TaskNotFoundException si aucune tâche n'a cet id
     */
    public Task getTaskById(Long id) {
        return taskRepository.findById(id)     //findById(id) ne renvoie pas directement une Task mais une Optional, boîte qui contient peut-être la tâche
                .orElseThrow(() -> new TaskNotFoundException(id));   //donne ce qu'il y a dans la boîte et si elle est vide, lance cette exception
                                // -> veut dire « voici ce qu'il faut faire si la boîte est vide » : c'est une lambda
    }

        /**
     * Supprime une tâche.
     * @param id l'identifiant de la tâche à supprimer
     * @throws TaskNotFoundException si aucune tâche n'a cet id
     */
    public void deleteTask(Long id) {
        if (!taskRepository.existsById(id)) {
            log.warn("Suppression impossible : la tâche {} n'existe pas", id); //un avertissement dans la console mais l'application continue).
            throw new TaskNotFoundException(id);
        }
        taskRepository.deleteById(id);
        log.info("Tâche {} supprimée", id); //simple info  //{} dans le texte du log est remplacé par la valeur donnée après la virgule donc l'id ici
    }

    /**
     * Enregistre une tâche : ajout si elle est nouvelle (id null), modification sinon.
     * @param task la tâche à enregistrer
     * @return la tâche enregistrée, avec son id
     */
    public Task saveTask(Task task) { //reçoit une tâche, renvoie une tâche
        Task saved = taskRepository.save(task); //le repository enregistre la tâche, et on garde le résultat dans saved. C'est la même tâche, mais avec son id, que la base vient de lui donner
        log.info("Tâche enregistrée : {}", saved.getName());
        return saved; //renvoie la tâche enregistrée au controleur qui a appelé la méthode 
    }

    /**
     * F1 - Toutes les tâches, page par page, triées par date d'échéance.
     * @param page le numéro de la page (0 = la première)
     * @return la page de tâches demandée
     */
    public Page<Task> getAllTasks(int page) {
        return taskRepository.findAllByOrderByDueDateAsc(PageRequest.of(page, PAGE_SIZE)); //la derniere partie fabrique le Pageable : « la page n°page, avec 5 tâches
    }

    /**
     * Trouver une ou plusieurs tâches qui contiennent un mot clé avec ou sans majuscule, page par page, triées par date d'échéance.
     * @param keyword le mot à chercher dans le nom des tâches
     * @param page le numéro de la page (0 = la première)
     * @return la page de tâches demandée
     */
    public Page<Task> searchTasks(String keyword, int page) {
        return taskRepository.findByNameContainingIgnoreCaseOrderByDueDateAsc(keyword, PageRequest.of(page, PAGE_SIZE));
        //Pourquoi ? findByNameContaining… n'existe pas dans TaskService : c'est une méthode du repository. Il faut donc dire à Java à qui on la demande. On l'appelle sur la « boîte » taskRepository, avec un point entre les deux.
    }

    /**
     * F1 - Toutes les tâches d'une certaine catégorie, page par page, triées par date d'échéance.
     * @param categoryId l'identifiant de la catégorie choisie
     * @param page le numéro de la page (0 = la première)
     * @return la page de tâches demandée
     */
    public Page<Task> getTasksByCategory(Long categoryId, int page) {
        return taskRepository.findByCategory_IdOrderByDueDateAsc(categoryId, PageRequest.of(page, PAGE_SIZE));
    }

    /**
     * F1 - Toutes les tâches urgentes ou non urgentes, page par page, triées par date d'échéance.
     * @param urgent true pour les tâches urgentes, false pour les non urgentes
     * @param page le numéro de la page (0 = la première)
     * @return la page de tâches demandée
     */
    public Page<Task> getTasksByUrgent(boolean urgent, int page) {
        return taskRepository.findByUrgentOrderByDueDateAsc(urgent, PageRequest.of(page, PAGE_SIZE));
    }

}
