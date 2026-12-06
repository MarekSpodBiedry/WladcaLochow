package wladcalochow.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import wladcalochow.model.Loch;
import wladcalochow.model.Ogr;
import wladcalochow.model.Potwor;
import wladcalochow.silnik.Gra;

/** W liście potworów pełny loch (12) ma klawisz dla każdego: 1–9, a dalej A, B, C. */
class PelnyLochKlawiszeTest {

    @Test
    void symboleNumerow() {
        assertEquals("9", Dialog.symbolNumeru(9));
        assertEquals("A", Dialog.symbolNumeru(10));
        assertEquals("C", Dialog.symbolNumeru(12));
        assertEquals(null, Dialog.symbolNumeru(13));
        assertEquals(10, Dialog.numerZnaku('a'));
        assertEquals(12, Dialog.numerZnaku('C'));
        assertEquals(0, Dialog.numerZnaku('d'));
    }

    @Test
    void klawiszCOtwieraDwunastegoPotworaWNajmniejszymOknie(@TempDir Path katalog) {
        Gra gra = Gra.nowa(7);
        gra.rozpocznij(gra.getStartowiFinansow().get(0), gra.getStartowiPracy().get(0));
        Loch loch = gra.getLoch();
        for (int i = 0; loch.wolneMiejsca() > 0; i++) {
            loch.zatrudnij(new Ogr("Ogr" + (char) ('A' + i), 20 + i, 100, 30, 10));
        }
        assertEquals(12, loch.getListaPotworow().size() + loch.naWyprawie().size());
        Aplikacja a = new Aplikacja(new KonsolaBezEkranu(Aplikacja.MIN_SZER, Aplikacja.MIN_WYS), katalog, 7L,
                katalog.resolve("claude"));
        a.pokazGre(gra, 0);
        a.rysuj();
        a.obsluz(new Wejscie.Znak('o'));
        a.rysuj();
        List<Potwor> wedlugMocy = Aplikacja.wedlugMocy(loch.getListaPotworow());
        String ostatni = wedlugMocy.get(11).getImie();
        String ekran = a.klatka().tekst();
        assertTrue(ekran.lines().anyMatch(l -> l.matches(".*\\bC\\s+(\\P{L}{1,2}\\s+)?" + ostatni + "\\b.*")),
                "dwunasty potwór ma klawisz C:\n" + ekran);
        a.obsluz(new Wejscie.Znak('c'));
        a.rysuj();
        assertTrue(a.klatka().tekst().contains("Premia") && a.klatka().tekst().contains(ostatni),
                "C otwiera okno dwunastego potwora:\n" + a.klatka().tekst());
    }
}
