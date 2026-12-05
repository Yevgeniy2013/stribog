package org.stribog.data.cleaner;

import java.lang.reflect.Method;
public class MojibakeTest {
    public static void main(String[] a) throws Exception {
        Class<?> c = Class.forName("org.stribog.data.cleaner.MojibakeRepair");
        Method m = c.getDeclaredMethod("repair", String.class); m.setAccessible(true);
        String[][] cases = {
                {"CafÃ©", "Café"},
                {"itâ€™s â€œquotedâ€\u009d", "it’s “quoted”"},
                {"Café already fine, Привіт", "Café already fine, Привіт"},
                {"ÐŸÑ€Ð¸Ð²Ñ–Ñ‚", "Привіт"},
                {"CafÃ©é mixed", "Caféé mixed"},
                {"naÃ¯ve 😀", "naïve 😀"},
                {"Ã", "Ã"},
        };
        int bad = 0;
        for (String[] t : cases) {
            String got = (String) m.invoke(null, t[0]);
            boolean ok = got.equals(t[1]);
            if (!ok) bad++;
            System.out.println((ok ? "OK   " : "FAIL ") + t[0] + " -> " + got);
        }
        System.exit(bad);
    }
}

