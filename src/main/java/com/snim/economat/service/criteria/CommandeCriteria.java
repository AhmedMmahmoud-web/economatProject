package com.snim.economat.service.criteria;

import java.io.Serializable;
import java.util.Objects;
import java.util.Optional;
import org.springdoc.core.annotations.ParameterObject;
import tech.jhipster.service.Criteria;
import tech.jhipster.service.filter.*;

/**
 * Criteria class for the {@link com.snim.economat.domain.Commande} entity. This class is used
 * in {@link com.snim.economat.web.rest.CommandeResource} to receive all the possible filtering options from
 * the Http GET request parameters.
 * For example the following could be a valid request:
 * {@code /commandes?id.greaterThan=5&attr1.contains=something&attr2.specified=false}
 * As Spring is unable to properly convert the types, unless specific {@link Filter} class are used, we need to use
 * fix type specific filters.
 */
@ParameterObject
@SuppressWarnings("common-java:DuplicatedBlocks")
public class CommandeCriteria implements Serializable, Criteria {

    private static final long serialVersionUID = 1L;

    private LongFilter id;

    private StringFilter numeroCommande;

    private LocalDateFilter dateCommande;

    private BigDecimalFilter montantTotal;

    private LongFilter employeeId;

    private Boolean distinct;

    public CommandeCriteria() {}

    public CommandeCriteria(CommandeCriteria other) {
        this.id = other.optionalId().map(LongFilter::copy).orElse(null);
        this.numeroCommande = other.optionalNumeroCommande().map(StringFilter::copy).orElse(null);
        this.dateCommande = other.optionalDateCommande().map(LocalDateFilter::copy).orElse(null);
        this.montantTotal = other.optionalMontantTotal().map(BigDecimalFilter::copy).orElse(null);
        this.employeeId = other.optionalEmployeeId().map(LongFilter::copy).orElse(null);
        this.distinct = other.distinct;
    }

    @Override
    public CommandeCriteria copy() {
        return new CommandeCriteria(this);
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

    public StringFilter getNumeroCommande() {
        return numeroCommande;
    }

    public Optional<StringFilter> optionalNumeroCommande() {
        return Optional.ofNullable(numeroCommande);
    }

    public StringFilter numeroCommande() {
        if (numeroCommande == null) {
            setNumeroCommande(new StringFilter());
        }
        return numeroCommande;
    }

    public void setNumeroCommande(StringFilter numeroCommande) {
        this.numeroCommande = numeroCommande;
    }

    public LocalDateFilter getDateCommande() {
        return dateCommande;
    }

    public Optional<LocalDateFilter> optionalDateCommande() {
        return Optional.ofNullable(dateCommande);
    }

    public LocalDateFilter dateCommande() {
        if (dateCommande == null) {
            setDateCommande(new LocalDateFilter());
        }
        return dateCommande;
    }

    public void setDateCommande(LocalDateFilter dateCommande) {
        this.dateCommande = dateCommande;
    }

    public BigDecimalFilter getMontantTotal() {
        return montantTotal;
    }

    public Optional<BigDecimalFilter> optionalMontantTotal() {
        return Optional.ofNullable(montantTotal);
    }

    public BigDecimalFilter montantTotal() {
        if (montantTotal == null) {
            setMontantTotal(new BigDecimalFilter());
        }
        return montantTotal;
    }

    public void setMontantTotal(BigDecimalFilter montantTotal) {
        this.montantTotal = montantTotal;
    }

    public LongFilter getEmployeeId() {
        return employeeId;
    }

    public Optional<LongFilter> optionalEmployeeId() {
        return Optional.ofNullable(employeeId);
    }

    public LongFilter employeeId() {
        if (employeeId == null) {
            setEmployeeId(new LongFilter());
        }
        return employeeId;
    }

    public void setEmployeeId(LongFilter employeeId) {
        this.employeeId = employeeId;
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
        final CommandeCriteria that = (CommandeCriteria) o;
        return (
            Objects.equals(id, that.id) &&
            Objects.equals(numeroCommande, that.numeroCommande) &&
            Objects.equals(dateCommande, that.dateCommande) &&
            Objects.equals(montantTotal, that.montantTotal) &&
            Objects.equals(employeeId, that.employeeId) &&
            Objects.equals(distinct, that.distinct)
        );
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, numeroCommande, dateCommande, montantTotal, employeeId, distinct);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "CommandeCriteria{" +
            optionalId().map(f -> "id=" + f + ", ").orElse("") +
            optionalNumeroCommande().map(f -> "numeroCommande=" + f + ", ").orElse("") +
            optionalDateCommande().map(f -> "dateCommande=" + f + ", ").orElse("") +
            optionalMontantTotal().map(f -> "montantTotal=" + f + ", ").orElse("") +
            optionalEmployeeId().map(f -> "employeeId=" + f + ", ").orElse("") +
            optionalDistinct().map(f -> "distinct=" + f + ", ").orElse("") +
        "}";
    }
}
