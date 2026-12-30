package su.magmaworld.monstervisuals.theme;

public record Theme(
        String id,
        String name,
        int primaryArgb,
        int secondaryArgb,
        int backgroundArgb,
        int panelArgb,
        int textArgb
) {
    public static final Theme PURPLE = new Theme(
            "purple", "Purple", 0xFF9D00FF, 0xFFE100FF, 0xCC0D0A14, 0xE6171224, 0xFFF5F3FF
    );
    public static final Theme PINK = new Theme(
            "pink", "Pink", 0xFFFF2A85, 0xFFFF85C0, 0xCC140910, 0xE624111D, 0xFFFFF2F8
    );
    public static final Theme CYAN = new Theme(
            "cyan", "Cyan", 0xFF00C2FF, 0xFF5CE1E6, 0xCC081218, 0xE6102029, 0xFFEFFBFF
    );
}
