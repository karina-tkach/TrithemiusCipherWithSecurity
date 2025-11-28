package uni;

import java.util.*;
import java.util.stream.Collectors;

public class TrithemiusLogic {
    private TrithemiusLogic() {}

    public static CipherResult process(String input, String alphabet, String key, boolean encrypt) {
        StringBuilder out = new StringBuilder();
        List<Step> steps = new ArrayList<>();

        // Filter only valid key characters (that exist in alphabet)
        List<Character> keyChars = new ArrayList<>();
        for (char kc : key.toCharArray()) {
            if (alphabet.indexOf(kc) >= 0) keyChars.add(kc);
        }

        // Return early if no valid key chars
        if (keyChars.isEmpty()) {
            return new CipherResult(input, steps);
        }

        String cleanedKey = keyChars.stream().map(Object::toString).collect(Collectors.joining());
        int keyPos = 0;
        int lettersCount = alphabet.length();

        for (int i = 0; i < input.length(); i++) {
            char c = input.charAt(i);
            boolean isUpper = Character.isUpperCase(c);
            int pos = alphabet.indexOf(Character.toUpperCase(c));

            if (pos < 0) {
                out.append(c);
                steps.add(new Step(i, c, null, null, c));
            } else {
                char kc = keyChars.get(keyPos % keyChars.size());
                int shift = alphabet.indexOf(kc);
                int resPos;
                if (encrypt) {
                    resPos = (pos + shift) % lettersCount;
                } else {
                    resPos = (pos - shift) % lettersCount;
                    if (resPos < 0) resPos += lettersCount;
                }
                char rch = alphabet.charAt(resPos);
                if (!isUpper) rch = Character.toLowerCase(rch);

                out.append(rch);
                steps.add(new Step(i, c, kc, shift, rch));
                keyPos++;
            }
        }

        return new CipherResult(out.toString(), steps, cleanedKey);
    }
}
