package wladcalochow.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import wladcalochow.silnik.Gra;
import wladcalochow.silnik.ZapisGry;

/** Rekord w menu: najdłuższe zakończone panowanie bez etykiety „oszukana”, duże pochylone cyfry. */
class RekordTest {

    /** Zakończona gra z podaną liczbą dni (pola ustawione wprost, żeby nie rozgrywać setek dni). */
    /** Oszukana od pierwszego dnia, więc do rekordu nie liczy się z niej nic. */
    private static Gra zakonczona(int dni, boolean oszukana) throws Exception {
        return zakonczona(dni, oszukana ? 1 : 0);
    }

    /** dzienOszukania 0: uczciwa gra; inaczej pomoc włączona tego dnia. */
    private static Gra zakonczona(int dni, int dzienOszukania) throws Exception {
        Gra gra = Gra.nowa(dni);
        gra.rozpocznij(gra.getStartowiFinansow().get(0), gra.getStartowiPracy().get(0));
        if (dzienOszukania > 0) {
            ustaw(gra, "numerDnia", dzienOszukania);
            gra.oznaczOszukana();
        }
        ustaw(gra, "numerDnia", dni);
        ustaw(gra, "koniecGry", true);
        return gra;
    }

    @Test
    void oszukanaGraLiczySieDoRekorduDniamiSprzedPomocy(@TempDir Path folder) throws Exception {
        ZapisGry.zapisz(zakonczona(150, false), ZapisGry.plikSlotu(folder, 1));
        ZapisGry.zapisz(zakonczona(400, 181), ZapisGry.plikSlotu(folder, 2));
        assertEquals(180, ZapisGry.rekord(folder, ZapisGry.sloty(folder)), "180 uczciwych dni dalej się liczy");
        ZapisGry.zapiszRekord(folder, zakonczona(400, 181));
        assertEquals("180", Files.readString(ZapisGry.plikRekordu(folder)).trim());
    }

    private static void ustaw(Gra gra, String pole, Object wartosc) throws Exception {
        Field f = Gra.class.getDeclaredField(pole);
        f.setAccessible(true);
        f.set(gra, wartosc);
    }

    private static String menu(Path folder, int szer, int wys) {
        Aplikacja a = new Aplikacja(new KonsolaBezEkranu(szer, wys), folder, 7L, folder.resolve("claude"));
        a.rysuj();
        return a.klatka().tekst();
    }

    @Test
    void bezZakonczonejGryNieMaRekordu(@TempDir Path folder) {
        assertFalse(menu(folder, 124, 36).contains("rekord"));
    }

    @Test
    void menuPokazujeNajdluzszeNieoszukanePanowanie(@TempDir Path folder) throws Exception {
        ZapisGry.zapisz(zakonczona(183, false), ZapisGry.plikSlotu(folder, 1));
        ZapisGry.zapisz(zakonczona(47, false), ZapisGry.plikSlotu(folder, 2));
        ZapisGry.zapisz(zakonczona(999, true), ZapisGry.plikSlotu(folder, 3));
        assertEquals(183, ZapisGry.rekord(folder, ZapisGry.sloty(folder)), "oszukana gra się nie liczy");
        String ekran = menu(folder, 124, 36);
        assertTrue(ekran.contains("rekord"), ekran);
        for (String wiersz : CyfryRekordu.wiersze(183)) {
            assertTrue(ekran.contains(wiersz.strip()), "brak wiersza cyfr: " + wiersz + "\n" + ekran);
        }
    }

    @Test
    void rekordZostajePoNadpisaniuSlotu(@TempDir Path folder) throws Exception {
        ZapisGry.zapiszRekord(folder, zakonczona(120, false));
        ZapisGry.zapiszRekord(folder, zakonczona(80, false));
        ZapisGry.zapiszRekord(folder, zakonczona(500, true));
        assertEquals("120", Files.readString(ZapisGry.plikRekordu(folder)).trim(), "gorszy i oszukany nie nadpisują");
        assertEquals(120, ZapisGry.rekord(folder, ZapisGry.sloty(folder)));
    }

    @Test
    void rekordMiesciSieWNajmniejszymOknie(@TempDir Path folder) throws Exception {
        ZapisGry.zapiszRekord(folder, zakonczona(888, false));
        Aplikacja a = new Aplikacja(new KonsolaBezEkranu(Aplikacja.MIN_SZER, Aplikacja.MIN_WYS), folder, 7L,
                folder.resolve("claude"));
        a.rysuj();
        String ekran = a.klatka().tekst();
        assertTrue(ekran.contains("rekord") && ekran.contains("dni"), ekran);
        assertEquals(0, a.klatka().pozaEkranem(), ekran);
    }

    @Test
    void kolorOdCzerwieniPrzezZielenDoBlekitu() {
        assertEquals(0xFF0000, CyfryRekordu.kolor(0));
        assertEquals(0x00FF00, CyfryRekordu.kolor(180));
        assertEquals(0x00FF00, CyfryRekordu.kolor(200), "do 200 zielony");
        int blekit = CyfryRekordu.kolor(201);
        assertTrue((blekit & 0xFF) > 200 && ((blekit >> 8) & 0xFF) > 200 && (blekit >> 16) == 0,
                "powyżej 200 morski błękit: " + Integer.toHexString(blekit));
        int polowa = CyfryRekordu.kolor(90);
        assertTrue((polowa >> 16) > 200 && ((polowa >> 8) & 0xFF) > 200, "w połowie żółty");
    }

    @Test
    void cyfryMajaRownaWysokoscISzerokosc() {
        for (int n = 0; n <= 9; n++) {
            var wiersze = CyfryRekordu.wiersze(n);
            assertEquals(CyfryRekordu.WYS, wiersze.size());
            int szer = wiersze.get(0).length();
            for (String w : wiersze) {
                assertEquals(szer, w.length(), "cyfra " + n);
            }
        }
    }
}
