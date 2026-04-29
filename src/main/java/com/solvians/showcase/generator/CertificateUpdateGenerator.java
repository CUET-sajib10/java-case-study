package com.solvians.showcase.generator;

import com.solvians.showcase.model.CertificateUpdate;

import java.util.concurrent.Callable;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class CertificateUpdateGenerator implements Callable<String> {
    private final int threads;
    private final int quotes;

    public CertificateUpdateGenerator(int threads, int quotes) {
        this.threads = threads;
        this.quotes = quotes;
    }

    public Stream<CertificateUpdate> generateQuotes() {
        return Stream.generate(this::generateRandomUpdate).parallel().limit(threads*quotes);
    }

    private CertificateUpdate generateRandomUpdate() {
        ThreadLocalRandom random = ThreadLocalRandom.current();
        ISINGenerator isinGenerator = new ISINGenerator();

        long timeStamp = System.currentTimeMillis();
        String isin = isinGenerator.generateISIN();
        double bidPrice = 100.00 + random.nextDouble(100.00);
        int bidSize = random.nextInt(1000, 5001);
        double askPrice = 100.00 + random.nextDouble(100.00);
        int askSize = random.nextInt(1000, 10001);
        return new CertificateUpdate(timeStamp, isin, bidPrice, bidSize, askPrice, askSize);
    }

    @Override
    public String call() throws Exception {
        return generateQuotes().map(CertificateUpdate::toString).collect(Collectors.joining("\n"));
    }
}
