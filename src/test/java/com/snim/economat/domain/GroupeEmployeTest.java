package com.snim.economat.domain;

import static com.snim.economat.domain.GroupeEmployeTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.snim.economat.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class GroupeEmployeTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(GroupeEmploye.class);
        GroupeEmploye groupeEmploye1 = getGroupeEmployeSample1();
        GroupeEmploye groupeEmploye2 = new GroupeEmploye();
        assertThat(groupeEmploye1).isNotEqualTo(groupeEmploye2);

        groupeEmploye2.setId(groupeEmploye1.getId());
        assertThat(groupeEmploye1).isEqualTo(groupeEmploye2);

        groupeEmploye2 = getGroupeEmployeSample2();
        assertThat(groupeEmploye1).isNotEqualTo(groupeEmploye2);
    }
}
