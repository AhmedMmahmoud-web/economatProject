package com.snim.economat.service.criteria;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Objects;
import java.util.function.BiFunction;
import java.util.function.Function;
import org.assertj.core.api.Condition;
import org.junit.jupiter.api.Test;

class LigneCommandeCriteriaTest {

    @Test
    void newLigneCommandeCriteriaHasAllFiltersNullTest() {
        var ligneCommandeCriteria = new LigneCommandeCriteria();
        assertThat(ligneCommandeCriteria).is(criteriaFiltersAre(Objects::isNull));
    }

    @Test
    void ligneCommandeCriteriaFluentMethodsCreatesFiltersTest() {
        var ligneCommandeCriteria = new LigneCommandeCriteria();

        setAllFilters(ligneCommandeCriteria);

        assertThat(ligneCommandeCriteria).is(criteriaFiltersAre(Objects::nonNull));
    }

    @Test
    void ligneCommandeCriteriaCopyCreatesNullFilterTest() {
        var ligneCommandeCriteria = new LigneCommandeCriteria();
        var copy = ligneCommandeCriteria.copy();

        assertThat(ligneCommandeCriteria).satisfies(
            criteria ->
                assertThat(criteria).is(
                    copyFiltersAre(copy, (a, b) -> (a == null || a instanceof Boolean) ? a == b : (a != b && a.equals(b)))
                ),
            criteria -> assertThat(criteria).isEqualTo(copy),
            criteria -> assertThat(criteria).hasSameHashCodeAs(copy)
        );

        assertThat(copy).satisfies(
            criteria -> assertThat(criteria).is(criteriaFiltersAre(Objects::isNull)),
            criteria -> assertThat(criteria).isEqualTo(ligneCommandeCriteria)
        );
    }

    @Test
    void ligneCommandeCriteriaCopyDuplicatesEveryExistingFilterTest() {
        var ligneCommandeCriteria = new LigneCommandeCriteria();
        setAllFilters(ligneCommandeCriteria);

        var copy = ligneCommandeCriteria.copy();

        assertThat(ligneCommandeCriteria).satisfies(
            criteria ->
                assertThat(criteria).is(
                    copyFiltersAre(copy, (a, b) -> (a == null || a instanceof Boolean) ? a == b : (a != b && a.equals(b)))
                ),
            criteria -> assertThat(criteria).isEqualTo(copy),
            criteria -> assertThat(criteria).hasSameHashCodeAs(copy)
        );

        assertThat(copy).satisfies(
            criteria -> assertThat(criteria).is(criteriaFiltersAre(Objects::nonNull)),
            criteria -> assertThat(criteria).isEqualTo(ligneCommandeCriteria)
        );
    }

    @Test
    void toStringVerifier() {
        var ligneCommandeCriteria = new LigneCommandeCriteria();

        assertThat(ligneCommandeCriteria).hasToString("LigneCommandeCriteria{}");
    }

    private static void setAllFilters(LigneCommandeCriteria ligneCommandeCriteria) {
        ligneCommandeCriteria.id();
        ligneCommandeCriteria.quantite();
        ligneCommandeCriteria.prixUnitaire();
        ligneCommandeCriteria.montantLigne();
        ligneCommandeCriteria.commandeId();
        ligneCommandeCriteria.produitId();
        ligneCommandeCriteria.distinct();
    }

    private static Condition<LigneCommandeCriteria> criteriaFiltersAre(Function<Object, Boolean> condition) {
        return new Condition<>(
            criteria ->
                condition.apply(criteria.getId()) &&
                condition.apply(criteria.getQuantite()) &&
                condition.apply(criteria.getPrixUnitaire()) &&
                condition.apply(criteria.getMontantLigne()) &&
                condition.apply(criteria.getCommandeId()) &&
                condition.apply(criteria.getProduitId()) &&
                condition.apply(criteria.getDistinct()),
            "every filter matches"
        );
    }

    private static Condition<LigneCommandeCriteria> copyFiltersAre(
        LigneCommandeCriteria copy,
        BiFunction<Object, Object, Boolean> condition
    ) {
        return new Condition<>(
            criteria ->
                condition.apply(criteria.getId(), copy.getId()) &&
                condition.apply(criteria.getQuantite(), copy.getQuantite()) &&
                condition.apply(criteria.getPrixUnitaire(), copy.getPrixUnitaire()) &&
                condition.apply(criteria.getMontantLigne(), copy.getMontantLigne()) &&
                condition.apply(criteria.getCommandeId(), copy.getCommandeId()) &&
                condition.apply(criteria.getProduitId(), copy.getProduitId()) &&
                condition.apply(criteria.getDistinct(), copy.getDistinct()),
            "every filter matches"
        );
    }
}
