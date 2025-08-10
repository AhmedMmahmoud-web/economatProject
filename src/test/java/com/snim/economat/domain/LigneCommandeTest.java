package com.snim.economat.domain;

import static com.snim.economat.domain.CommandeTestSamples.*;
import static com.snim.economat.domain.LigneCommandeTestSamples.*;
import static com.snim.economat.domain.ProduitTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.snim.economat.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class LigneCommandeTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(LigneCommande.class);
        LigneCommande ligneCommande1 = getLigneCommandeSample1();
        LigneCommande ligneCommande2 = new LigneCommande();
        assertThat(ligneCommande1).isNotEqualTo(ligneCommande2);

        ligneCommande2.setId(ligneCommande1.getId());
        assertThat(ligneCommande1).isEqualTo(ligneCommande2);

        ligneCommande2 = getLigneCommandeSample2();
        assertThat(ligneCommande1).isNotEqualTo(ligneCommande2);
    }

    @Test
    void commandeTest() {
        LigneCommande ligneCommande = getLigneCommandeRandomSampleGenerator();
        Commande commandeBack = getCommandeRandomSampleGenerator();

        ligneCommande.setCommande(commandeBack);
        assertThat(ligneCommande.getCommande()).isEqualTo(commandeBack);

        ligneCommande.commande(null);
        assertThat(ligneCommande.getCommande()).isNull();
    }

    @Test
    void produitTest() {
        LigneCommande ligneCommande = getLigneCommandeRandomSampleGenerator();
        Produit produitBack = getProduitRandomSampleGenerator();

        ligneCommande.setProduit(produitBack);
        assertThat(ligneCommande.getProduit()).isEqualTo(produitBack);

        ligneCommande.produit(null);
        assertThat(ligneCommande.getProduit()).isNull();
    }
}
