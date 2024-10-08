package simu.model;

import java.util.HashMap;

public class DefaultSpecs {
    public HashMap<String, Double> setDefaultSpecs(HashMap<String, Double> specs) {
        specs.put("margRev", 9.0);
        specs.put("margExp", 4.0);
        specs.put("meatRev", 12.0);
        specs.put("meatExp", 5.0);
        specs.put("vegRev", 10.0);
        specs.put("vegExp", 4.5);
        specs.put("waterRev", 0.0);
        specs.put("sodaRev", 4.0);
        specs.put("beerRev", 6.0);
        specs.put("waterExp", 0.1);
        specs.put("sodaExp", 1.5);
        specs.put("beerExp", 3.0);
        specs.put("margProb", 0.6);
        specs.put("meatProb", 0.3);
        specs.put("vegProb", 0.1);
        specs.put("smallProb", 0.25);
        specs.put("medProb", 0.55);
        specs.put("largeProb", 0.2);
        specs.put("waterProb", 0.3);
        specs.put("sodaProb", 0.5);
        specs.put("beerProb", 0.2);
        specs.put("meanAmount", 30.0);
        specs.put("varianceAmount", 0.5);
        return specs;
    }
}
