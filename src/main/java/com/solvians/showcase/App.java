package com.solvians.showcase;

import com.solvians.showcase.generator.CertificateUpdateGenerator;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

/**
 * Hello world!
 */
public class App {

    public App(String threads, String quotes) {

    }

    public static void main(String[] args) {

        if (args.length < 2) {
            throw new RuntimeException("Expect at least number of threads and number of quotes. But got: " + args);
        }

        int threads = Integer.parseInt(args[0]);
        int quotes = Integer.parseInt(args[1]);

        ExecutorService executorService = Executors.newFixedThreadPool(threads);
        List<Future<String>> futures = new ArrayList<>();

        for (int i = 0; i < threads; i++) {
            CertificateUpdateGenerator certificateUpdateGenerator = new CertificateUpdateGenerator(1, quotes);
            Future<String> submit = executorService.submit(certificateUpdateGenerator);
            futures.add(submit);
        }

        for (Future<String> future : futures) {
            try {
                System.out.println(future.get());
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }

        executorService.shutdown();

    }
}
