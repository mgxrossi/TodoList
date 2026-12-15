package fr.fms.TodoList.exceptions;

//Le service l'utilisera par exemple comme ça : throw new CategoryException("Une catégorie porte déjà ce nom");
public class CategoryNotFoundException extends RuntimeException {

    /**
     * @param id l'identifiant de la catégorie introuvable
     */
    public CategoryNotFoundException(Long id) {
        super("La catégorie n°" + id + " n'existe pas");
    }
}
