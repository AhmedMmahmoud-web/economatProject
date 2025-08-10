package com.snim.economat.service.dto;

import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.util.Objects;

/**
 * A DTO for the {@link com.snim.economat.domain.Population} entity.
 */
@SuppressWarnings("common-java:DuplicatedBlocks")
public class PopulationDTO implements Serializable {

    private Long id;

    @NotNull
    private String nom;

    private String description;

    @NotNull
    @Min(value = 0)
    private Integer quotaMensuel;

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

    public Integer getQuotaMensuel() {
        return quotaMensuel;
    }

    public void setQuotaMensuel(Integer quotaMensuel) {
        this.quotaMensuel = quotaMensuel;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof PopulationDTO)) {
            return false;
        }

        PopulationDTO populationDTO = (PopulationDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, populationDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "PopulationDTO{" +
            "id=" + getId() +
            ", nom='" + getNom() + "'" +
            ", description='" + getDescription() + "'" +
            ", quotaMensuel=" + getQuotaMensuel() +
            "}";
    }
}
