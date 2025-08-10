package com.snim.economat.service.dto;

import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.time.LocalDate;
import java.util.Objects;

/**
 * A DTO for the {@link com.snim.economat.domain.JourOuvrable} entity.
 */
@SuppressWarnings("common-java:DuplicatedBlocks")
public class JourOuvrableDTO implements Serializable {

    private Long id;

    @NotNull
    @Min(value = 1)
    @Max(value = 12)
    private Integer mois;

    @NotNull
    @Min(value = 2020)
    private Integer annee;

    @NotNull
    private String joursOuvrables;

    @NotNull
    private LocalDate date;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Integer getMois() {
        return mois;
    }

    public void setMois(Integer mois) {
        this.mois = mois;
    }

    public Integer getAnnee() {
        return annee;
    }

    public void setAnnee(Integer annee) {
        this.annee = annee;
    }

    public String getJoursOuvrables() {
        return joursOuvrables;
    }

    public void setJoursOuvrables(String joursOuvrables) {
        this.joursOuvrables = joursOuvrables;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof JourOuvrableDTO)) {
            return false;
        }

        JourOuvrableDTO jourOuvrableDTO = (JourOuvrableDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, jourOuvrableDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "JourOuvrableDTO{" +
            "id=" + getId() +
            ", mois=" + getMois() +
            ", annee=" + getAnnee() +
            ", joursOuvrables='" + getJoursOuvrables() + "'" +
            ", date='" + getDate() + "'" +
            "}";
    }
}
