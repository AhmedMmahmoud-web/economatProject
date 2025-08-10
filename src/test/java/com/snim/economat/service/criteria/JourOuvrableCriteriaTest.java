package com.snim.economat.service.criteria;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Objects;
import java.util.function.BiFunction;
import java.util.function.Function;
import org.assertj.core.api.Condition;
import org.junit.jupiter.api.Test;

class JourOuvrableCriteriaTest {

    @Test
    void newJourOuvrableCriteriaHasAllFiltersNullTest() {
        var jourOuvrableCriteria = new JourOuvrableCriteria();
        assertThat(jourOuvrableCriteria).is(criteriaFiltersAre(Objects::isNull));
    }

    @Test
    void jourOuvrableCriteriaFluentMethodsCreatesFiltersTest() {
        var jourOuvrableCriteria = new JourOuvrableCriteria();

        setAllFilters(jourOuvrableCriteria);

        assertThat(jourOuvrableCriteria).is(criteriaFiltersAre(Objects::nonNull));
    }

    @Test
    void jourOuvrableCriteriaCopyCreatesNullFilterTest() {
        var jourOuvrableCriteria = new JourOuvrableCriteria();
        var copy = jourOuvrableCriteria.copy();

        assertThat(jourOuvrableCriteria).satisfies(
            criteria ->
                assertThat(criteria).is(
                    copyFiltersAre(copy, (a, b) -> (a == null || a instanceof Boolean) ? a == b : (a != b && a.equals(b)))
                ),
            criteria -> assertThat(criteria).isEqualTo(copy),
            criteria -> assertThat(criteria).hasSameHashCodeAs(copy)
        );

        assertThat(copy).satisfies(
            criteria -> assertThat(criteria).is(criteriaFiltersAre(Objects::isNull)),
            criteria -> assertThat(criteria).isEqualTo(jourOuvrableCriteria)
        );
    }

    @Test
    void jourOuvrableCriteriaCopyDuplicatesEveryExistingFilterTest() {
        var jourOuvrableCriteria = new JourOuvrableCriteria();
        setAllFilters(jourOuvrableCriteria);

        var copy = jourOuvrableCriteria.copy();

        assertThat(jourOuvrableCriteria).satisfies(
            criteria ->
                assertThat(criteria).is(
                    copyFiltersAre(copy, (a, b) -> (a == null || a instanceof Boolean) ? a == b : (a != b && a.equals(b)))
                ),
            criteria -> assertThat(criteria).isEqualTo(copy),
            criteria -> assertThat(criteria).hasSameHashCodeAs(copy)
        );

        assertThat(copy).satisfies(
            criteria -> assertThat(criteria).is(criteriaFiltersAre(Objects::nonNull)),
            criteria -> assertThat(criteria).isEqualTo(jourOuvrableCriteria)
        );
    }

    @Test
    void toStringVerifier() {
        var jourOuvrableCriteria = new JourOuvrableCriteria();

        assertThat(jourOuvrableCriteria).hasToString("JourOuvrableCriteria{}");
    }

    private static void setAllFilters(JourOuvrableCriteria jourOuvrableCriteria) {
        jourOuvrableCriteria.id();
        jourOuvrableCriteria.mois();
        jourOuvrableCriteria.annee();
        jourOuvrableCriteria.joursOuvrables();
        jourOuvrableCriteria.date();
        jourOuvrableCriteria.distinct();
    }

    private static Condition<JourOuvrableCriteria> criteriaFiltersAre(Function<Object, Boolean> condition) {
        return new Condition<>(
            criteria ->
                condition.apply(criteria.getId()) &&
                condition.apply(criteria.getMois()) &&
                condition.apply(criteria.getAnnee()) &&
                condition.apply(criteria.getJoursOuvrables()) &&
                condition.apply(criteria.getDate()) &&
                condition.apply(criteria.getDistinct()),
            "every filter matches"
        );
    }

    private static Condition<JourOuvrableCriteria> copyFiltersAre(
        JourOuvrableCriteria copy,
        BiFunction<Object, Object, Boolean> condition
    ) {
        return new Condition<>(
            criteria ->
                condition.apply(criteria.getId(), copy.getId()) &&
                condition.apply(criteria.getMois(), copy.getMois()) &&
                condition.apply(criteria.getAnnee(), copy.getAnnee()) &&
                condition.apply(criteria.getJoursOuvrables(), copy.getJoursOuvrables()) &&
                condition.apply(criteria.getDate(), copy.getDate()) &&
                condition.apply(criteria.getDistinct(), copy.getDistinct()),
            "every filter matches"
        );
    }
}
