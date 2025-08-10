package com.snim.economat.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

public class PopulationTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));
    private static final AtomicInteger intCount = new AtomicInteger(random.nextInt() + (2 * Short.MAX_VALUE));

    public static Population getPopulationSample1() {
        return new Population().id(1L).nom("nom1").description("description1").quotaMensuel(1);
    }

    public static Population getPopulationSample2() {
        return new Population().id(2L).nom("nom2").description("description2").quotaMensuel(2);
    }

    public static Population getPopulationRandomSampleGenerator() {
        return new Population()
            .id(longCount.incrementAndGet())
            .nom(UUID.randomUUID().toString())
            .description(UUID.randomUUID().toString())
            .quotaMensuel(intCount.incrementAndGet());
    }
}
