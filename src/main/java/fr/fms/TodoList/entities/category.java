package fr.fms.TodoList.entities;

import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Entity;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import jakarta.persistence.Column;
import jakarta.persistence.OneToMany;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;


/** Catégorie permettant de classer les tâches (Travail, Perso, Courses, etc…) */
@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Category {

     /** Identifiant, généré automatiquement par la base. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Le nom est obligatoire")
    @Size(min = 2, max = 100, message = "Le nom doit faire entre 2 et 100 caractères")
    @Column(unique = true)
    private String name;

    @OneToMany(mappedBy = "category") //nom exact de l'attribut dans Task
    @ToString.Exclude
    private List<Task> tasks;

}
