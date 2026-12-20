package com.donutpay;

/** Accent colour for the giveaway / game-menu UI (cyan default, matches the reference screenshot). */
final class GTheme {
    static final String[] NAMES = {"cyan", "blue", "purple", "custom"};

    private GTheme() {
    }

    static int accent() {
        DonutPayConfig c = DonutPayConfig.get();
        switch (c.giveawayTheme) {
            case "blue":
                return 0x3D8BFF;
            case "purple":
                return 0xA45CFF;
            case "custom":
                return DonutPayConfig.validHex(c.giveawayCustomColor) ? DonutPayConfig.rgb(c.giveawayCustomColor) : 0x19D3EC;
            default:
                return 0x19D3EC;
        }
    }

    static String next(String cur) {
        for (int i = 0; i < NAMES.length; i++) {
            if (NAMES[i].equals(cur)) {
                return NAMES[(i + 1) % NAMES.length];
            }
        }
        return NAMES[0];
    }
}
