package wladcalochow.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import wladcalochow.Uruchamiacz;

/** Pod krajobrazem menu cała czwórka autorów, rozdzielona kropkami; kliknięcie otwiera profil na GitHubie. */
class AutorzyWMenuTest {

    @Test
    void menuPokazujeAutorowIKlikniecieOtwieraProfil(@TempDir Path katalog) {
        for (int[] r : new int[][] {{Aplikacja.MIN_SZER, Aplikacja.MIN_WYS}, {170, 48}}) {
            Aplikacja a = new Aplikacja(new KonsolaBezEkranu(r[0], r[1]), katalog, 7L, katalog.resolve("claude"));
            List<String> otwarte = new ArrayList<>();
            a.otwieraczStron = otwarte::add;
            a.rysuj();
            String ekran = a.klatka().tekst();
            String linia = String.join("  •  ", Aplikacja.AUTORZY);
            assertTrue(ekran.contains(linia), "linia autorów:\n" + ekran);
            assertEquals(0, a.klatka().pozaEkranem(), ekran);

            List<String> wiersze = ekran.lines().toList();
            int y = 0;
            while (!wiersze.get(y).contains(linia)) {
                y++;
            }
            int x = wiersze.get(y).indexOf("JMK33");
            a.obsluz(new Wejscie.Klik(x + 1, y));
            assertEquals(List.of("https://github.com/JMK33"), otwarte, "klik w nick otwiera jego profil");
        }
    }

    @Test
    void polecenieStronyDlaKazdegoSystemu() {
        String adres = "https://github.com/MarekSpodBiedry";
        assertEquals(List.of("rundll32", "url.dll,FileProtocolHandler", adres),
                Uruchamiacz.polecenieStrony(Uruchamiacz.SystemOperacyjny.WINDOWS, adres));
        assertEquals(List.of("open", adres), Uruchamiacz.polecenieStrony(Uruchamiacz.SystemOperacyjny.MACOS, adres));
        assertEquals(List.of("xdg-open", adres), Uruchamiacz.polecenieStrony(Uruchamiacz.SystemOperacyjny.LINUX, adres));
    }
}
