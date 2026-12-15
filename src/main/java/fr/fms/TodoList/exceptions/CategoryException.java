package fr.fms.TodoList.exceptions;

/**
 * Lancée quand une règle métier sur les catégories n'est pas respectée :
 * nom déjà utilisé, ou suppression d'une catégorie qui contient encore des tâches.
 */
public class CategoryException extends RuntimeException {

    /**
     * @param message l'explication du problème, affichée à l'utilisateur
     */
    public CategoryException(String message) {
        super(message);
    }
}