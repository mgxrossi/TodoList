package fr.fms.TodoList.web;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import fr.fms.TodoList.entities.Category;
import fr.fms.TodoList.exceptions.CategoryException;
import fr.fms.TodoList.exceptions.CategoryNotFoundException;
import fr.fms.TodoList.service.CategoryService;
import jakarta.validation.Valid;

/**
 * Contrôleur de la page Catégories (F9) : affichage, ajout et suppression.
 */
@RequestMapping("/categories")
@Controller
public class CategoryController {

    private final CategoryService categoryService;

    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    /**
     * Affiche la liste des catégories et le formulaire d'ajout.
     * @param model le colis envoyé à la page
     * @return la page des catégories
     */
    @GetMapping
    public String categories(Model model) {
        model.addAttribute("categories", categoryService.getAllCategories()); // la liste
        model.addAttribute("category", new Category());                       // une catégorie vide pour le formulaire
        return "categories";
    }

    /**
     * Ajoute une catégorie, si le nom est valide et pas déjà utilisé.
     * @param category la catégorie remplie dans le formulaire
     * @param bindingResult le carnet des erreurs de validation
     * @param model le colis envoyé à la page
     * @param redirectAttributes pour passer le message de résultat
     * @return la page des catégories
     */
    @PostMapping("/save")
    public String saveCategory(@Valid @ModelAttribute("category") Category category,
        BindingResult bindingResult,
        Model model,
        RedirectAttributes redirectAttributes) {
        // Erreur de FORMAT : nom vide ou trop court
        if (bindingResult.hasErrors()) {
            model.addAttribute("categories", categoryService.getAllCategories());
            return "categories";
        }
        // Erreur de RÈGLE MÉTIER : nom déjà utilisé
        try {
            categoryService.saveCategory(category);
            redirectAttributes.addFlashAttribute("success", "Catégorie ajoutée");
        } catch (CategoryException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/categories";
    }

    /**
     * Supprime une catégorie, si elle existe et ne contient aucune tâche.
     * @param id l'identifiant de la catégorie à supprimer
     * @param redirectAttributes pour passer le message de résultat
     * @return la redirection vers la page des catégories
     */
    @GetMapping("/delete")
    public String deleteCategory(@RequestParam Long id, RedirectAttributes redirectAttributes) {
        try {
            categoryService.deleteCategory(id);
            redirectAttributes.addFlashAttribute("success", "Catégorie supprimée");
        } catch (CategoryNotFoundException | CategoryException e) { //La barre | veut dire « ou » donc si l'une ou l'autre arrive, fais la même chose : afficher son message
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/categories";
    }
}