package hu.minelush.backend.common;

// közös validációs minták a kérés recordokhoz
public final class Patterns {
    // külső link: csak http(s), hogy ne lehessen pl. javascript: linket menteni
    public static final String HTTP_URL = "^https?://\\S+$";

    // kép: külső http(s) link vagy a saját /img/... útvonal
    public static final String IMAGE_URL = "^(https?://|/)\\S*$";

    // egyszerű azonosító URL-ekhez: betű, szám, _, -, .
    public static final String HANDLE = "^[A-Za-z0-9_.-]+$";

    private Patterns() {
    }
}
