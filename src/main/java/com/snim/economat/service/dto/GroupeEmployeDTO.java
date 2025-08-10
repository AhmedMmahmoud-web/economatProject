package com.snim.economat.service.dto;

import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.util.Objects;

/**
 * A DTO for the {@link com.snim.economat.domain.GroupeEmploye} entity.
 */
@SuppressWarnings("common-java:DuplicatedBlocks")
public class GroupeEmployeDTO implements Serializable {

    private Long id;

    @NotNull
    private String nom;

    private String description;

    @NotNull
    @Min(value = 1)
    private Integer ordreDistribution;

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

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Integer getOrdreDistribution() {
        return ordreDistribution;
    }

    public void setOrdreDistribution(Integer ordreDistribution) {
        this.ordreDistribution = ordreDistribution;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof GroupeEmployeDTO)) {
            return false;
        }

        GroupeEmployeDTO groupeEmployeDTO = (GroupeEmployeDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, groupeEmployeDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "GroupeEmployeDTO{" +
            "id=" + getId() +
            ", nom='" + getNom() + "'" +
            ", description='" + getDescription() + "'" +
            ", ordreDistribution=" + getOrdreDistribution() +
            "}";
    }
}
