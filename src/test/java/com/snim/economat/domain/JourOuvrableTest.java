package com.snim.economat.domain;

import static com.snim.economat.domain.JourOuvrableTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.snim.economat.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class JourOuvrableTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(JourOuvrable.class);
        JourOuvrable jourOuvrable1 = getJourOuvrableSample1();
        JourOuvrable jourOuvrable2 = new JourOuvrable();
        assertThat(jourOuvrable1).isNotEqualTo(jourOuvrable2);

        jourOuvrable2.setId(jourOuvrable1.getId());
        assertThat(jourOuvrable1).isEqualTo(jourOuvrable2);

        jourOuvrable2 = getJourOuvrableSample2();
        assertThat(jourOuvrable1).isNotEqualTo(jourOuvrable2);
    }
}
