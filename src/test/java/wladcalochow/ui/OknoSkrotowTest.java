package wladcalochow.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import wladcalochow.model.DzienGry;
import wladcalochow.model.Loch;
import wladcalochow.model.Potwor;
import wladcalochow.silnik.Gra;
import wladcalochow.silnik.ZapisGry;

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

    /** Gra Enterem (okna zamyka Esc), aż otworzy się okno o podanym tytule. */
    static Aplikacja graDoOkna(Path katalog, String tytul) {
        Aplikacja a = poranek(katalog, 124, 36);
        for (int krok = 0; krok < 400 && !(a.czyDialog() && a.klatka().tekst().contains(tytul)); krok++) {
            klawisz(a, a.czyDialog() ? Wejscie.Rodzaj.ESC : Wejscie.Rodzaj.ENTER);
        }
        assertTrue(a.czyDialog() && a.klatka().tekst().contains(tytul), "nie doszło do okna: " + tytul);
        return a;
    }

    /** Rano zabiera lochowi potwory i złoto, aż loch upadnie, a potem zamyka okno „Loch upadł”. */
    static Aplikacja graDoKonca(Path katalog, int szer, int wys) {
        Aplikacja a = graDoUpadku(katalog, szer, wys);
        klawisz(a, Wejscie.Rodzaj.ESC);
        assertFalse(a.czyDialog());
        return a;
    }

    /** Jak wyżej, ale okno „Loch upadł” zostaje otwarte. */
    static Aplikacja graDoUpadku(Path katalog, int szer, int wys) {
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
        znak(a, '2'); // ostrzeżenie: Włącz mimo to
        assertTrue(a.klatka().tekst().contains("Co zrobiłby ekspert"), a.klatka().tekst());
    }

    // ---- test 2: nic nie brakuje na paskach ----

    /** Akapit okna, który zaczyna się od podanej etykiety (np. „Poranek:”). */
    private static String akapit(String etykieta) {
        return Skroty.STRONY.stream().flatMap(s -> s.akapity().stream())
                .filter(a -> a.startsWith(etykieta)).findFirst()
                .orElseThrow(() -> new AssertionError("okno skrótów nie ma akapitu: " + etykieta));
    }

    /** Każdy klawisz z paska (poza C i E, które zostają ukryte, i ?, który ma własny akapit) jest w akapicie ekranu. */
    private static void sprawdzPasek(Aplikacja a, String etykieta) {
        String akapit = akapit(etykieta);
        List<Character> klawisze = a.dostepneSkroty();
        klawisze.removeAll(List.of('c', 'e', '?'));
        assertFalse(klawisze.isEmpty(), etykieta + ": test nie znalazł żadnych klawiszy paska");
        for (char klawisz : klawisze) {
            String duzy = String.valueOf(Character.toUpperCase(klawisz));
            assertTrue(Pattern.compile("(?<![\\p{L}\\d])" + Pattern.quote(duzy) + " (?=\\p{L})").matcher(akapit).find(),
                    etykieta + ": okno skrótów nie opisuje klawisza " + duzy + "\n" + akapit);
        }
    }

    @Test
    void naPaskachNicNieBrakujeWOknieSkrotow(@TempDir Path katalog) throws Exception {
        // Menu: zapis do kontynuacji (K i W aktywne) i nowa wersja (A aktywne).
        Gra zapisana = Gra.nowa(3);
        zapisana.rozpocznij(zapisana.getStartowiFinansow().get(0), zapisana.getStartowiPracy().get(0));
        ZapisGry.zapisz(zapisana, ZapisGry.plikSlotu(katalog.resolve("menu"), 1));
        Aplikacja menu = nowa(katalog.resolve("menu"), 124, 36);
        menu.ustawNowaWersje("12.34.56");
        menu.rysuj();
        sprawdzPasek(menu, "Menu główne:");
        assertTrue(menu.dostepneSkroty().containsAll(List.of('k', 'a', 'w', 'n')), "menu ma mieć wszystkie przyciski");

        sprawdzPasek(poranek(katalog.resolve("rano"), 124, 36), "Poranek:");
        sprawdzPasek(graDoEkranu(katalog.resolve("walka"), 124, 36, "Przewiń do końca"), "Walka:");
        sprawdzPasek(graDoEkranu(katalog.resolve("wieczor"), 124, 36, "Następny dzień"), "Wieczór:");
        sprawdzPasek(graDoKonca(katalog.resolve("koniec"), 124, 36), "Koniec gry:");
    }

    // ---- test 3: cyfry się zgadzają ----

    private static boolean maOpcje(String ekran, int numer, String nazwa) {
        // Między numerem a nazwą może stać emoji (lista potworów).
        return ekran.lines().anyMatch(l -> l.matches(
                ".*\\b" + numer + "\\s+(\\P{L}{1,2}\\s+)?" + Pattern.quote(nazwa) + "(\\s.*|$)"));
    }

    /** Numer, pod którym okno na ekranie pokazuje opcję o podanej nazwie. */
    private static int numerNaEkranie(Aplikacja a, String nazwa) {
        String ekran = a.klatka().tekst();
        for (int numer = 1; numer <= 9; numer++) {
            if (maOpcje(ekran, numer, nazwa)) {
                return numer;
            }
        }
        throw new AssertionError("na ekranie nie ma opcji „" + nazwa + "”:\n" + ekran);
    }

    /** Okno ma na ekranie podany tytuł, a akapit okna skrótów podaje ten sam numer przy każdej nazwie. */
    private static void sprawdzCyfry(Aplikacja a, String tytul, String etykieta, String... nazwy) {
        assertTrue(a.czyDialog() && a.klatka().tekst().contains(tytul), "nie ma okna „" + tytul + "”:\n"
                + a.klatka().tekst());
        String akapit = akapit(etykieta);
        for (String nazwa : nazwy) {
            int numer = numerNaEkranie(a, nazwa);
            assertTrue(Pattern.compile("(?<![\\d–])" + numer + " " + Pattern.quote(nazwa) + "(?![\\p{L}\\d%])")
                            .matcher(akapit).find(),
                    tytul + ": na ekranie opcja „" + nazwa + "” ma numer " + numer + ", a okno skrótów mówi:\n"
                            + akapit);
        }
    }

    private static Aplikacja bogatyPoranek(Path katalog) {
        Aplikacja a = poranek(katalog, 124, 36);
        a.gra().getLoch().getSkarbiec().wplac(5000);
        return a;
    }

    @Test
    void cyfryOknaRozkazowZgadzajaSieZEkranem(@TempDir Path katalog) {
        Aplikacja a = bogatyPoranek(katalog.resolve("budzet"));
        znak(a, 'b');
        sprawdzCyfry(a, "Budżet i inwestycje", "Budżet:", "0%", "25%", "50%", "75%", "100%", "Inwestuj 25%",
                "Inwestuj 50%");

        a = bogatyPoranek(katalog.resolve("postawa"));
        znak(a, 'p');
        sprawdzCyfry(a, "Postawa wobec ataku", "Postawa:", "Pełna obrona", "Odwód", "Przekupstwo", "Dokładny zwiad");

        a = bogatyPoranek(katalog.resolve("ulepszenia"));
        znak(a, 'u');
        sprawdzCyfry(a, "Ulepszenia lochu", "Ulepszenia:", "Kopalnia", "Pułapki", "Zamek skarbca");

        a = bogatyPoranek(katalog.resolve("potwor"));
        znak(a, 'o');
        String najsilniejszy = Aplikacja.wedlugMocy(a.gra().getLoch().getListaPotworow()).get(0).getImie();
        assertEquals(1, numerNaEkranie(a, najsilniejszy), "pierwszy na liście jest najsilniejszy potwór");
        assertTrue(akapit("Potwory:").contains("1–N potwory od najsilniejszego"));
        znak(a, '1');
        sprawdzCyfry(a, najsilniejszy, "Okno potwora:", "Premia", "Zwolnij", "Szpital", "Wyprawa", "Wróć");
    }

    @Test
    void cyfryMinistrowZgadzajaSieZEkranem(@TempDir Path katalog) {
        Aplikacja a = bogatyPoranek(katalog);
        znak(a, 'm');
        DzienGry dzien = a.gra().getDzien();
        int finanse = dzien.getKandydaciFinansow().size();
        int praca = dzien.getKandydaciPracy().size();
        String akapit = akapit("Ministrowie:");
        assertTrue(akapit.contains("1–" + finanse + " kandydaci na Ministra Finansów"), akapit);
        assertTrue(akapit.contains((finanse + 1) + "–" + (finanse + praca) + " kandydaci na Ministra Pracy"), akapit);
        for (int i = 0; i < finanse; i++) {
            assertEquals(i + 1, numerNaEkranie(a, dzien.getKandydaciFinansow().get(i).getImie()));
        }
        for (int i = 0; i < praca; i++) {
            assertEquals(finanse + i + 1, numerNaEkranie(a, dzien.getKandydaciPracy().get(i).getImie()));
        }
    }

    @Test
    void cyfryOkienDniaIUpadkuZgadzajaSieZEkranem(@TempDir Path katalog) {
        Aplikacja a = graDoOkna(katalog.resolve("dzien"), "Podsumowanie dnia");
        sprawdzCyfry(a, "Podsumowanie dnia", "Podsumowanie dnia:", "Następny dzień", "Obejrzyj loch");

        a = graDoUpadku(katalog.resolve("upadek"), 124, 36);
        sprawdzCyfry(a, "Loch upadł", "Loch upadł:", "Obejrzyj loch", "Nowa gra", "Menu główne");
    }

    @Test
    void cyfryOkienStartuZgadzajaSieZEkranem(@TempDir Path katalog) throws Exception {
        Aplikacja a = nowa(katalog.resolve("nowa"), 124, 36);
        znak(a, 'n');
        sprawdzCyfry(a, "Nowa gra · slot 1", "Nowa gra:", "Z samouczkiem", "Bez samouczka");

        // Bez samouczka: trzech kandydatów na każdego ministra.
        znak(a, '2');
        List<String> bez = a.gra().getStartowiFinansow().stream().map(m -> m.getImie()).toList();
        assertEquals(3, bez.size());
        for (int i = 0; i < bez.size(); i++) {
            assertEquals(i + 1, numerNaEkranie(a, bez.get(i)));
        }
        assertTrue(akapit("Wybór ministrów na start:").contains("1–3 bez samouczka"));

        // Z samouczkiem: dwóch.
        a = nowa(katalog.resolve("samouczek"), 124, 36);
        znak(a, 'n');
        znak(a, '1');
        for (int krok = 0; krok < 10 && !a.klatka().tekst().contains("Wybierz Ministra Finansów"); krok++) {
            klawisz(a, Wejscie.Rodzaj.ENTER);
        }
        List<String> z = a.gra().getStartowiFinansow().subList(0, 2).stream().map(m -> m.getImie()).toList();
        for (int i = 0; i < z.size(); i++) {
            assertEquals(i + 1, numerNaEkranie(a, z.get(i)));
        }
        assertFalse(a.klatka().tekst().contains(a.gra().getStartowiFinansow().get(2).getImie()));
        assertTrue(akapit("Wybór ministrów na start:").contains("1–2 kandydaci w samouczku"));
    }

    @Test
    void cyfryStronIRadZgadzajaSieZEkranem(@TempDir Path katalog) throws Exception {
        String strony = akapit("O grze, Pomoc i Skróty:");
        assertTrue(strony.contains("← Wstecz") && strony.contains("→ Dalej") && strony.contains("1 Nowa gra")
                && strony.contains("1 Zamknij"), strony);
        // Strony nie mają numerów: Dalej i Wstecz są tylko strzałkami.
        Aplikacja a = nowa(katalog.resolve("o-grze"), 124, 36);
        znak(a, 'o');
        assertTrue(a.klatka().tekst().contains("O grze") || a.czyDialog());
        String pierwsza = a.klatka().tekst();
        assertTrue(pierwsza.contains("Dalej →") && !pierwsza.contains("← Wstecz"), pierwsza);
        znak(a, '1');
        assertEquals(pierwsza, a.klatka().tekst(), "1 na stronie bez przycisku nic nie robi");
        klawisz(a, Wejscie.Rodzaj.PRAWO);
        String druga = a.klatka().tekst();
        assertTrue(druga.contains("← Wstecz") && druga.contains("Dalej →"), druga);
        klawisz(a, Wejscie.Rodzaj.LEWO);
        assertEquals(pierwsza, a.klatka().tekst(), "← wraca na poprzednią stronę");
        klawisz(a, Wejscie.Rodzaj.ENTER);
        klawisz(a, Wejscie.Rodzaj.ENTER);
        assertEquals(1, numerNaEkranie(a, "Nowa gra"), "na ostatniej stronie O grze");
        assertFalse(a.klatka().tekst().contains("Dalej →"));

        a = nowa(katalog.resolve("pomoc"), 124, 36);
        znak(a, '?');
        for (int i = 1; i < Skroty.STRONY.size(); i++) {
            klawisz(a, Wejscie.Rodzaj.PRAWO);
        }
        assertEquals(1, numerNaEkranie(a, "Zamknij"), "na ostatniej stronie Skrótów");
        assertTrue(a.klatka().tekst().contains("← Wstecz"));

        // Samouczek rano: rada doradcy, a w Pomocy dodatkowo „Zasady gry”.
        Gra samouczek = Gra.nowaZSamouczkiem(5);
        samouczek.rozpocznij(samouczek.getStartowiFinansow().get(0), samouczek.getStartowiPracy().get(0));
        a = nowa(katalog.resolve("doradca"), 124, 36);
        a.pokazGre(samouczek, 0);
        a.rysuj();
        znak(a, 'h');
        sprawdzCyfry(a, "Doradca · dzień 1", "Rada doradcy:", "Rozumiem", "Zasady gry");

        // Nowa wersja.
        a = nowa(katalog.resolve("wersja"), 124, 36);
        a.ustawNowaWersje("12.34.56");
        a.rysuj();
        znak(a, 'a');
        sprawdzCyfry(a, "Nowa wersja 12.34.56", "Nowa wersja:", "Zamknij");
    }

    @Test
    void cyfryOkienZapisuZgadzajaSieZZachowaniem(@TempDir Path katalog) throws Exception {
        assertEquals(10, ZapisGry.SLOTY, "okno mówi: 1–9 i dziesiąty strzałkami");
        Path folder = katalog.resolve("sloty");
        for (int numer = 1; numer <= ZapisGry.SLOTY; numer++) {
            Gra gra = Gra.nowa(numer);
            gra.rozpocznij(gra.getStartowiFinansow().get(0), gra.getStartowiPracy().get(0));
            ZapisGry.zapisz(gra, ZapisGry.plikSlotu(folder, numer));
        }
        // Wczytaj: cyfra 9 wczytuje slot 9.
        Aplikacja a = nowa(folder, 124, 36);
        znak(a, 'w');
        assertTrue(a.klatka().tekst().contains("Wczytaj grę"), a.klatka().tekst());
        znak(a, '9');
        assertEquals(Gra.nowa(9).getZiarno(), a.gra().getZiarno(), "9 wczytuje dziewiąty slot");

        // Wszystkie sloty zajęte: cyfra 9 wybiera dziewiąty slot do zastąpienia.
        a = nowa(folder, 124, 36);
        znak(a, 'n');
        assertTrue(a.klatka().tekst().contains("wszystkie sloty zajęte"), a.klatka().tekst());
        znak(a, '9');
        assertTrue(a.klatka().tekst().contains("Nowa gra · slot 9"), a.klatka().tekst());
        String akapit = akapit("Wczytaj grę:");
        assertTrue(akapit.contains("1–9 kolejne sloty"), akapit);
        assertTrue(akapit("Nowa gra, gdy wszystkie sloty są zajęte:").contains("1–9 slot"));
    }
}
