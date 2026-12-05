package wladcalochow.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import wladcalochow.model.DzienGry;
import wladcalochow.model.Loch;
import wladcalochow.model.Potwor;
import wladcalochow.silnik.Gra;

/** Okno „Skróty klawiszowe” (klawisz ?): otwiera się na każdym ekranie, mieści się i nie zdradza ukrytych skrótów. */
class OknoSkrotowTest {

    private static final String TYTUL_OKNA = "Skróty klawiszowe";

    private static Aplikacja nowa(Path katalog, int szer, int wys) {
        Aplikacja a = new Aplikacja(new KonsolaBezEkranu(szer, wys), katalog, 7L, katalog.resolve("claude"));
        a.rysuj();
        return a;
    }

    private static Aplikacja poranek(Path katalog, int szer, int wys) {
        Aplikacja a = nowa(katalog, szer, wys);
        Gra gra = Gra.nowa(7);
        gra.rozpocznij(gra.getStartowiFinansow().get(0), gra.getStartowiPracy().get(0));
        a.pokazGre(gra, 0);
        a.rysuj();
        return a;
    }

    static void znak(Aplikacja a, char znak) {
        a.obsluz(new Wejscie.Znak(znak));
        a.rysuj();
    }

    static void klawisz(Aplikacja a, Wejscie.Rodzaj rodzaj) {
        a.obsluz(new Wejscie.Klawisz(rodzaj));
        a.rysuj();
    }

    /** Gra bez samouczka idzie Enterem (a okna zamyka Esc), aż na ekranie pojawi się podany napis. */
    static Aplikacja graDoEkranu(Path katalog, int szer, int wys, String napis) {
        Aplikacja a = poranek(katalog, szer, wys);
        // Napis bywa widać też pod otwartym oknem (np. przycisk „Następny dzień” w podsumowaniu), więc okno musi być zamknięte.
        for (int krok = 0; krok < 400 && (a.czyDialog() || !a.klatka().tekst().contains(napis)); krok++) {
            klawisz(a, a.czyDialog() ? Wejscie.Rodzaj.ESC : Wejscie.Rodzaj.ENTER);
        }
        assertFalse(a.czyDialog());
        assertTrue(a.klatka().tekst().contains(napis), "gra nie doszła do ekranu: " + napis);
        return a;
    }

    /** Rano zabiera lochowi potwory i złoto, aż loch upadnie, a potem zamyka okno „Loch upadł”. */
    static Aplikacja graDoKonca(Path katalog, int szer, int wys) {
        Aplikacja a = poranek(katalog, szer, wys);
        Gra gra = a.gra();
        for (int krok = 0; krok < 3000 && !gra.czyKoniecGry(); krok++) {
            if (!a.czyDialog() && gra.getDzien().getFaza() == DzienGry.Faza.PORANEK) {
                Loch loch = gra.getLoch();
                for (Potwor potwor : new ArrayList<>(loch.getListaPotworow())) {
                    loch.usun(potwor);
                }
                loch.getSkarbiec().wyplac(loch.getSkarbiec().getZloto());
            }
            klawisz(a, Wejscie.Rodzaj.ENTER);
        }
        assertTrue(gra.czyKoniecGry(), "loch miał upaść");
        assertTrue(a.klatka().tekst().contains("Loch upadł"), a.klatka().tekst());
        klawisz(a, Wejscie.Rodzaj.ESC);
        assertFalse(a.czyDialog());
        return a;
    }

    private static void sprawdzOtwieranie(Aplikacja a, String ekran) {
        assertFalse(a.czyDialog(), ekran);
        znak(a, '?');
        assertTrue(a.czyDialog(), "? nie otworzył okna: " + ekran);
        assertTrue(a.klatka().tekst().contains(TYTUL_OKNA), ekran + "\n" + a.klatka().tekst());
        klawisz(a, Wejscie.Rodzaj.ESC);
        assertFalse(a.czyDialog(), "Esc nie zamknął okna: " + ekran);
    }

    @Test
    void pytajnikOtwieraOknoNaKazdymEkranie(@TempDir Path katalog) {
        sprawdzOtwieranie(nowa(katalog.resolve("menu"), 124, 36), "menu główne");
        sprawdzOtwieranie(poranek(katalog.resolve("rano"), 124, 36), "poranek");
        sprawdzOtwieranie(graDoEkranu(katalog.resolve("walka"), 124, 36, "Przewiń do końca"), "walka");
        sprawdzOtwieranie(graDoEkranu(katalog.resolve("wieczor"), 124, 36, "Następny dzień"), "wieczór");
        sprawdzOtwieranie(graDoKonca(katalog.resolve("koniec"), 124, 36), "koniec gry");
    }

    @Test
    void oknoNieWspominaOClaudzieAniOEkspercie() {
        for (Doradca.Strona strona : Skroty.STRONY) {
            String tekst = (strona.tytul() + " " + String.join(" ", strona.akapity())).toLowerCase();
            assertFalse(tekst.contains("claude"), strona.tytul());
            assertFalse(tekst.contains("ekspert"), strona.tytul());
        }
    }

    @Test
    void kazdaStronaMiesciSieWNajmniejszymTerminalu(@TempDir Path katalog) {
        int szer = Aplikacja.MIN_SZER;
        int wys = Aplikacja.MIN_WYS;
        Aplikacja a = nowa(katalog, szer, wys);
        znak(a, '?');
        int stron = Skroty.STRONY.size();
        for (int numer = 1; numer <= stron; numer++) {
            Doradca.Strona strona = Skroty.STRONY.get(numer - 1);
            String ekran = a.klatka().tekst();
            String opis = "strona " + numer + "\n" + ekran;
            assertTrue(ekran.contains(strona.tytul() + " · " + numer + "/" + stron), opis);
            assertFalse(ekran.contains("…"), "przycięty tekst: " + opis);
            assertEquals(0, a.klatka().pozaEkranem(), "tekst poza ekranem: " + opis);
            List<String> akapity = strona.akapity();
            String ostatni = akapity.get(akapity.size() - 1);
            String ostatnieSlowo = ostatni.substring(ostatni.lastIndexOf(' ') + 1);
            assertTrue(ekran.contains(ostatnieSlowo), "brakuje końca strony: " + opis);
            for (int[] s : a.prostokatyStref()) {
                assertTrue(s[0] >= 0 && s[1] >= 0 && s[0] + s[2] <= szer && s[1] + s[3] <= wys, opis);
            }
            if (numer < stron) {
                klawisz(a, Wejscie.Rodzaj.ENTER); // Dalej
            }
        }
        assertTrue(a.klatka().tekst().contains("Zamknij"), a.klatka().tekst());
    }

    @Test
    void pytajnikWOknieNicNieRobiCIEDalejDzialajaRano(@TempDir Path katalog) {
        Aplikacja a = poranek(katalog, 124, 36);
        znak(a, '?');
        String przed = a.klatka().tekst();
        znak(a, '?');
        assertTrue(a.czyDialog());
        assertEquals(przed, a.klatka().tekst(), "? w otwartym oknie nic nie zmienia");
        klawisz(a, Wejscie.Rodzaj.ESC);

        assertTrue(a.dostepneSkroty().containsAll(List.of('c', 'e')), "C i E dalej są skrótami rano");
        assertFalse(a.klatka().tekst().contains("Co zrobiłby ekspert"));
        znak(a, 'e');
        assertTrue(a.klatka().tekst().contains("Co zrobiłby ekspert"), a.klatka().tekst());
    }
}
