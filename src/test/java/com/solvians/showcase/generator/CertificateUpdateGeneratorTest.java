package com.solvians.showcase.generator;

import com.solvians.showcase.model.CertificateUpdate;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

class CertificateUpdateGeneratorTest {

    @Test
    public void generateQuotes() {
        CertificateUpdateGenerator certificateUpdateGenerator = new CertificateUpdateGenerator(10, 100);
        Stream<CertificateUpdate> quotes = certificateUpdateGenerator.generateQuotes();
        assertNotNull(quotes);
        assertEquals(10 * 100, quotes.count());
    }

    @Test
    void shouldGenerateCertificateWithValidIsinFormat(){
        CertificateUpdateGenerator certificateUpdateGenerator = new CertificateUpdateGenerator(10, 100);
        Stream<CertificateUpdate> quotes = certificateUpdateGenerator.generateQuotes();
        quotes.forEach(certificateUpdate -> {
            assertTrue(certificateUpdate.getIsin().matches("^[A-Z]{2}[0-9A-Z]{9}[0-9]$"),"Invalid ISIN format: " + certificateUpdate.getIsin());
        });
    }

    @Test
    void shouldGenerateCertificatesInParallerl() throws  Exception{

        int threads = 5;
        int quotesPerThread = 100;
        ExecutorService executorService = Executors.newFixedThreadPool(threads);

        List<Future<String>> futures = new ArrayList<>();
        for(int i=0;i<threads;i++){
            CertificateUpdateGenerator certificateUpdateGenerator = new CertificateUpdateGenerator(1, quotesPerThread);
            Future<String> submit = executorService.submit(certificateUpdateGenerator);
            futures.add(submit);
        }
        int totalCertificates = 0;
        for(Future<String> future : futures){
            totalCertificates += future.get().split("\n").length;
        }

        assertEquals(threads*quotesPerThread, totalCertificates);
        executorService.shutdown();

    }

    @Test
    void shouldGenerateValidCertificates() throws  Exception{
        int threads = 5;
        int quotsPerThread = 100;
        ExecutorService executorService = Executors.newFixedThreadPool(threads);

        List<Future<String>> futures = new ArrayList<>();
        for (int i = 0; i < threads; i++) {
            CertificateUpdateGenerator certificateUpdateGenerator = new CertificateUpdateGenerator(1, quotsPerThread);
            futures.add(executorService.submit(certificateUpdateGenerator));
        }
        ISINGenerator isinGenerator = new ISINGenerator();
        for(Future<String> future : futures){
            String quotes = future.get();
            Stream.of(quotes.split("\n")).forEach(quote -> {
                String[] parts = quote.split(",");
                assertTrue(parts.length == 6);
                long timestamp = Long.parseLong(parts[0]);
                assertTrue(timestamp > 0);
                String isin = parts[1];
                double bidPrice = Double.parseDouble(parts[2]);
                int bidSize = Integer.parseInt(parts[3]);
                double askPrice = Double.parseDouble(parts[4]);
                int askSize = Integer.parseInt(parts[5]);
                assertTrue(isinGenerator.isValid(isin));
                assertTrue(bidPrice >= 100.0 && bidPrice <= 200.0);
                assertTrue(askPrice >= 100.0 && askPrice <= 200.0);
                assertTrue(bidSize >= 1000 && bidSize <= 5000);
                assertTrue(askSize >= 1000 && askSize <= 10000);
            });
        }
    }

}