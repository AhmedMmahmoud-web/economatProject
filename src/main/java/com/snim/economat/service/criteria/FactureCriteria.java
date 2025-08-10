package com.snim.economat.service.criteria;

import java.io.Serializable;
import java.util.Objects;
import java.util.Optional;
import org.springdoc.core.annotations.ParameterObject;
import tech.jhipster.service.Criteria;
import tech.jhipster.service.filter.*;

/**
 * Criteria class for the {@link com.snim.economat.domain.Facture} entity. This class is used
 * in {@link com.snim.economat.web.rest.FactureResource} to receive all the possible filtering options from
 * the Http GET request parameters.
 * For example the following could be a valid request:
 * {@code /factures?id.greaterThan=5&attr1.contains=something&attr2.specified=false}
 * As Spring is unable to properly convert the types, unless specific {@link Filter} class are used, we need to use
 * fix type specific filters.
 */
@ParameterObject
@SuppressWarnings("common-java:DuplicatedBlocks")
public class FactureCriteria implements Serializable, Criteria {

    private static final long serialVersionUID = 1L;

    private LongFilter id;

    private StringFilter numeroFacture;

    private LocalDateFilter dateFacture;

    private BigDecimalFilter montantHT;

    private BigDecimalFilter montantTTC;

    private BigDecimalFilter tauxTVA;

    private LongFilter commandeId;

    private Boolean distinct;

    public FactureCriteria() {}

    public FactureCriteria(FactureCriteria other) {
        this.id = other.optionalId().map(LongFilter::copy).orElse(null);
        this.numeroFacture = other.optionalNumeroFacture().map(StringFilter::copy).orElse(null);
        this.dateFacture = other.optionalDateFacture().map(LocalDateFilter::copy).orElse(null);
        this.montantHT = other.optionalMontantHT().map(BigDecimalFilter::copy).orElse(null);
        this.montantTTC = other.optionalMontantTTC().map(BigDecimalFilter::copy).orElse(null);
        this.tauxTVA = other.optionalTauxTVA().map(BigDecimalFilter::copy).orElse(null);
        this.commandeId = other.optionalCommandeId().map(LongFilter::copy).orElse(null);
        this.distinct = other.distinct;
    }

    @Override
    public FactureCriteria copy() {
        return new FactureCriteria(this);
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

    public StringFilter getNumeroFacture() {
        return numeroFacture;
    }

    public Optional<StringFilter> optionalNumeroFacture() {
        return Optional.ofNullable(numeroFacture);
    }

    public StringFilter numeroFacture() {
        if (numeroFacture == null) {
            setNumeroFacture(new StringFilter());
        }
        return numeroFacture;
    }

    public void setNumeroFacture(StringFilter numeroFacture) {
        this.numeroFacture = numeroFacture;
    }

    public LocalDateFilter getDateFacture() {
        return dateFacture;
    }

    public Optional<LocalDateFilter> optionalDateFacture() {
        return Optional.ofNullable(dateFacture);
    }

    public LocalDateFilter dateFacture() {
        if (dateFacture == null) {
            setDateFacture(new LocalDateFilter());
        }
        return dateFacture;
    }

    public void setDateFacture(LocalDateFilter dateFacture) {
        this.dateFacture = dateFacture;
    }

    public BigDecimalFilter getMontantHT() {
        return montantHT;
    }

    public Optional<BigDecimalFilter> optionalMontantHT() {
        return Optional.ofNullable(montantHT);
    }

    public BigDecimalFilter montantHT() {
        if (montantHT == null) {
            setMontantHT(new BigDecimalFilter());
        }
        return montantHT;
    }

    public void setMontantHT(BigDecimalFilter montantHT) {
        this.montantHT = montantHT;
    }

    public BigDecimalFilter getMontantTTC() {
        return montantTTC;
    }

    public Optional<BigDecimalFilter> optionalMontantTTC() {
        return Optional.ofNullable(montantTTC);
    }

    public BigDecimalFilter montantTTC() {
        if (montantTTC == null) {
            setMontantTTC(new BigDecimalFilter());
        }
        return montantTTC;
    }

    public void setMontantTTC(BigDecimalFilter montantTTC) {
        this.montantTTC = montantTTC;
    }

    public BigDecimalFilter getTauxTVA() {
        return tauxTVA;
    }

    public Optional<BigDecimalFilter> optionalTauxTVA() {
        return Optional.ofNullable(tauxTVA);
    }

    public BigDecimalFilter tauxTVA() {
        if (tauxTVA == null) {
            setTauxTVA(new BigDecimalFilter());
        }
        return tauxTVA;
    }

    public void setTauxTVA(BigDecimalFilter tauxTVA) {
        this.tauxTVA = tauxTVA;
    }

    public LongFilter getCommandeId() {
        return commandeId;
    }

    public Optional<LongFilter> optionalCommandeId() {
        return Optional.ofNullable(commandeId);
    }

    public LongFilter commandeId() {
        if (commandeId == null) {
            setCommandeId(new LongFilter());
        }
        return commandeId;
    }

    public void setCommandeId(LongFilter commandeId) {
        this.commandeId = commandeId;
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
        final FactureCriteria that = (FactureCriteria) o;
        return (
            Objects.equals(id, that.id) &&
            Objects.equals(numeroFacture, that.numeroFacture) &&
            Objects.equals(dateFacture, that.dateFacture) &&
            Objects.equals(montantHT, that.montantHT) &&
            Objects.equals(montantTTC, that.montantTTC) &&
            Objects.equals(tauxTVA, that.tauxTVA) &&
            Objects.equals(commandeId, that.commandeId) &&
            Objects.equals(distinct, that.distinct)
        );
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, numeroFacture, dateFacture, montantHT, montantTTC, tauxTVA, commandeId, distinct);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "FactureCriteria{" +
            optionalId().map(f -> "id=" + f + ", ").orElse("") +
            optionalNumeroFacture().map(f -> "numeroFacture=" + f + ", ").orElse("") +
            optionalDateFacture().map(f -> "dateFacture=" + f + ", ").orElse("") +
            optionalMontantHT().map(f -> "montantHT=" + f + ", ").orElse("") +
            optionalMontantTTC().map(f -> "montantTTC=" + f + ", ").orElse("") +
            optionalTauxTVA().map(f -> "tauxTVA=" + f + ", ").orElse("") +
            optionalCommandeId().map(f -> "commandeId=" + f + ", ").orElse("") +
            optionalDistinct().map(f -> "distinct=" + f + ", ").orElse("") +
        "}";
    }
}
