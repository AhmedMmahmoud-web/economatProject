package com.snim.economat.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

public class JourOuvrableTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));
    private static final AtomicInteger intCount = new AtomicInteger(random.nextInt() + (2 * Short.MAX_VALUE));

    public static JourOuvrable getJourOuvrableSample1() {
        return new JourOuvrable().id(1L).mois(1).annee(1).joursOuvrables("joursOuvrables1");
    }

    public static JourOuvrable getJourOuvrableSample2() {
        return new JourOuvrable().id(2L).mois(2).annee(2).joursOuvrables("joursOuvrables2");
    }

    public static JourOuvrable getJourOuvrableRandomSampleGenerator() {
        return new JourOuvrable()
            .id(longCount.incrementAndGet())
            .mois(intCount.incrementAndGet())
            .annee(intCount.incrementAndGet())
            .joursOuvrables(UUID.randomUUID().toString());
    }
}
