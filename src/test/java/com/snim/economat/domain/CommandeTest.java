package com.snim.economat.domain;

import static com.snim.economat.domain.CommandeTestSamples.*;
import static com.snim.economat.domain.EmployeeTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.snim.economat.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class CommandeTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(Commande.class);
        Commande commande1 = getCommandeSample1();
        Commande commande2 = new Commande();
        assertThat(commande1).isNotEqualTo(commande2);

        commande2.setId(commande1.getId());
        assertThat(commande1).isEqualTo(commande2);

        commande2 = getCommandeSample2();
        assertThat(commande1).isNotEqualTo(commande2);
    }

    @Test
    void employeeTest() {
        Commande commande = getCommandeRandomSampleGenerator();
        Employee employeeBack = getEmployeeRandomSampleGenerator();

        commande.setEmployee(employeeBack);
        assertThat(commande.getEmployee()).isEqualTo(employeeBack);

        commande.employee(null);
        assertThat(commande.getEmployee()).isNull();
    }
}
