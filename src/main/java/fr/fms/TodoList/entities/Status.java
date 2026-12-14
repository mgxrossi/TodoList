package fr.fms.TodoList.entities;

/**
 * État d'avancement d'une tâche.
 * Une tâche a toujours un seul état parmi ces 3 valeurs (liste fixe de valeurs)
 */
public enum Status {
     /** La tâche n'est pas encore commencée. */
    TODO,
    /** La tâche est en cours de réalisation. */
    IN_PROGRESS,
    /** La tâche est terminée. */
    DONE
}
