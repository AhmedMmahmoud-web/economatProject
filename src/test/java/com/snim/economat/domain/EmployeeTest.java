package com.snim.economat.domain;

import static com.snim.economat.domain.EmployeeTestSamples.*;
import static com.snim.economat.domain.GroupeEmployeTestSamples.*;
import static com.snim.economat.domain.PopulationTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.snim.economat.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class EmployeeTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(Employee.class);
        Employee employee1 = getEmployeeSample1();
        Employee employee2 = new Employee();
        assertThat(employee1).isNotEqualTo(employee2);

        employee2.setId(employee1.getId());
        assertThat(employee1).isEqualTo(employee2);

        employee2 = getEmployeeSample2();
        assertThat(employee1).isNotEqualTo(employee2);
    }

    @Test
    void populationTest() {
        Employee employee = getEmployeeRandomSampleGenerator();
        Population populationBack = getPopulationRandomSampleGenerator();

        employee.setPopulation(populationBack);
        assertThat(employee.getPopulation()).isEqualTo(populationBack);

        employee.population(null);
        assertThat(employee.getPopulation()).isNull();
    }

    @Test
    void groupeTest() {
        Employee employee = getEmployeeRandomSampleGenerator();
        GroupeEmploye groupeEmployeBack = getGroupeEmployeRandomSampleGenerator();

        employee.setGroupe(groupeEmployeBack);
        assertThat(employee.getGroupe()).isEqualTo(groupeEmployeBack);

        employee.groupe(null);
        assertThat(employee.getGroupe()).isNull();
    }
}
