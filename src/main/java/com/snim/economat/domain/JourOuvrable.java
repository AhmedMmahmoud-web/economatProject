package com.snim.economat.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.time.LocalDate;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

/**
 * A JourOuvrable.
 */
@Entity
@Table(name = "jour_ouvrable")
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
@org.springframework.data.elasticsearch.annotations.Document(indexName = "jourouvrable")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class JourOuvrable implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @NotNull
    @Min(value = 1)
    @Max(value = 12)
    @Column(name = "mois", nullable = false)
    @org.springframework.data.elasticsearch.annotations.Field(type = org.springframework.data.elasticsearch.annotations.FieldType.Integer)
    private Integer mois;

    @NotNull
    @Min(value = 2020)
    @Column(name = "annee", nullable = false)
    @org.springframework.data.elasticsearch.annotations.Field(type = org.springframework.data.elasticsearch.annotations.FieldType.Integer)
    private Integer annee;

    @NotNull
    @Column(name = "jours_ouvrables", nullable = false)
    @org.springframework.data.elasticsearch.annotations.Field(type = org.springframework.data.elasticsearch.annotations.FieldType.Text)
    private String joursOuvrables;

    @NotNull
    @Column(name = "date", nullable = false)
    private LocalDate date;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public JourOuvrable id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Integer getMois() {
        return this.mois;
    }

    public JourOuvrable mois(Integer mois) {
        this.setMois(mois);
        return this;
    }

    public void setMois(Integer mois) {
        this.mois = mois;
    }

    public Integer getAnnee() {
        return this.annee;
    }

    public JourOuvrable annee(Integer annee) {
        this.setAnnee(annee);
        return this;
    }

    public void setAnnee(Integer annee) {
        this.annee = annee;
    }

    public String getJoursOuvrables() {
        return this.joursOuvrables;
    }

    public JourOuvrable joursOuvrables(String joursOuvrables) {
        this.setJoursOuvrables(joursOuvrables);
        return this;
    }

    public void setJoursOuvrables(String joursOuvrables) {
        this.joursOuvrables = joursOuvrables;
    }

    public LocalDate getDate() {
        return this.date;
    }

    public JourOuvrable date(LocalDate date) {
        this.setDate(date);
        return this;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof JourOuvrable)) {
            return false;
        }
        return getId() != null && getId().equals(((JourOuvrable) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "JourOuvrable{" +
            "id=" + getId() +
            ", mois=" + getMois() +
            ", annee=" + getAnnee() +
            ", joursOuvrables='" + getJoursOuvrables() + "'" +
            ", date='" + getDate() + "'" +
            "}";
    }
}
