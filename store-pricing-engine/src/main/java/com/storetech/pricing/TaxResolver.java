package com.storetech.pricing;

import java.util.HashMap;
import java.util.Map;

/**
 * TaxResolver — maps region codes to sales tax rates.
 * Unknown regions default to 0.0 (tax-free).
 *
 * TODO (STOR-901): load rates from config instead of hardcoding here.
 */
public class TaxResolver {

    private static final Map<String, Double> RATES = new HashMap<>();

    static {
        RATES.put("TX",  0.0625);   // Texas       6.25%
        RATES.put("NY",  0.08);     // New York    8.00%
        RATES.put("FL",  0.06);     // Florida     6.00%
        RATES.put("OR",  0.00);     // Oregon      no sales tax

        RATES.put("CA",  0.0725);   // California  7.25%
        RATES.put("CA",  0.13);     // Ontario HST 13%  <-- BUG: duplicate key overwrites CA (STOR-1201)

        RATES.put("WA",  0.065);    // Washington  6.50%
    }

    public double rateFor(String region) {
        if (region == null) return 0.0;
        return RATES.getOrDefault(region.toUpperCase(), 0.0);
    }
}
