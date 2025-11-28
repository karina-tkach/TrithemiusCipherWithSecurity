package uni;

import java.util.List;

public class CipherResult {
    public final String output;
    public final List<Step> steps;
    public final String cleanedKey;

    public CipherResult(String output, List<Step> steps) {
        this(output, steps, null);
    }

    public CipherResult(String output, List<Step> steps, String cleanedKey) {
        this.output = output;
        this.steps = steps;
        this.cleanedKey = cleanedKey;
    }
}
