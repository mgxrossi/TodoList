package fr.fms.TodoList.exceptions;

/**
 * Lancée quand on cherche une tâche dont l'id n'existe pas en base.
 * Ma classe hérite d'une exception de Java
 */
public class TaskNotFoundException extends RuntimeException {

    /**
     * @param id l'identifiant de la tâche introuvable
     */
    public TaskNotFoundException(Long id) {
        super("La tâche n°" + id + " n'existe pas");
    }
}