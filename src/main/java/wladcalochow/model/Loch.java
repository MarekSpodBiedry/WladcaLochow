package wladcalochow.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import wladcalochow.model.strategia.Postawa;
import wladcalochow.model.strategia.Ulepszenie;

/** Loch Władcy: załoga potworów, skarbiec, dwaj ministrowie i ustawienia strategiczne. */
public class Loch implements Serializable {

    private static final long serialVersionUID = 1L;

    /** Najwięcej potworów, ile pomieści loch. */
    public static final int POJEMNOSC = 12;
    /** Tyle przegranych obron z rzędu oznacza zdobycie lochu przez bohaterów. */
    public static final int PORAZKI_DO_UPADKU = 3;

    private final List<Potwor> listaPotworow = new ArrayList<>();
    private final Skarbiec skarbiec;
    private MinisterFinansow ministerFinansow;
    private MinisterPracy ministerPracy;
    private final Map<Ulepszenie, Integer> ulepszenia = new EnumMap<>(Ulepszenie.class);
    private Postawa postawa = Postawa.PELNA_OBRONA;
    private int limitRekrutacji = 100;
    private int wydobycieDoOdebrania;
    private int porazkiZRzedu;

    public Loch(Skarbiec skarbiec) {
        this.skarbiec = skarbiec;
    }

    /** Lista tylko do odczytu; załogę zmienia się przez zatrudnij() i usun(). */
    public List<Potwor> getListaPotworow() {
        return Collections.unmodifiableList(listaPotworow);
    }

    public void zatrudnij(Potwor potwor) {
        if (!listaPotworow.contains(potwor)) {
            listaPotworow.add(potwor);
        }
    }

    public int wolneMiejsca() {
        return Math.max(0, POJEMNOSC - listaPotworow.size() - naWyprawie().size());
    }

    // ---- wyprawy i inwestycje (pola dodane w 1.13; w starszych zapisach są null) ----

    /** Grupa potworów na wyprawie: wraca po podanej liczbie poranków. Ich łóżka w lochu czekają. */
    public static final class Wyprawa implements Serializable {
        private static final long serialVersionUID = 1L;
        private final List<Potwor> uczestnicy;
        private int dniDoPowrotu;

        Wyprawa(List<Potwor> uczestnicy, int dni) {
            this.uczestnicy = new ArrayList<>(uczestnicy);
            this.dniDoPowrotu = dni;
        }

        public List<Potwor> getUczestnicy() {
            return Collections.unmodifiableList(uczestnicy);
        }

        public int getDniDoPowrotu() {
            return dniDoPowrotu;
        }
    }

    /** Złoto zainwestowane na kilka dni. */
    public static final class Inwestycja implements Serializable {
        private static final long serialVersionUID = 1L;
        private final int kwota;
        private int dniDoZwrotu;

        Inwestycja(int kwota, int dni) {
            this.kwota = kwota;
            this.dniDoZwrotu = dni;
        }

        public int getKwota() {
            return kwota;
        }

        public int getDniDoZwrotu() {
            return dniDoZwrotu;
        }
    }

    private List<Wyprawa> wyprawy;
    private List<Inwestycja> inwestycje;

    public List<Wyprawa> getWyprawy() {
        return wyprawy == null ? List.of() : Collections.unmodifiableList(wyprawy);
    }

    /** Wszyscy potworzy, którzy są teraz na wyprawie (nie walczą, nie kopią, nie biorą żołdu). */
    public List<Potwor> naWyprawie() {
        return wyprawy == null ? List.of() : wyprawy.stream().flatMap(w -> w.uczestnicy.stream()).toList();
    }

    /** Wysyła potwory z lochu na wyprawę. */
    public void wyslijNaWyprawe(List<Potwor> uczestnicy, int dni) {
        if (wyprawy == null) {
            wyprawy = new ArrayList<>();
        }
        listaPotworow.removeAll(uczestnicy);
        wyprawy.add(new Wyprawa(uczestnicy, dni));
    }

    /** Kolejny poranek: zwraca wyprawy, które właśnie wróciły (ich uczestników trzeba rozliczyć i przyjąć). */
    public List<Wyprawa> uplywWypraw() {
        if (wyprawy == null) {
            return List.of();
        }
        List<Wyprawa> wrocily = new ArrayList<>();
        for (Wyprawa w : wyprawy) {
            w.dniDoPowrotu--;
            if (w.dniDoPowrotu <= 0) {
                wrocily.add(w);
            }
        }
        wyprawy.removeAll(wrocily);
        return wrocily;
    }

    public List<Inwestycja> getInwestycje() {
        return inwestycje == null ? List.of() : Collections.unmodifiableList(inwestycje);
    }

    public void zainwestuj(int kwota, int dni) {
        if (inwestycje == null) {
            inwestycje = new ArrayList<>();
        }
        inwestycje.add(new Inwestycja(kwota, dni));
    }

    /** Kolejny poranek: zwraca inwestycje, którym właśnie minął termin. */
    public List<Inwestycja> uplywInwestycji() {
        if (inwestycje == null) {
            return List.of();
        }
        List<Inwestycja> gotowe = new ArrayList<>();
        for (Inwestycja i : inwestycje) {
            i.dniDoZwrotu--;
            if (i.dniDoZwrotu <= 0) {
                gotowe.add(i);
            }
        }
        inwestycje.removeAll(gotowe);
        return gotowe;
    }

    /** Udana obrona zeruje licznik porażek, przegrana go zwiększa. Każda walka zeruje licznik łapówek. */
    public void zanotujWynikObrony(boolean udana) {
        zanotujWynikObrony(udana, true);
    }

