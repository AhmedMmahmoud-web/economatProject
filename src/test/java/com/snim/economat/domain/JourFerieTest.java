package com.snim.economat.domain;

import static com.snim.economat.domain.JourFerieTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.snim.economat.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class JourFerieTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(JourFerie.class);
        JourFerie jourFerie1 = getJourFerieSample1();
        JourFerie jourFerie2 = new JourFerie();
        assertThat(jourFerie1).isNotEqualTo(jourFerie2);

        jourFerie2.setId(jourFerie1.getId());
        assertThat(jourFerie1).isEqualTo(jourFerie2);

        jourFerie2 = getJourFerieSample2();
        assertThat(jourFerie1).isNotEqualTo(jourFerie2);
    }
}
