package dev.kivi.client.ui;

import java.util.List;

/** Runtime-selectable KIVI palettes (ARGB). */
public final class Theme {
    public record Palette(String name, int accent, int accentDark, int panel, int header,
                          int rowHover, int sliderBg, int text, int textDim) {}

    private static final List<Palette> PALETTES = List.of(
            new Palette("Purple", 0xFFB78CFF, 0xFF7040B8, 0xF0181422, 0xFF251B35, 0xF02D2140, 0xFF100D17, 0xFFF2EAFE, 0xFFB5A7C9),
            new Palette("Violet", 0xFF8B5CF6, 0xFF5B21B6, 0xF0161222, 0xFF211638, 0xF02D2048, 0xFF100D18, 0xFFF3EDFF, 0xFFB5A5D1),
            new Palette("Pink", 0xFFFF78B7, 0xFFB83270, 0xF0201420, 0xFF351B2B, 0xF0432638, 0xFF160D14, 0xFFFFEFF6, 0xFFD0A8BA),
            new Palette("Ocean", 0xFF38C9F5, 0xFF087FA5, 0xF0101D27, 0xFF172D3B, 0xF0203B4D, 0xFF0B151D, 0xFFE8F8FF, 0xFF9BBBC9),
            new Palette("Crimson", 0xFFFF596B, 0xFFB42336, 0xF0201418, 0xFF351B21, 0xF045252D, 0xFF160D10, 0xFFFFEEF0, 0xFFD1A5AA),
            new Palette("Emerald", 0xFF45D6A0, 0xFF16845D, 0xF0121E1A, 0xFF1B3027, 0xF0254034, 0xFF0D1511, 0xFFECFFF6, 0xFFA4C9B7),
            new Palette("Blood", 0xFFDA3548, 0xFF811B2A, 0xF01D1115, 0xFF32171E, 0xF0432029, 0xFF130B0E, 0xFFFFECEF, 0xFFC99DA4),
            new Palette("Orange", 0xFFFFA044, 0xFFB85A16, 0xF0201912, 0xFF352719, 0xF0453421, 0xFF171109, 0xFFFFF5E9, 0xFFD0B99C),
            new Palette("White", 0xFFE5E7EB, 0xFF9CA3AF, 0xF01B1D22, 0xFF292C34, 0xF0393D48, 0xFF111318, 0xFFF9FAFB, 0xFFB8BDC8),
            new Palette("Midnight", 0xFF8293B5, 0xFF455675, 0xF0101420, 0xFF1A2233, 0xF027344A, 0xFF0A0E18, 0xFFEDF2FF, 0xFF9CAAC4),
            new Palette("Aqua", 0xFF39E6D0, 0xFF159A8B, 0xF010201F, 0xFF173432, 0xF0224945, 0xFF0A1716, 0xFFE9FFFC, 0xFF9CCBC5),
            new Palette("Rainbow", 0xFFFF75D8, 0xFF8B5CF6, 0xF0191421, 0xFF281C38, 0xF03B2850, 0xFF100D18, 0xFFFFF0FC, 0xFFC5A9CB)
    );
    private static int selected;
    public static int ACCENT, ACCENT_DARK, PANEL, HEADER, ROW_HOVER, SLIDER_BG, TEXT, TEXT_DIM;
    public static final int SHADE = 0xA0000000;
    public static final int HUD_BG = 0x90000000;

    static { apply(); }
    private Theme() {}
    private static void apply() {
        Palette p = PALETTES.get(selected);
        ACCENT=p.accent(); ACCENT_DARK=p.accentDark(); PANEL=p.panel(); HEADER=p.header();
        ROW_HOVER=p.rowHover(); SLIDER_BG=p.sliderBg(); TEXT=p.text(); TEXT_DIM=p.textDim();
    }
    public static String name() { return PALETTES.get(selected).name(); }
    public static int index() { return selected; }
    public static int count() { return PALETTES.size(); }
    public static void set(int index) { selected = Math.floorMod(index, PALETTES.size()); apply(); }
    public static void next() { set(selected + 1); }
    public static void previous() { set(selected - 1); }
}