    /**
     * Jak wyżej, ale walka wymuszona brakiem złota na łapówkę licznika łapówek nie zeruje: bohaterowie
     * wiedzą, że w skarbcu pusto, i następnym razem nie zejdą z ceny.
     */
    public void zanotujWynikObrony(boolean udana, boolean zerujLapowki) {
        porazkiZRzedu = udana ? 0 : porazkiZRzedu + 1;
        if (zerujLapowki) {
            lapowkiZRzedu = 0;
        }
    }

    /** Każda kolejna łapówka bez walki pomiędzy jest droższa: bohaterowie wiedzą, że loch płaci. */
    public static final double DROZEJ_ZA_KOLEJNA_LAPOWKE = 0.5;

    /**
     * Każda zapłacona łapówka podnosi cenę kolejnych na stałe: wieść, że loch płaci, niesie się po krainie
     * (Marek 29.11.2026). Bez tego najlepsza strategia to płacić co drugi dzień bez końca, a gra trwała
     * 350+ dni i nudziła. Przy +3% dobry gracz gra zwykle ok. 175 dni, a 350 to wynik wyjątkowy.
     */
    public static final double DROZEJ_NA_STALE = 0.03;

    private int lapowkiZRzedu;
    /** Wszystkie zapłacone łapówki w grze (pole od 1.13; starsze zapisy: 0). */
    private int lapowkiRazem;

    public void zanotujLapowke() {
        lapowkiZRzedu++;
        lapowkiRazem++;
    }

    public int getLapowkiZRzedu() {
        return lapowkiZRzedu;
    }

    /** Mnożnik ceny łapówki: +50% za każdą łapówkę z rzędu bez walki i +3% na stałe za każdą w całej grze. */
    public double mnoznikLapowki() {
        return (1 + DROZEJ_ZA_KOLEJNA_LAPOWKE * lapowkiZRzedu) * (1 + DROZEJ_NA_STALE * lapowkiRazem);
    }

    public int getPorazkiZRzedu() {
        return porazkiZRzedu;
    }

    public boolean czyZdobyty() {
        return porazkiZRzedu >= PORAZKI_DO_UPADKU;
    }

    public void usun(Potwor potwor) {
        listaPotworow.remove(potwor);
    }

    /** Potwory, które dziś walczą: nie kopią złota i nie leżą ranne. */
    public List<Potwor> wojownicy() {
        return listaPotworow.stream().filter(p -> !p.czyWKopalni() && !p.czyRanny()).toList();
    }

    /** Potwory zdolne do pracy i walki (bez ciężko rannych). Spośród nich Minister Pracy wybiera górników. */
    public List<Potwor> zdolni() {
        return listaPotworow.stream().filter(p -> !p.czyRanny()).toList();
    }

    public List<Potwor> ranni() {
        return listaPotworow.stream().filter(Potwor::czyRanny).toList();
    }

    /** Potwory, którym wieczorem należy się żołd: wszyscy poza górnikami, także ranni. */
    public List<Potwor> naZoldzie() {
        return listaPotworow.stream().filter(p -> !p.czyWKopalni()).toList();
    }

    public List<Potwor> gornicy() {
        return listaPotworow.stream().filter(Potwor::czyWKopalni).toList();
    }

    /** Suma dziennego żołdu całej załogi. */
    public int dziennyKosztZoldu() {
        return listaPotworow.stream().mapToInt(Potwor::getZold).sum();
    }

    public int poziom(Ulepszenie ulepszenie) {
        return ulepszenia.getOrDefault(ulepszenie, 0);
    }

    public void ulepsz(Ulepszenie ulepszenie) {
        int poziom = poziom(ulepszenie);
        if (poziom >= Ulepszenie.MAX_POZIOM) {
            throw new IllegalStateException(ulepszenie.nazwa() + " ma już najwyższy poziom");
        }
        ulepszenia.put(ulepszenie, poziom + 1);
    }

    /** Mnożnik wydobycia: nadzór Ministra Pracy i poziom kopalni. */
    public double mnoznikWydobycia() {
        return 1.0 + ministerPracy.getNadzorKopalni() + Ulepszenie.KOPALNIA_NA_POZIOM * poziom(Ulepszenie.KOPALNIA)
                + (ministerPracy.ma(wladcalochow.model.strategia.CechaMinistra.NADZORCA) ? 0.25 : 0);
    }

    /** Mnożnik szansy kradzieży i wielkości łupu: im lepszy zamek, tym mniejszy. */
    public double mnoznikKradziezy() {
        return 1.0 - Ulepszenie.ZAMEK_NA_POZIOM * poziom(Ulepszenie.ZAMEK_SKARBCA);
    }

    public void dodajWydobycie(int kwota) {
        wydobycieDoOdebrania += Math.max(0, kwota);
    }

    public int odbierzWydobycie() {
        int kwota = wydobycieDoOdebrania;
        wydobycieDoOdebrania = 0;
        return kwota;
    }

    public int getWydobycieDoOdebrania() {
        return wydobycieDoOdebrania;
    }

    public Skarbiec getSkarbiec() {
        return skarbiec;
    }

    public MinisterFinansow getMinisterFinansow() {
        return ministerFinansow;
    }

    public void setMinisterFinansow(MinisterFinansow ministerFinansow) {
        this.ministerFinansow = ministerFinansow;
    }

    public MinisterPracy getMinisterPracy() {
        return ministerPracy;
    }

    public void setMinisterPracy(MinisterPracy ministerPracy) {
        this.ministerPracy = ministerPracy;
    }

    public Postawa getPostawa() {
        return postawa;
    }

    public void setPostawa(Postawa postawa) {
        this.postawa = postawa;
    }

    public int getLimitRekrutacji() {
        return limitRekrutacji;
    }

    public void setLimitRekrutacji(int procent) {
        this.limitRekrutacji = Math.max(0, Math.min(100, procent));
    }
}
