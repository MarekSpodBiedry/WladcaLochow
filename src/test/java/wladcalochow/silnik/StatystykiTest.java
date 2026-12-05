package wladcalochow.silnik;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.Field;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import wladcalochow.model.BilansDnia;
import wladcalochow.model.Walka;

/** Statystyki panowania: liczby z całej gry muszą zgadzać się z sumą dni liczoną osobno, obok gry. */
class StatystykiTest {

    private static final int[] ZIARNA = {1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12};
    private static final int MAKS_DNI = 1000;

    /** Własne liczenie testu: sumy z bilansów każdego dnia, bez udziału klasy Statystyki. */
    private static final class Przebieg {
        int dni;
        int wygrane;
        int przegrane;
        int lapowki;
        int zlotoLapowek;
        int spokojne;
        int serie;
        int najdluzszaSeria;
        int przychody;
        int wydatki;
        int najwiecejZlota;
        int stracone;
        int zatrudnieni;
        int polegli;
        int odeszli;
    }

    private static Gra rozpoczeta(long ziarno) {
        Gra gra = Gra.nowa(ziarno);
        gra.rozpocznij(gra.getStartowiFinansow().get(0), gra.getStartowiPracy().get(0));
        return gra;
    }

    /** Gra pasywna do końca: gracz nie wydaje żadnych rozkazów, loch w końcu upada. */
    private static Przebieg zagrajDoKonca(Gra gra) {
        Przebieg p = new Przebieg();
        while (!gra.czyKoniecGry() && p.dni < MAKS_DNI) {
            gra.rozegrajPoranek();
            Walka walka = gra.rozpocznijObrone();
            while (walka != null && !walka.czyZakonczona()) {
                gra.krokWalki();
            }
            gra.zakonczDzien();
            policz(p, gra.getDzien().getBilans());
            if (!gra.czyKoniecGry()) {
                gra.rozpocznijDzien();
            }
        }
        return p;
    }

    private static void policz(Przebieg p, BilansDnia b) {
        p.dni++;
        switch (b.getObrona()) {
            case WYGRANA -> {
                p.wygrane++;
                p.serie++;
                p.najdluzszaSeria = Math.max(p.najdluzszaSeria, p.serie);
            }
            case PRZEGRANA, BEZ_OBRONCOW -> {
                p.przegrane++;
                p.serie = 0;
            }
            case PRZEKUPSTWO -> {
                p.lapowki++;
                p.zlotoLapowek += b.getLapowka();
            }
            case SPOKOJ -> p.spokojne++;
            case NIEROZEGRANA -> {
            }
        }
        p.przychody += b.przychody();
        p.wydatki += b.wydatki();
        p.najwiecejZlota = Math.max(p.najwiecejZlota, b.getZlotoWieczorem());
        p.stracone += b.getSkradzione() + b.getSpladrowane();
        p.zatrudnieni += b.getZatrudnieni().size();
        p.polegli += b.getPolegli().size();
        p.odeszli += b.getOdeszli().size();
    }

    /** Wszystkie liczby ze Statystyk po kolei, do porównania dwóch obiektów. */
    private static List<Integer> liczby(Statystyki s) {
        return List.of(s.getObronyWygrane(), s.getObronyPrzegrane(), s.getLapowki(), s.getZlotoLapowek(),
                s.getSpokojneDni(), s.getNajdluzszaSeriaWygranych(), s.getZarobioneZloto(), s.getWydaneZloto(),
                s.getNajwiecejZlota(), s.getStraconeZloto(), s.getPotworyZatrudnione(), s.getPotworyPolegle(),
                s.getPotworyOdeszle());
    }

    private static List<Integer> liczby(Przebieg p) {
        return List.of(p.wygrane, p.przegrane, p.lapowki, p.zlotoLapowek, p.spokojne, p.najdluzszaSeria,
                p.przychody, p.wydatki, p.najwiecejZlota, p.stracone, p.zatrudnieni, p.polegli, p.odeszli);
    }

    @Test
    void obronyDajaSumeRozegranychDni() {
        for (int ziarno : ZIARNA) {
            Gra gra = rozpoczeta(ziarno);
            Przebieg p = zagrajDoKonca(gra);
            Statystyki s = gra.getStatystyki();

            assertTrue(gra.czyKoniecGry(), "ziarno " + ziarno + ": gra pasywna powinna się skończyć");
            assertEquals(gra.getNumerDnia(), p.dni, "ziarno " + ziarno);
            assertEquals(p.dni, s.getObronyWygrane() + s.getObronyPrzegrane() + s.getLapowki() + s.getSpokojneDni(),
                    "ziarno " + ziarno + ": wygrane + przegrane + łapówki + spokojne dni = dni");
        }
    }

    @Test
    void liczbySaWzajemnieSpojne() {
        for (int ziarno : ZIARNA) {
            Gra gra = rozpoczeta(ziarno);
            int potworyNaStarcie = gra.getLoch().getListaPotworow().size();
            zagrajDoKonca(gra);
            Statystyki s = gra.getStatystyki();
            String opis = "ziarno " + ziarno;

            assertTrue(s.getNajdluzszaSeriaWygranych() <= s.getObronyWygrane(), opis + ": seria <= wygrane");
            assertTrue(s.getNajwiecejZlota() >= gra.getLoch().getSkarbiec().getZloto(),
                    opis + ": rekord złota >= złoto na koniec");
            assertTrue(s.getPotworyPolegle() + s.getPotworyOdeszle() <= s.getPotworyZatrudnione() + potworyNaStarcie,
                    opis + ": polegli + odeszli <= zatrudnieni + załoga na starcie");
        }
    }

    @Test
    void sumyZgadzajSieZDwochStron() {
        for (int ziarno : ZIARNA) {
            Gra gra = rozpoczeta(ziarno);
            Przebieg p = zagrajDoKonca(gra);
            assertEquals(liczby(p), liczby(gra.getStatystyki()), "ziarno " + ziarno);
        }
    }

    @Test
    void statystykiPrzetrwajaZapisIWczytanie(@TempDir Path folder) throws Exception {
        Gra gra = rozpoczeta(4);
        zagrajDoKonca(gra);
        Path plik = ZapisGry.plikSlotu(folder, 1);

        ZapisGry.zapisz(gra, plik);
        Gra wczytana = ZapisGry.wczytaj(plik).orElseThrow();

        assertEquals(liczby(gra.getStatystyki()), liczby(wczytana.getStatystyki()));
    }

    @Test
    void staryZapisBezStatystykGraDalejILiczyOdZera() throws Exception {
        Gra gra = rozpoczeta(4);
        Field pole = Gra.class.getDeclaredField("statystyki");
        pole.setAccessible(true);
        pole.set(gra, null);

        Przebieg p = zagrajDoKonca(gra);

        assertNotNull(gra.getStatystyki());
        assertEquals(liczby(p), liczby(gra.getStatystyki()));
    }

    @Test
    void getterNaStarymZapisieNieZwracaNull() throws Exception {
        Gra gra = rozpoczeta(7);
        Field pole = Gra.class.getDeclaredField("statystyki");
        pole.setAccessible(true);
        pole.set(gra, null);

        assertEquals(0, gra.getStatystyki().getObronyWygrane());
        assertEquals(0, gra.getStatystyki().getZarobioneZloto());
    }
}
