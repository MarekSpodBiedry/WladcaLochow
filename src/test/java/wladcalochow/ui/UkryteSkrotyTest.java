package wladcalochow.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import wladcalochow.silnik.Gra;

/** Claude (C) i rady eksperta (E) są ukryte: gra o nich nie mówi, ale oba klawisze działają. */
class UkryteSkrotyTest {

    private static void znak(Aplikacja a, char znak) {
        a.obsluz(new Wejscie.Znak(znak));
        a.rysuj();
    }

    @Test
    void menuNiePokazujeClaudeaAleCGoWlaczaIWtedyWidac(@TempDir Path katalog) {
        Aplikacja a = new Aplikacja(new KonsolaBezEkranu(124, 36), katalog, 7L, katalog.resolve("claude"));
        a.rysuj();
        assertFalse(a.klatka().tekst().contains("Claude"), a.klatka().tekst());
        znak(a, 'c');
        znak(a, '2');
        assertTrue(a.klatka().tekst().contains("Claude: wł."), "po C widać, że Claude jest włączony");
        znak(a, 'c');
        assertFalse(a.klatka().tekst().contains("Claude"), "po drugim C przycisk znika");
    }

    @Test
    void ranoNieMaPodpowiedziOEAleEDziala(@TempDir Path katalog) {
        Aplikacja a = new Aplikacja(new KonsolaBezEkranu(170, 48), katalog, 7L, katalog.resolve("claude"));
        Gra gra = Gra.nowa(7);
        gra.rozpocznij(gra.getStartowiFinansow().get(0), gra.getStartowiPracy().get(0));
        a.pokazGre(gra, 0);
        a.rysuj();
        String ekran = a.klatka().tekst();
        assertFalse(ekran.contains("E: rady"), ekran);
        assertFalse(ekran.toLowerCase().contains("ekspert"), ekran);
        znak(a, 'e');
        znak(a, '2');
        assertTrue(a.klatka().tekst().contains("Co zrobiłby ekspert"), "E dalej włącza rady");
    }

    private static Aplikacja poranek(Path katalog) {
        Aplikacja a = new Aplikacja(new KonsolaBezEkranu(124, 36), katalog, 7L, katalog.resolve("claude"));
        Gra gra = Gra.nowa(7);
        gra.rozpocznij(gra.getStartowiFinansow().get(0), gra.getStartowiPracy().get(0));
        a.pokazGre(gra, 0);
        a.rysuj();
        return a;
    }

    @Test
    void zwyklaGraNieJestOszukana(@TempDir Path katalog) {
        Aplikacja a = poranek(katalog);
        znak(a, 'm');
        assertFalse(a.gra().czyOszukana());
    }

    @Test
    void nacisniecieEOznaczaGreJakoOszukanaNawetPoWylaczeniu(@TempDir Path katalog) {
        Aplikacja a = poranek(katalog);
        znak(a, 'e');
        znak(a, '2');
        znak(a, 'e');
        assertTrue(a.gra().czyOszukana());
    }

    @Test
    void nacisniecieCWGrzeOznaczaGreJakoOszukana(@TempDir Path katalog) {
        Aplikacja a = poranek(katalog);
        znak(a, 'c');
        znak(a, '2');
        znak(a, 'c');
        assertTrue(a.gra().czyOszukana());
    }

    @Test
    void oszukanaGraZostajeOszukanaPoZapisieIWczytaniu(@TempDir Path katalog) throws Exception {
        Gra gra = Gra.nowa(7);
        gra.rozpocznij(gra.getStartowiFinansow().get(0), gra.getStartowiPracy().get(0));
        gra.oznaczOszukana();
        Path plik = wladcalochow.silnik.ZapisGry.plikSlotu(katalog, 1);
        wladcalochow.silnik.ZapisGry.zapisz(gra, plik);
        Gra wczytana = wladcalochow.silnik.ZapisGry.sloty(katalog).get(0).gra().orElseThrow();
        assertTrue(wczytana.czyOszukana());

        // Lista slotów to pokazuje.
        Aplikacja a = new Aplikacja(new KonsolaBezEkranu(124, 36), katalog, 7L, katalog.resolve("claude"));
        a.rysuj();
        znak(a, 'w');
        assertTrue(a.klatka().tekst().contains("oszukana"), a.klatka().tekst());
    }

