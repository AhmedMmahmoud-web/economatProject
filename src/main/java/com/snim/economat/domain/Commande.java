package com.snim.economat.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

/**
 * A Commande.
 */
@Entity
@Table(name = "commande")
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
@org.springframework.data.elasticsearch.annotations.Document(indexName = "commande")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class Commande implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @NotNull
    @Column(name = "numero_commande", nullable = false, unique = true)
    @org.springframework.data.elasticsearch.annotations.Field(type = org.springframework.data.elasticsearch.annotations.FieldType.Text)
    private String numeroCommande;

    @NotNull
    @Column(name = "date_commande", nullable = false)
    private LocalDate dateCommande;

    @NotNull
    @DecimalMin(value = "0")
    @Column(name = "montant_total", precision = 21, scale = 2, nullable = false)
    private BigDecimal montantTotal;

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnoreProperties(value = { "population", "groupe" }, allowSetters = true)
    private Employee employee;

    @OneToMany(mappedBy = "commande", cascade = CascadeType.ALL, orphanRemoval = true)
    @Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
    @JsonIgnoreProperties(value = { "commande" }, allowSetters = true)
    private Set<LigneCommande> lignes = new HashSet<>();

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public Commande id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNumeroCommande() {
        return this.numeroCommande;
    }

    public Commande numeroCommande(String numeroCommande) {
        this.setNumeroCommande(numeroCommande);
        return this;
    }

    public void setNumeroCommande(String numeroCommande) {
        this.numeroCommande = numeroCommande;
    }

    public LocalDate getDateCommande() {
        return this.dateCommande;
    }

    public Commande dateCommande(LocalDate dateCommande) {
        this.setDateCommande(dateCommande);
        return this;
    }

    public void setDateCommande(LocalDate dateCommande) {
        this.dateCommande = dateCommande;
    }

    public BigDecimal getMontantTotal() {
        return this.montantTotal;
    }

    public Commande montantTotal(BigDecimal montantTotal) {
        this.setMontantTotal(montantTotal);
        return this;
    }

    public void setMontantTotal(BigDecimal montantTotal) {
        this.montantTotal = montantTotal;
    }

    public Employee getEmployee() {
        return this.employee;
    }

    public void setEmployee(Employee employee) {
        this.employee = employee;
    }

    public Commande employee(Employee employee) {
        this.setEmployee(employee);
        return this;
    }

    public Set<LigneCommande> getLignes() {
        return this.lignes;
    }

    public void setLignes(Set<LigneCommande> lignes) {
        if (this.lignes != null) {
            this.lignes.forEach(i -> i.setCommande(null));
        }
        if (lignes != null) {
            lignes.forEach(i -> i.setCommande(this));
        }
        this.lignes = lignes;
    }

    public Commande addLigne(LigneCommande ligne) {
        this.lignes.add(ligne);
        ligne.setCommande(this);
        return this;
    }

    public Commande removeLigne(LigneCommande ligne) {
        this.lignes.remove(ligne);
        ligne.setCommande(null);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Commande)) {
            return false;
        }
        return getId() != null && getId().equals(((Commande) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "Commande{" +
            "id=" + getId() +
            ", numeroCommande='" + getNumeroCommande() + "'" +
            ", dateCommande='" + getDateCommande() + "'" +
            ", montantTotal=" + getMontantTotal() +
            "}";
    }
}
