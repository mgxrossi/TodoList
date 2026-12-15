package fr.fms.TodoList.exceptions;

/**
 * Lancée quand on cherche une tâche dont l'id n'existe pas en base.
 * Ma classe hérite d'une exception de Java
 * super(...) appelle le constructeur de RuntimeException et lui donne le message d'erreur. On pourra le lire plus tard avec getMessage()
 * On l'utilisera ainsi dans le service : throw new TaskNotFoundException(id);
 */
public class TaskNotFoundException extends RuntimeException {

    /**
     * @param id l'identifiant de la tâche introuvable
     */
    public TaskNotFoundException(Long id) {
        super("La tâche n°" + id + " n'existe pas");
    }
}