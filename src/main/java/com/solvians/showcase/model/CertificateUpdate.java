package com.solvians.showcase.model;


import lombok.AllArgsConstructor;
import lombok.Data;

@AllArgsConstructor
@Data
public class CertificateUpdate {

    private final long timeStamp;
    private final String isin;
    private final double bidPrice;
    private final int bidSize;
    private final double askPrice;
    private final int askSize;

    @Override
    public String toString() {
        return String.format("%d,%s,%.2f,%d,%.2f,%d", timeStamp, isin, bidPrice, bidSize, askPrice, askSize);
    }
}
