package com.snim.economat.service.criteria;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Objects;
import java.util.function.BiFunction;
import java.util.function.Function;
import org.assertj.core.api.Condition;
import org.junit.jupiter.api.Test;

class GroupeEmployeCriteriaTest {

    @Test
    void newGroupeEmployeCriteriaHasAllFiltersNullTest() {
        var groupeEmployeCriteria = new GroupeEmployeCriteria();
        assertThat(groupeEmployeCriteria).is(criteriaFiltersAre(Objects::isNull));
    }

    @Test
    void groupeEmployeCriteriaFluentMethodsCreatesFiltersTest() {
        var groupeEmployeCriteria = new GroupeEmployeCriteria();

        setAllFilters(groupeEmployeCriteria);

        assertThat(groupeEmployeCriteria).is(criteriaFiltersAre(Objects::nonNull));
    }

    @Test
    void groupeEmployeCriteriaCopyCreatesNullFilterTest() {
        var groupeEmployeCriteria = new GroupeEmployeCriteria();
        var copy = groupeEmployeCriteria.copy();

        assertThat(groupeEmployeCriteria).satisfies(
            criteria ->
                assertThat(criteria).is(
                    copyFiltersAre(copy, (a, b) -> (a == null || a instanceof Boolean) ? a == b : (a != b && a.equals(b)))
                ),
            criteria -> assertThat(criteria).isEqualTo(copy),
            criteria -> assertThat(criteria).hasSameHashCodeAs(copy)
        );

        assertThat(copy).satisfies(
            criteria -> assertThat(criteria).is(criteriaFiltersAre(Objects::isNull)),
            criteria -> assertThat(criteria).isEqualTo(groupeEmployeCriteria)
        );
    }

    @Test
    void groupeEmployeCriteriaCopyDuplicatesEveryExistingFilterTest() {
        var groupeEmployeCriteria = new GroupeEmployeCriteria();
        setAllFilters(groupeEmployeCriteria);

        var copy = groupeEmployeCriteria.copy();

        assertThat(groupeEmployeCriteria).satisfies(
            criteria ->
                assertThat(criteria).is(
                    copyFiltersAre(copy, (a, b) -> (a == null || a instanceof Boolean) ? a == b : (a != b && a.equals(b)))
                ),
            criteria -> assertThat(criteria).isEqualTo(copy),
            criteria -> assertThat(criteria).hasSameHashCodeAs(copy)
        );

        assertThat(copy).satisfies(
            criteria -> assertThat(criteria).is(criteriaFiltersAre(Objects::nonNull)),
            criteria -> assertThat(criteria).isEqualTo(groupeEmployeCriteria)
        );
    }

    @Test
    void toStringVerifier() {
        var groupeEmployeCriteria = new GroupeEmployeCriteria();

        assertThat(groupeEmployeCriteria).hasToString("GroupeEmployeCriteria{}");
    }

    private static void setAllFilters(GroupeEmployeCriteria groupeEmployeCriteria) {
        groupeEmployeCriteria.id();
        groupeEmployeCriteria.nom();
        groupeEmployeCriteria.description();
        groupeEmployeCriteria.ordreDistribution();
        groupeEmployeCriteria.distinct();
    }

    private static Condition<GroupeEmployeCriteria> criteriaFiltersAre(Function<Object, Boolean> condition) {
        return new Condition<>(
            criteria ->
                condition.apply(criteria.getId()) &&
                condition.apply(criteria.getNom()) &&
                condition.apply(criteria.getDescription()) &&
                condition.apply(criteria.getOrdreDistribution()) &&
                condition.apply(criteria.getDistinct()),
            "every filter matches"
        );
    }

    private static Condition<GroupeEmployeCriteria> copyFiltersAre(
        GroupeEmployeCriteria copy,
        BiFunction<Object, Object, Boolean> condition
    ) {
        return new Condition<>(
            criteria ->
                condition.apply(criteria.getId(), copy.getId()) &&
                condition.apply(criteria.getNom(), copy.getNom()) &&
                condition.apply(criteria.getDescription(), copy.getDescription()) &&
                condition.apply(criteria.getOrdreDistribution(), copy.getOrdreDistribution()) &&
                condition.apply(criteria.getDistinct(), copy.getDistinct()),
            "every filter matches"
        );
    }
}
