package com.snim.economat.service.dto;

import static org.assertj.core.api.Assertions.assertThat;

import com.snim.economat.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class JourOuvrableDTOTest {

    @Test
    void dtoEqualsVerifier() throws Exception {
        TestUtil.equalsVerifier(JourOuvrableDTO.class);
        JourOuvrableDTO jourOuvrableDTO1 = new JourOuvrableDTO();
        jourOuvrableDTO1.setId(1L);
        JourOuvrableDTO jourOuvrableDTO2 = new JourOuvrableDTO();
        assertThat(jourOuvrableDTO1).isNotEqualTo(jourOuvrableDTO2);
        jourOuvrableDTO2.setId(jourOuvrableDTO1.getId());
        assertThat(jourOuvrableDTO1).isEqualTo(jourOuvrableDTO2);
        jourOuvrableDTO2.setId(2L);
        assertThat(jourOuvrableDTO1).isNotEqualTo(jourOuvrableDTO2);
        jourOuvrableDTO1.setId(null);
        assertThat(jourOuvrableDTO1).isNotEqualTo(jourOuvrableDTO2);
    }
}