    private static void wpisz(Aplikacja a, String cyfry) {
        for (char c : cyfry.toCharArray()) {
            znak(a, c);
        }
    }

    @Test
    void kodPiWPomocyZdejmujeEtykieteOszukana(@TempDir Path katalog) {
        Aplikacja a = poranek(katalog);
        znak(a, 'e');
        znak(a, '2');
        assertTrue(a.gra().czyOszukana());
        znak(a, 'h');
        assertTrue(a.czyDialog(), "H otwiera Pomoc");
        wpisz(a, Aplikacja.KOD_PI);
        assertFalse(a.gra().czyOszukana(), "kod w Pomocy zdejmuje etykietę");
        assertTrue(a.czyDialog(), "cyfry nie przewracają stron ani nie zamykają Pomocy");
    }

    @Test
    void kodPiPozaPomocaNicNieRobi(@TempDir Path katalog) {
        Aplikacja a = poranek(katalog);
        znak(a, 'e');
        znak(a, '2');
        wpisz(a, Aplikacja.KOD_PI);
        assertTrue(a.gra().czyOszukana(), "na ekranie gry kod nie działa");
        znak(a, '?');
        wpisz(a, Aplikacja.KOD_PI);
        assertTrue(a.gra().czyOszukana(), "w oknie skrótów kod nie działa");
    }

    @Test
    void ostrzezenieMaAnulujNaStarcieIAnulowanieNicNieZmienia(@TempDir Path katalog) {
        Aplikacja a = poranek(katalog);
        znak(a, 'e');
        String ekran = a.klatka().tekst();
        assertTrue(a.czyDialog() && ekran.contains("unieważni"), ekran);
        assertTrue(ekran.lines().anyMatch(l -> l.contains("▶") && l.contains("Anuluj")), "Anuluj zaznaczone na start");
        a.obsluz(new Wejscie.Klawisz(Wejscie.Rodzaj.ENTER));
        a.rysuj();
        assertFalse(a.czyDialog());
        assertFalse(a.gra().czyOszukana(), "Anuluj nie oszukuje");
        assertFalse(a.klatka().tekst().contains("Co zrobiłby ekspert"), "Anuluj nie włącza rad");
        znak(a, 'c');
        znak(a, '1');
        assertFalse(a.gra().czyOszukana(), "to samo dla C");
    }

    @Test
    void wOszukanejGrzeNieMaJuzOstrzezenia(@TempDir Path katalog) {
        Aplikacja a = poranek(katalog);
        a.gra().oznaczOszukana();
        znak(a, 'e');
        assertFalse(a.czyDialog(), "gra już oszukana, więc E działa od razu");
        assertTrue(a.klatka().tekst().contains("Co zrobiłby ekspert"));
    }

    @Test
    void graPamietaDzienPierwszejPomocyIDoRekorduLiczySieTylkoWczesniej(@TempDir Path katalog) throws Exception {
        Gra gra = Gra.nowa(7);
        gra.rozpocznij(gra.getStartowiFinansow().get(0), gra.getStartowiPracy().get(0));
        // Dzień 6 ustawiony wprost, żeby nie rozgrywać pięciu dni.
        java.lang.reflect.Field numer = Gra.class.getDeclaredField("numerDnia");
        numer.setAccessible(true);
        numer.set(gra, 6);
        int dzien = gra.getNumerDnia();
        gra.oznaczOszukana();
        gra.oznaczOszukana();
        assertEquals(dzien, gra.getDzienOszukania(), "liczy się pierwszy raz");
        assertEquals(dzien - 1, gra.dniDoRekordu());
        gra.odznaczOszukana();
        assertEquals(0, gra.getDzienOszukania());
        assertEquals(gra.getNumerDnia(), gra.dniDoRekordu(), "po kodzie pi liczy się całe panowanie");
    }

    @Test
    void pomocNieWspominaOKlawiszuE() {
        for (Doradca.Strona strona : Doradca.STRONY) {
            for (String akapit : strona.akapity()) {
                assertFalse(akapit.contains("Klawisz E") || akapit.toLowerCase().contains("ekspert"), akapit);
            }
        }
    }
}
