package com.snim.economat.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

public class JourFerieTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    public static JourFerie getJourFerieSample1() {
        return new JourFerie().id(1L).nom("nom1");
    }

    public static JourFerie getJourFerieSample2() {
        return new JourFerie().id(2L).nom("nom2");
    }

    public static JourFerie getJourFerieRandomSampleGenerator() {
        return new JourFerie().id(longCount.incrementAndGet()).nom(UUID.randomUUID().toString());
    }
}
