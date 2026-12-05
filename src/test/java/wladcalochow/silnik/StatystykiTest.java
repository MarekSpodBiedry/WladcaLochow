package wladcalochow.silnik;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.Field;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import wladcalochow.model.BilansDnia;
import wladcalochow.model.Potwor;
import wladcalochow.model.Walka;
import wladcalochow.model.strategia.Postawa;
import wladcalochow.model.strategia.Rozkaz;
import wladcalochow.model.strategia.Ulepszenie;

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
        int kopalnia;
        int lupy;
        int zold;
        int pensje;
        int rekrutacja;
        int rozkazy;
        int awanse;
        int ministrowie;
        int najlepszyDzien = Integer.MIN_VALUE;
        int najgorszyDzien = Integer.MAX_VALUE;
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
        p.kopalnia += b.getKopalnia();
        p.lupy += b.getLupy();
        p.zold += b.getZold();
        p.pensje += b.getPensje();
        p.rekrutacja += b.getRekrutacja();
        p.rozkazy += b.getRozkazy();
        p.awanse += b.getAwanse().size();
        p.ministrowie += b.getOdeszliMinistrowie().size();
        int zmiana = b.getZlotoWieczorem() - b.getZlotoRano();
        p.najlepszyDzien = Math.max(p.najlepszyDzien, zmiana);
        p.najgorszyDzien = Math.min(p.najgorszyDzien, zmiana);
    }

    /** Wszystkie liczby ze Statystyk po kolei, do porównania dwóch obiektów. */
    private static List<Integer> liczby(Statystyki s) {
        return List.of(s.getObronyWygrane(), s.getObronyPrzegrane(), s.getLapowki(), s.getZlotoLapowek(),
                s.getSpokojneDni(), s.getNajdluzszaSeriaWygranych(), s.getZarobioneZloto(), s.getWydaneZloto(),
                s.getNajwiecejZlota(), s.getStraconeZloto(), s.getPotworyZatrudnione(), s.getPotworyPolegle(),
                s.getPotworyOdeszle(), s.getDni(), s.getKopalnia(), s.getLupy(), s.getZold(), s.getPensje(),
                s.getRekrutacja(), s.getRozkazy(), s.getAwanse(), s.getMinistrowieOdeszli(), s.getNajlepszyDzien(),
                s.getNajgorszyDzien());
    }

    /** Liczby rozkazów ze Statystyk po kolei. */
    private static List<Integer> liczbyRozkazow(Statystyki s) {
        return List.of(s.getRozkazyRazem(), s.getZmianyMinistraFinansow(), s.getZmianyMinistraPracy(),
                s.getZmianyLimituRekrutacji(), s.getZmianyPostawy(), s.getPremie(), s.getZwolnienia(),
                s.getZwolnieniRanni(), s.getLeczenia(), s.getWyprawy(), s.getPotworyNaWyprawach(), s.getInwestycje(),
                s.getZwiady(), s.getUlepszenia());
    }

    private static List<Integer> liczby(Przebieg p) {
        return List.of(p.wygrane, p.przegrane, p.lapowki, p.zlotoLapowek, p.spokojne, p.najdluzszaSeria,
                p.przychody, p.wydatki, p.najwiecejZlota, p.stracone, p.zatrudnieni, p.polegli, p.odeszli,
                p.dni, p.kopalnia, p.lupy, p.zold, p.pensje, p.rekrutacja, p.rozkazy, p.awanse, p.ministrowie,
                p.najlepszyDzien, p.najgorszyDzien);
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

    /** Wydane złoto musi składać się dokładnie z części, które pokazujemy osobno. */
    @Test
    void wydaneZlotoToSumaSwoichCzesci() {
        for (int ziarno : ZIARNA) {
            Gra gra = rozpoczeta(ziarno);
            zagrajDoKonca(gra);
            Statystyki s = gra.getStatystyki();

            assertEquals(s.getWydaneZloto(), s.getPensje() + s.getRekrutacja() + s.getRozkazy() + s.getZlotoLapowek()
                    + s.getStraconeZloto() + s.getZold(), "ziarno " + ziarno);
            assertTrue(s.getNajlepszyDzien() >= s.getNajgorszyDzien(), "ziarno " + ziarno);
        }
    }

    /** Rozkazy wydane przez gracza testowego, policzone obok gry (po nazwie rodzaju rozkazu). */
    private static final class Rozkazy {
        final Map<String, Integer> poRodzaju = new HashMap<>();
        int razem;
        int zwolnieniRanni;
        int potworyNaWyprawach;

        int ile(Class<? extends Rozkaz> rodzaj) {
            return poRodzaju.getOrDefault(rodzaj.getSimpleName(), 0);
        }
    }

    /** Pomysły na dziś: po jednym rozkazie każdego rodzaju, zaczynając od innego w każdym dniu. */
    private static List<Rozkaz> pomysly(Gra gra, int dzien) {
        List<Rozkaz> p = new ArrayList<>();
        List<Potwor> potwory = gra.getLoch().getListaPotworow();
        p.add(new Rozkaz.ZmianaPostawy(Postawa.values()[dzien % Postawa.values().length]));
        p.add(new Rozkaz.LimitRekrutacji(25 * (dzien % 5)));
        p.add(new Rozkaz.ZakupUlepszenia(Ulepszenie.values()[dzien % Ulepszenie.values().length]));
        p.add(new Rozkaz.DokladnyZwiad());
        p.add(new Rozkaz.Inwestycja(20));
        var finansow = gra.getDzien().getKandydaciFinansow();
        var pracy = gra.getDzien().getKandydaciPracy();
        p.add(new Rozkaz.ZmianaMinistraFinansow(finansow.get(dzien % finansow.size())));
        p.add(new Rozkaz.ZmianaMinistraPracy(pracy.get(dzien % pracy.size())));
        if (!potwory.isEmpty()) {
            p.add(new Rozkaz.Premia(potwory.get(dzien % potwory.size())));
            potwory.stream().filter(Potwor::czyRanny).findFirst().ifPresent(r -> p.add(new Rozkaz.Szpital(r)));
            if (potwory.size() > 4) {
                p.add(new Rozkaz.Zwolnienie(potwory.get(0)));
                p.add(new Rozkaz.Wyprawa(potwory.stream().filter(x -> !x.czyRanny()).limit(2).toList()));
            }
        }
        Collections.rotate(p, -dzien);
        return p;
    }

    /** Gra, w której gracz co dzień wydaje, co się da, a test liczy każdy udany rozkaz sam. */
    private static Rozkazy zagrajZRozkazami(Gra gra, int maksDni) {
        Rozkazy wydane = new Rozkazy();
        for (int d = 0; d < maksDni && !gra.czyKoniecGry(); d++) {
            gra.getLoch().getSkarbiec().wplac(500);
            for (Rozkaz rozkaz : pomysly(gra, gra.getNumerDnia())) {
                if (gra.getDzien().maRozkazy() && gra.powodOdmowy(rozkaz) == null) {
                    wydane.razem++;
                    wydane.poRodzaju.merge(rozkaz.getClass().getSimpleName(), 1, Integer::sum);
                    if (rozkaz instanceof Rozkaz.Zwolnienie z && z.potwor().czyRanny()) {
                        wydane.zwolnieniRanni++;
                    }
                    if (rozkaz instanceof Rozkaz.Wyprawa w) {
                        wydane.potworyNaWyprawach += w.potwory().size();
                    }
                    gra.wykonajRozkaz(rozkaz);
                }
            }
            gra.rozegrajPoranek();
            Walka walka = gra.rozpocznijObrone();
            while (walka != null && !walka.czyZakonczona()) {
                gra.krokWalki();
            }
            gra.zakonczDzien();
            if (!gra.czyKoniecGry()) {
                gra.rozpocznijDzien();
            }
        }
        return wydane;
    }

    @Test
    void rozkazyKazdegoRodzajuSaLiczoneOsobno() {
        Map<String, Integer> lacznie = new HashMap<>();
        for (int ziarno : ZIARNA) {
            Gra gra = rozpoczeta(ziarno);
            Rozkazy w = zagrajZRozkazami(gra, 80);
            Statystyki s = gra.getStatystyki();
            String opis = "ziarno " + ziarno;

            assertEquals(w.razem, s.getRozkazyRazem(), opis);
            assertEquals(w.razem, gra.getDecyzje().size() - 1, opis + ": każdy rozkaz jest też w zapisie decyzji");
            assertEquals(w.ile(Rozkaz.ZmianaPostawy.class), s.getZmianyPostawy(), opis);
            assertEquals(w.ile(Rozkaz.LimitRekrutacji.class), s.getZmianyLimituRekrutacji(), opis);
            assertEquals(w.ile(Rozkaz.ZakupUlepszenia.class), s.getUlepszenia(), opis);
            assertEquals(w.ile(Rozkaz.DokladnyZwiad.class), s.getZwiady(), opis);
            assertEquals(w.ile(Rozkaz.Inwestycja.class), s.getInwestycje(), opis);
            assertEquals(w.ile(Rozkaz.ZmianaMinistraFinansow.class), s.getZmianyMinistraFinansow(), opis);
            assertEquals(w.ile(Rozkaz.ZmianaMinistraPracy.class), s.getZmianyMinistraPracy(), opis);
            assertEquals(w.ile(Rozkaz.Premia.class), s.getPremie(), opis);
            assertEquals(w.ile(Rozkaz.Szpital.class), s.getLeczenia(), opis);
            assertEquals(w.ile(Rozkaz.Zwolnienie.class), s.getZwolnienia(), opis);
            assertEquals(w.zwolnieniRanni, s.getZwolnieniRanni(), opis);
            assertEquals(w.ile(Rozkaz.Wyprawa.class), s.getWyprawy(), opis);
            assertEquals(w.potworyNaWyprawach, s.getPotworyNaWyprawach(), opis);
            assertTrue(s.getZwolnieniRanni() <= s.getZwolnienia(), opis);
            w.poRodzaju.forEach((rodzaj, ile) -> lacznie.merge(rodzaj, ile, Integer::sum));
        }
        // Żeby test nie był pusty: przez wszystkie gry wydano rozkazy każdego z 11 rodzajów.
        assertEquals(11, lacznie.size(), "wydane rodzaje rozkazów: " + lacznie);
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
        zagrajZRozkazami(gra, 60);
        Path plik = ZapisGry.plikSlotu(folder, 1);
        assertTrue(gra.getStatystyki().getRozkazyRazem() > 0, "test ma mieć co zapisać");

        ZapisGry.zapisz(gra, plik);
        Gra wczytana = ZapisGry.wczytaj(plik).orElseThrow();

        assertEquals(liczby(gra.getStatystyki()), liczby(wczytana.getStatystyki()));
        assertEquals(liczbyRozkazow(gra.getStatystyki()), liczbyRozkazow(wczytana.getStatystyki()));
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
