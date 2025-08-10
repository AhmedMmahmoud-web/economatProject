package com.snim.economat.service.dto;

import static org.assertj.core.api.Assertions.assertThat;

import com.snim.economat.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class GroupeEmployeDTOTest {

    @Test
    void dtoEqualsVerifier() throws Exception {
        TestUtil.equalsVerifier(GroupeEmployeDTO.class);
        GroupeEmployeDTO groupeEmployeDTO1 = new GroupeEmployeDTO();
        groupeEmployeDTO1.setId(1L);
        GroupeEmployeDTO groupeEmployeDTO2 = new GroupeEmployeDTO();
        assertThat(groupeEmployeDTO1).isNotEqualTo(groupeEmployeDTO2);
        groupeEmployeDTO2.setId(groupeEmployeDTO1.getId());
        assertThat(groupeEmployeDTO1).isEqualTo(groupeEmployeDTO2);
        groupeEmployeDTO2.setId(2L);
        assertThat(groupeEmployeDTO1).isNotEqualTo(groupeEmployeDTO2);
        groupeEmployeDTO1.setId(null);
        assertThat(groupeEmployeDTO1).isNotEqualTo(groupeEmployeDTO2);
    }
}
