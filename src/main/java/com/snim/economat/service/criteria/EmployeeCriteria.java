package com.snim.economat.service.criteria;

import java.io.Serializable;
import java.util.Objects;
import java.util.Optional;
import org.springdoc.core.annotations.ParameterObject;
import tech.jhipster.service.Criteria;
import tech.jhipster.service.filter.*;

/**
 * Criteria class for the {@link com.snim.economat.domain.Employee} entity. This class is used
 * in {@link com.snim.economat.web.rest.EmployeeResource} to receive all the possible filtering options from
 * the Http GET request parameters.
 * For example the following could be a valid request:
 * {@code /employees?id.greaterThan=5&attr1.contains=something&attr2.specified=false}
 * As Spring is unable to properly convert the types, unless specific {@link Filter} class are used, we need to use
 * fix type specific filters.
 */
@ParameterObject
@SuppressWarnings("common-java:DuplicatedBlocks")
public class EmployeeCriteria implements Serializable, Criteria {

    private static final long serialVersionUID = 1L;

    private LongFilter id;

    private StringFilter nom;

    private StringFilter prenom;

    private StringFilter email;

    private IntegerFilter matricule;

    private IntegerFilter tel;

    private LongFilter populationId;

    private LongFilter groupeId;

    private Boolean distinct;

    public EmployeeCriteria() {}

    public EmployeeCriteria(EmployeeCriteria other) {
        this.id = other.optionalId().map(LongFilter::copy).orElse(null);
        this.nom = other.optionalNom().map(StringFilter::copy).orElse(null);
        this.prenom = other.optionalPrenom().map(StringFilter::copy).orElse(null);
        this.email = other.optionalEmail().map(StringFilter::copy).orElse(null);
        this.matricule = other.optionalMatricule().map(IntegerFilter::copy).orElse(null);
        this.tel = other.optionalTel().map(IntegerFilter::copy).orElse(null);
        this.populationId = other.optionalPopulationId().map(LongFilter::copy).orElse(null);
        this.groupeId = other.optionalGroupeId().map(LongFilter::copy).orElse(null);
        this.distinct = other.distinct;
    }

    @Override
    public EmployeeCriteria copy() {
        return new EmployeeCriteria(this);
    }

    public LongFilter getId() {
        return id;
    }

    public Optional<LongFilter> optionalId() {
        return Optional.ofNullable(id);
    }

    public LongFilter id() {
        if (id == null) {
            setId(new LongFilter());
        }
        return id;
    }

    public void setId(LongFilter id) {
        this.id = id;
    }

    public StringFilter getNom() {
        return nom;
    }

    public Optional<StringFilter> optionalNom() {
        return Optional.ofNullable(nom);
    }

    public StringFilter nom() {
        if (nom == null) {
            setNom(new StringFilter());
        }
        return nom;
    }

    public void setNom(StringFilter nom) {
        this.nom = nom;
    }

    public StringFilter getPrenom() {
        return prenom;
    }

    public Optional<StringFilter> optionalPrenom() {
        return Optional.ofNullable(prenom);
    }

    public StringFilter prenom() {
        if (prenom == null) {
            setPrenom(new StringFilter());
        }
        return prenom;
    }

    public void setPrenom(StringFilter prenom) {
        this.prenom = prenom;
    }

    public StringFilter getEmail() {
        return email;
    }

    public Optional<StringFilter> optionalEmail() {
        return Optional.ofNullable(email);
    }

    public StringFilter email() {
        if (email == null) {
            setEmail(new StringFilter());
        }
        return email;
    }

    public void setEmail(StringFilter email) {
        this.email = email;
    }

    public IntegerFilter getMatricule() {
        return matricule;
    }

    public Optional<IntegerFilter> optionalMatricule() {
        return Optional.ofNullable(matricule);
    }

    public IntegerFilter matricule() {
        if (matricule == null) {
            setMatricule(new IntegerFilter());
        }
        return matricule;
    }

    public void setMatricule(IntegerFilter matricule) {
        this.matricule = matricule;
    }

    public IntegerFilter getTel() {
        return tel;
    }

    public Optional<IntegerFilter> optionalTel() {
        return Optional.ofNullable(tel);
    }

    public IntegerFilter tel() {
        if (tel == null) {
            setTel(new IntegerFilter());
        }
        return tel;
    }

    public void setTel(IntegerFilter tel) {
        this.tel = tel;
    }

    public LongFilter getPopulationId() {
        return populationId;
    }

    public Optional<LongFilter> optionalPopulationId() {
        return Optional.ofNullable(populationId);
    }

    public LongFilter populationId() {
        if (populationId == null) {
            setPopulationId(new LongFilter());
        }
        return populationId;
    }

    public void setPopulationId(LongFilter populationId) {
        this.populationId = populationId;
    }

    public LongFilter getGroupeId() {
        return groupeId;
    }

    public Optional<LongFilter> optionalGroupeId() {
        return Optional.ofNullable(groupeId);
    }

    public LongFilter groupeId() {
        if (groupeId == null) {
            setGroupeId(new LongFilter());
        }
        return groupeId;
    }

    public void setGroupeId(LongFilter groupeId) {
        this.groupeId = groupeId;
    }

    public Boolean getDistinct() {
        return distinct;
    }

    public Optional<Boolean> optionalDistinct() {
        return Optional.ofNullable(distinct);
    }

    public Boolean distinct() {
        if (distinct == null) {
            setDistinct(true);
        }
        return distinct;
    }

    public void setDistinct(Boolean distinct) {
        this.distinct = distinct;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        final EmployeeCriteria that = (EmployeeCriteria) o;
        return (
            Objects.equals(id, that.id) &&
            Objects.equals(nom, that.nom) &&
            Objects.equals(prenom, that.prenom) &&
            Objects.equals(email, that.email) &&
            Objects.equals(matricule, that.matricule) &&
            Objects.equals(tel, that.tel) &&
            Objects.equals(populationId, that.populationId) &&
            Objects.equals(groupeId, that.groupeId) &&
            Objects.equals(distinct, that.distinct)
        );
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, nom, prenom, email, matricule, tel, populationId, groupeId, distinct);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "EmployeeCriteria{" +
            optionalId().map(f -> "id=" + f + ", ").orElse("") +
            optionalNom().map(f -> "nom=" + f + ", ").orElse("") +
            optionalPrenom().map(f -> "prenom=" + f + ", ").orElse("") +
            optionalEmail().map(f -> "email=" + f + ", ").orElse("") +
            optionalMatricule().map(f -> "matricule=" + f + ", ").orElse("") +
            optionalTel().map(f -> "tel=" + f + ", ").orElse("") +
            optionalPopulationId().map(f -> "populationId=" + f + ", ").orElse("") +
            optionalGroupeId().map(f -> "groupeId=" + f + ", ").orElse("") +
            optionalDistinct().map(f -> "distinct=" + f + ", ").orElse("") +
        "}";
    }
}
