package wladcalochow.ui;

import java.util.ArrayList;
import java.util.List;

/**
 * Duże cyfry rekordu w menu: 4 wiersze, pochylone jak kursywa (z kresek / \ _ |), mieniące się.
 * Kolor zależy od wyniku: czerwony przy 0, zielony od 180, powyżej 200 morski błękit.
 */
final class CyfryRekordu {

    static final int WYS = 4;
    /** Każda cyfra ma 4 wiersze tej samej szerokości. Trójkę wybrał Marek 5.12.2026 (wariant A). */
    private static final String[][] CYFRY = {
        {"  ___ ", " / _ \\", "/ // /", "\\___/ "},
        {"  ___", " <  /", " / / ", "/_/  "},
        {"  ___ ", " |_  |", " / __/", "/____/"},
        {"  ____", " |__ /", "  /_ <", "/____/"},
        {"  ____", " / / /", "/_  _/", " /_/  "},
        {"  ____", " / __/", "/__ \\ ", "\\___/ "},
        {"  ____", " / __/", "/ _ \\ ", "\\___/ "},
        {" ____", "/_  /", " / / ", "/_/  "},
        {"  ___ ", " ( _ )", "/ _  |", "\\___/ "},
        {"  ___ ", " / _ \\", " \\_, /", "/___/ "},
    };

    private CyfryRekordu() {
    }

    /** Wiersze napisu z liczbą, wszystkie tej samej szerokości. */
    static List<String> wiersze(int liczba) {
        String cyfry = String.valueOf(Math.max(0, liczba));
        List<String> wynik = new ArrayList<>();
        for (int w = 0; w < WYS; w++) {
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < cyfry.length(); i++) {
                sb.append(CYFRY[cyfry.charAt(i) - '0'][w]);
            }
            wynik.add(sb.toString());
        }
        return wynik;
    }

    static int szerokosc(int liczba) {
        return wiersze(liczba).get(0).length();
    }

    /** Kolor wyniku: odcień od czerwieni (0 dni) do zieleni (180 dni), zielony do 200, powyżej 200 morski błękit. */
    static int kolor(int dni) {
        double odcien = dni > 200 ? 185 : 120.0 * Math.min(180, Math.max(0, dni)) / 180;
        return zOdcienia(odcien);
    }

    /** Jasny błysk, który przesuwa się po cyfrach: kolor rozjaśniony w kolumnie zależnej od czasu. */
    static int kolorWKolumnie(int dni, int kolumna, long czasMs) {
        // 400 ms na radian: błysk o 25% szybszy niż pierwsza wersja (500), na prośbę Marka.
        double fala = 0.5 + 0.5 * Math.sin(czasMs / 400.0 - kolumna * 0.45);
        return Paleta.mieszaj(kolor(dni), 0xFFFFFF, 0.5 * fala * fala * fala);
    }

    /** Pełne nasycenie i jasność, sam odcień w stopniach (0 czerwony, 120 zielony, 185 morski błękit). */
    private static int zOdcienia(double stopnie) {
        double h = (stopnie % 360) / 60.0;
        double x = 1 - Math.abs(h % 2 - 1);
        double r;
        double g;
        double b;
        if (h < 1) {
            r = 1; g = x; b = 0;
        } else if (h < 2) {
            r = x; g = 1; b = 0;
        } else if (h < 3) {
            r = 0; g = 1; b = x;
        } else if (h < 4) {
            r = 0; g = x; b = 1;
        } else if (h < 5) {
            r = x; g = 0; b = 1;
        } else {
            r = 1; g = 0; b = x;
        }
        return ((int) Math.round(r * 255) << 16) | ((int) Math.round(g * 255) << 8) | (int) Math.round(b * 255);
    }
}
