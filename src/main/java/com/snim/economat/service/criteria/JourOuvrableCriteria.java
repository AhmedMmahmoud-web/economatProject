package com.snim.economat.service.criteria;

import java.io.Serializable;
import java.util.Objects;
import java.util.Optional;
import org.springdoc.core.annotations.ParameterObject;
import tech.jhipster.service.Criteria;
import tech.jhipster.service.filter.*;

/**
 * Criteria class for the {@link com.snim.economat.domain.JourOuvrable} entity. This class is used
 * in {@link com.snim.economat.web.rest.JourOuvrableResource} to receive all the possible filtering options from
 * the Http GET request parameters.
 * For example the following could be a valid request:
 * {@code /jour-ouvrables?id.greaterThan=5&attr1.contains=something&attr2.specified=false}
 * As Spring is unable to properly convert the types, unless specific {@link Filter} class are used, we need to use
 * fix type specific filters.
 */
@ParameterObject
@SuppressWarnings("common-java:DuplicatedBlocks")
public class JourOuvrableCriteria implements Serializable, Criteria {

    private static final long serialVersionUID = 1L;

    private LongFilter id;

    private IntegerFilter mois;

    private IntegerFilter annee;

    private StringFilter joursOuvrables;

    private LocalDateFilter date;

    private Boolean distinct;

    public JourOuvrableCriteria() {}

    public JourOuvrableCriteria(JourOuvrableCriteria other) {
        this.id = other.optionalId().map(LongFilter::copy).orElse(null);
        this.mois = other.optionalMois().map(IntegerFilter::copy).orElse(null);
        this.annee = other.optionalAnnee().map(IntegerFilter::copy).orElse(null);
        this.joursOuvrables = other.optionalJoursOuvrables().map(StringFilter::copy).orElse(null);
        this.date = other.optionalDate().map(LocalDateFilter::copy).orElse(null);
        this.distinct = other.distinct;
    }

    @Override
    public JourOuvrableCriteria copy() {
        return new JourOuvrableCriteria(this);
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

    public IntegerFilter getMois() {
        return mois;
    }

    public Optional<IntegerFilter> optionalMois() {
        return Optional.ofNullable(mois);
    }

    public IntegerFilter mois() {
        if (mois == null) {
            setMois(new IntegerFilter());
        }
        return mois;
    }

    public void setMois(IntegerFilter mois) {
        this.mois = mois;
    }

    public IntegerFilter getAnnee() {
        return annee;
    }

    public Optional<IntegerFilter> optionalAnnee() {
        return Optional.ofNullable(annee);
    }

    public IntegerFilter annee() {
        if (annee == null) {
            setAnnee(new IntegerFilter());
        }
        return annee;
    }

    public void setAnnee(IntegerFilter annee) {
        this.annee = annee;
    }

    public StringFilter getJoursOuvrables() {
        return joursOuvrables;
    }

    public Optional<StringFilter> optionalJoursOuvrables() {
        return Optional.ofNullable(joursOuvrables);
    }

    public StringFilter joursOuvrables() {
        if (joursOuvrables == null) {
            setJoursOuvrables(new StringFilter());
        }
        return joursOuvrables;
    }

    public void setJoursOuvrables(StringFilter joursOuvrables) {
        this.joursOuvrables = joursOuvrables;
    }

    public LocalDateFilter getDate() {
        return date;
    }

    public Optional<LocalDateFilter> optionalDate() {
        return Optional.ofNullable(date);
    }

    public LocalDateFilter date() {
        if (date == null) {
            setDate(new LocalDateFilter());
        }
        return date;
    }

    public void setDate(LocalDateFilter date) {
        this.date = date;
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
        final JourOuvrableCriteria that = (JourOuvrableCriteria) o;
        return (
            Objects.equals(id, that.id) &&
            Objects.equals(mois, that.mois) &&
            Objects.equals(annee, that.annee) &&
            Objects.equals(joursOuvrables, that.joursOuvrables) &&
            Objects.equals(date, that.date) &&
            Objects.equals(distinct, that.distinct)
        );
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, mois, annee, joursOuvrables, date, distinct);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "JourOuvrableCriteria{" +
            optionalId().map(f -> "id=" + f + ", ").orElse("") +
            optionalMois().map(f -> "mois=" + f + ", ").orElse("") +
            optionalAnnee().map(f -> "annee=" + f + ", ").orElse("") +
            optionalJoursOuvrables().map(f -> "joursOuvrables=" + f + ", ").orElse("") +
            optionalDate().map(f -> "date=" + f + ", ").orElse("") +
            optionalDistinct().map(f -> "distinct=" + f + ", ").orElse("") +
        "}";
    }
}
