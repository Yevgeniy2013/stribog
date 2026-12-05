package org.stribog.data.cleaner;

import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.Charset;
import java.nio.charset.CodingErrorAction;
import java.util.HashMap;
import java.util.Map;

/**
 * Repairs UTF-8 text that was wrongly decoded as windows-1252/Latin-1
 * ("CafÃ©" -> "Café", "â€™" -> "’"). Works segment by segment, so legitimate
 * text next to damaged text is left untouched. Dependency-free.
 */
final class MojibakeRepair {

    private static final Charset CP1252 = Charset.forName("windows-1252");

    /** char -> original byte (0x80..0xFF), or absent. */
    private static final Map<Character, Integer> CHAR_TO_BYTE = new HashMap<>();

    static {
        for (int b = 0x80; b <= 0xFF; b++) {
            char c = new String(new byte[] {(byte) b}, CP1252).charAt(0);
            // Bytes undefined in cp1252 (81,8D,8F,90,9D) decode to U+FFFD in Java;
            // such text is often decoded as Latin-1 C1 controls instead.
            if (c == '�') {
                c = (char) b;
            }
            CHAR_TO_BYTE.put(c, b);
        }
        // Latin-1 decoding maps 0x80..0x9F to C1 controls; accept those too.
        for (int b = 0x80; b <= 0x9F; b++) {
            CHAR_TO_BYTE.putIfAbsent((char) b, b);
        }
    }

    private MojibakeRepair() {}

    static String repair(String text) {
        String current = text;
        // Up to 2 passes handles double-encoded text.
        for (int pass = 0; pass < 2; pass++) {
            String fixed = repairOnce(current);
            if (fixed.equals(current)) {
                break;
            }
            current = fixed;
        }
        return current;
    }

    private static String repairOnce(String s) {
        int n = s.length();
        StringBuilder out = null;
        int i = 0;
        while (i < n) {
            char c = s.charAt(i);
            Integer lead = c < 0x80 ? null : CHAR_TO_BYTE.get(c);
            int len = 0;
            if (lead != null && lead >= 0xC2 && lead <= 0xF4) {
                len = lead < 0xE0 ? 2 : lead < 0xF0 ? 3 : 4;
            }
            String decoded = len > 0 && i + len <= n ? tryDecode(s, i, len) : null;
            if (decoded != null) {
                if (out == null) {
                    out = new StringBuilder(n).append(s, 0, i);
                }
                out.append(decoded);
                i += len;
            } else {
                if (out != null) {
                    out.append(c);
                }
                i++;
            }
        }
        return out == null ? s : out.toString();
    }

    private static String tryDecode(String s, int start, int len) {
        byte[] bytes = new byte[len];
        for (int k = 0; k < len; k++) {
            Integer b = CHAR_TO_BYTE.get(s.charAt(start + k));
            if (b == null || (k > 0 && (b < 0x80 || b > 0xBF))) {
                return null;
            }
            bytes[k] = (byte) b.intValue();
        }
        try {
            String r = Charset.forName("UTF-8").newDecoder()
                    .onMalformedInput(CodingErrorAction.REPORT)
                    .onUnmappableCharacter(CodingErrorAction.REPORT)
                    .decode(ByteBuffer.wrap(bytes)).toString();
            // Refuse results that are control characters (likely a false positive).
            return r.codePoints().anyMatch(cp -> Character.isISOControl(cp)) ? null : r;
        } catch (CharacterCodingException e) {
            return null;
        }
    }
}
