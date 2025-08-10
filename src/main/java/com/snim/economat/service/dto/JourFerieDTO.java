package com.snim.economat.service.dto;

import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.time.LocalDate;
import java.util.Objects;

/**
 * A DTO for the {@link com.snim.economat.domain.JourFerie} entity.
 */
@SuppressWarnings("common-java:DuplicatedBlocks")
public class JourFerieDTO implements Serializable {

    private Long id;

    @NotNull
    private String nom;

    @NotNull
    private LocalDate date;

    @NotNull
    private Boolean recurrent;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public Boolean getRecurrent() {
        return recurrent;
    }

    public void setRecurrent(Boolean recurrent) {
        this.recurrent = recurrent;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof JourFerieDTO)) {
            return false;
        }

        JourFerieDTO jourFerieDTO = (JourFerieDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, jourFerieDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "JourFerieDTO{" +
            "id=" + getId() +
            ", nom='" + getNom() + "'" +
            ", date='" + getDate() + "'" +
            ", recurrent='" + getRecurrent() + "'" +
            "}";
    }
}
