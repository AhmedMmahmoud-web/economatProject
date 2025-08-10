package com.snim.economat.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

public class GroupeEmployeTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));
    private static final AtomicInteger intCount = new AtomicInteger(random.nextInt() + (2 * Short.MAX_VALUE));

    public static GroupeEmploye getGroupeEmployeSample1() {
        return new GroupeEmploye().id(1L).nom("nom1").description("description1").ordreDistribution(1);
    }

    public static GroupeEmploye getGroupeEmployeSample2() {
        return new GroupeEmploye().id(2L).nom("nom2").description("description2").ordreDistribution(2);
    }

    public static GroupeEmploye getGroupeEmployeRandomSampleGenerator() {
        return new GroupeEmploye()
            .id(longCount.incrementAndGet())
            .nom(UUID.randomUUID().toString())
            .description(UUID.randomUUID().toString())
            .ordreDistribution(intCount.incrementAndGet());
    }
}
