package com.snim.economat.domain;

import static com.snim.economat.domain.CommandeTestSamples.*;
import static com.snim.economat.domain.FactureTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.snim.economat.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class FactureTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(Facture.class);
        Facture facture1 = getFactureSample1();
        Facture facture2 = new Facture();
        assertThat(facture1).isNotEqualTo(facture2);

        facture2.setId(facture1.getId());
        assertThat(facture1).isEqualTo(facture2);

        facture2 = getFactureSample2();
        assertThat(facture1).isNotEqualTo(facture2);
    }

    @Test
    void commandeTest() {
        Facture facture = getFactureRandomSampleGenerator();
        Commande commandeBack = getCommandeRandomSampleGenerator();

        facture.setCommande(commandeBack);
        assertThat(facture.getCommande()).isEqualTo(commandeBack);

        facture.commande(null);
        assertThat(facture.getCommande()).isNull();
    }
}
