package com.snim.economat.service.criteria;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Objects;
import java.util.function.BiFunction;
import java.util.function.Function;
import org.assertj.core.api.Condition;
import org.junit.jupiter.api.Test;

class JourFerieCriteriaTest {

    @Test
    void newJourFerieCriteriaHasAllFiltersNullTest() {
        var jourFerieCriteria = new JourFerieCriteria();
        assertThat(jourFerieCriteria).is(criteriaFiltersAre(Objects::isNull));
    }

    @Test
    void jourFerieCriteriaFluentMethodsCreatesFiltersTest() {
        var jourFerieCriteria = new JourFerieCriteria();

        setAllFilters(jourFerieCriteria);

        assertThat(jourFerieCriteria).is(criteriaFiltersAre(Objects::nonNull));
    }

    @Test
    void jourFerieCriteriaCopyCreatesNullFilterTest() {
        var jourFerieCriteria = new JourFerieCriteria();
        var copy = jourFerieCriteria.copy();

        assertThat(jourFerieCriteria).satisfies(
            criteria ->
                assertThat(criteria).is(
                    copyFiltersAre(copy, (a, b) -> (a == null || a instanceof Boolean) ? a == b : (a != b && a.equals(b)))
                ),
            criteria -> assertThat(criteria).isEqualTo(copy),
            criteria -> assertThat(criteria).hasSameHashCodeAs(copy)
        );

        assertThat(copy).satisfies(
            criteria -> assertThat(criteria).is(criteriaFiltersAre(Objects::isNull)),
            criteria -> assertThat(criteria).isEqualTo(jourFerieCriteria)
        );
    }

    @Test
    void jourFerieCriteriaCopyDuplicatesEveryExistingFilterTest() {
        var jourFerieCriteria = new JourFerieCriteria();
        setAllFilters(jourFerieCriteria);

        var copy = jourFerieCriteria.copy();

        assertThat(jourFerieCriteria).satisfies(
            criteria ->
                assertThat(criteria).is(
                    copyFiltersAre(copy, (a, b) -> (a == null || a instanceof Boolean) ? a == b : (a != b && a.equals(b)))
                ),
            criteria -> assertThat(criteria).isEqualTo(copy),
            criteria -> assertThat(criteria).hasSameHashCodeAs(copy)
        );

        assertThat(copy).satisfies(
            criteria -> assertThat(criteria).is(criteriaFiltersAre(Objects::nonNull)),
            criteria -> assertThat(criteria).isEqualTo(jourFerieCriteria)
        );
    }

    @Test
    void toStringVerifier() {
        var jourFerieCriteria = new JourFerieCriteria();

        assertThat(jourFerieCriteria).hasToString("JourFerieCriteria{}");
    }

    private static void setAllFilters(JourFerieCriteria jourFerieCriteria) {
        jourFerieCriteria.id();
        jourFerieCriteria.nom();
        jourFerieCriteria.date();
        jourFerieCriteria.recurrent();
        jourFerieCriteria.distinct();
    }

    private static Condition<JourFerieCriteria> criteriaFiltersAre(Function<Object, Boolean> condition) {
        return new Condition<>(
            criteria ->
                condition.apply(criteria.getId()) &&
                condition.apply(criteria.getNom()) &&
                condition.apply(criteria.getDate()) &&
                condition.apply(criteria.getRecurrent()) &&
                condition.apply(criteria.getDistinct()),
            "every filter matches"
        );
    }

    private static Condition<JourFerieCriteria> copyFiltersAre(JourFerieCriteria copy, BiFunction<Object, Object, Boolean> condition) {
        return new Condition<>(
            criteria ->
                condition.apply(criteria.getId(), copy.getId()) &&
                condition.apply(criteria.getNom(), copy.getNom()) &&
                condition.apply(criteria.getDate(), copy.getDate()) &&
                condition.apply(criteria.getRecurrent(), copy.getRecurrent()) &&
                condition.apply(criteria.getDistinct(), copy.getDistinct()),
            "every filter matches"
        );
    }
}
