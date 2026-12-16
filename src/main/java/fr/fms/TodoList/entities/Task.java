package fr.fms.TodoList.entities;

import java.time.LocalDate;

import org.springframework.format.annotation.DateTimeFormat;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * Une tâche à réaliser avant sa date d'échéance.
 * Elle appartient obligatoirement à une catégorie.
 */
@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Task {
    /** Identifiant, généré automatiquement par la base. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Nom de la tâche : obligatoire, de 2 à 100 caractères. */
    @NotBlank(message = "Le nom est obligatoire")
    @Size(min = 2, max = 100, message = "Le nom doit faire entre 2 et 100 caractères")
    private String name;

    /** Description facultative : 500 caractères maximum. */
    @Size(max = 500, message = "La description ne doit pas dépasser 500 caractères")
    private String description;

    /** Date d'échéance : le jour où la tâche doit être réalisée. */
    @NotNull(message = "La date d'échéance est obligatoire")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate dueDate;

    /** true si la tâche est urgente, false sinon. */
    private boolean urgent;

    /** État d'avancement, enregistré en texte to do, in progress et done*/
    @NotNull
    @Enumerated(EnumType.STRING)
    private Status status = Status.TODO;

    /** Catégorie de la tâche (obligatoire). Plusieurs tâches pour une catégorie : colonne category_id. */
    @NotNull(message = "La catégorie est obligatoire")
    @ManyToOne
    @ToString.Exclude
    private Category category;

}

