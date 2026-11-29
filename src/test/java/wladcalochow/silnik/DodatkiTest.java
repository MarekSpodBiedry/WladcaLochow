package wladcalochow.silnik;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;
import wladcalochow.model.Loch;
import wladcalochow.model.Potwor;
import wladcalochow.model.Walka;
import wladcalochow.model.strategia.Dodatki;
import wladcalochow.model.strategia.RaportZwiadu;
import wladcalochow.model.strategia.Rozkaz;

/** Wyprawa, inwestycja i dokładny zwiad: sposoby na nadmiar złota z prawdziwym wyborem. */
class DodatkiTest {

    private static Gra gra(long ziarno) {
        Gra gra = Gra.nowa(ziarno);
        gra.rozpocznij(gra.getStartowiFinansow().get(0), gra.getStartowiPracy().get(0));
        gra.getLoch().getSkarbiec().wplac(5000);
        return gra;
    }

    private static void przezyjDzien(Gra gra) {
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

    @Test
    void wyprawaZajmujeLozkoIWracaSilniejszaAlboWcale() {
        int wrocili = 0;
        int zgineli = 0;
        for (long ziarno = 1; ziarno <= 60; ziarno++) {
            Gra gra = gra(ziarno);
            Loch loch = gra.getLoch();
            Potwor p = loch.getListaPotworow().get(0);
            int poziom = p.getPoziom();
            int miejscaPrzed = loch.wolneMiejsca();
            gra.wykonajRozkaz(new Rozkaz.Wyprawa(List.of(p)));
            assertFalse(loch.getListaPotworow().contains(p), "w drodze nie walczy i nie kopie");
            assertTrue(loch.naWyprawie().contains(p));
            assertEquals(miejscaPrzed, loch.wolneMiejsca(), "łóżko czeka zajęte");
            for (int d = 0; d < Dodatki.WYPRAWA_DNI && !gra.czyKoniecGry(); d++) {
                przezyjDzien(gra);
            }
            if (gra.czyKoniecGry()) {
                continue;
            }
            assertTrue(loch.naWyprawie().isEmpty(), "po " + Dodatki.WYPRAWA_DNI + " dniach wyprawa się kończy");
            if (loch.getListaPotworow().contains(p)) {
                wrocili++;
                assertEquals(Math.min(Potwor.MAX_POZIOM, poziom + Dodatki.WYPRAWA_POZIOMY), p.getPoziom());
            } else {
                zgineli++;
            }
        }
        assertTrue(wrocili > 20 && zgineli > 3, "wrócili " + wrocili + ", zginęli " + zgineli);
    }

    @Test
    void rannyNieRuszaNaWyprawe() {
        Gra gra = gra(3);
        Potwor p = gra.getLoch().getListaPotworow().get(0);
        p.zranCiezko(2);
        assertTrue(gra.powodOdmowy(new Rozkaz.Wyprawa(List.of(p))) != null);
    }

    @Test
    void inwestycjaWracaZZyskiemAlboPrzepada() {
        int zwroty = 0;
        int straty = 0;
        for (long ziarno = 1; ziarno <= 80; ziarno++) {
            Gra gra = gra(ziarno);
            int przed = gra.getLoch().getSkarbiec().getZloto();
            Rozkaz r = new Rozkaz.Inwestycja(50);
            int kwota = gra.koszt(r);
            assertEquals(przed / 2, kwota);
            gra.wykonajRozkaz(r);
            assertEquals(przed - kwota, gra.getLoch().getSkarbiec().getZloto());
            for (int d = 0; d < Dodatki.INWESTYCJA_DNI && !gra.czyKoniecGry(); d++) {
                przezyjDzien(gra);
            }
            if (gra.czyKoniecGry()) {
                continue;
            }
            assertTrue(gra.getLoch().getInwestycje().isEmpty());
            boolean zwrot = gra.getDziennik().stream().anyMatch(w -> w.tekst().startsWith("Inwestycja się zwróciła: +"
                    + Math.round(kwota * (1 + Dodatki.INWESTYCJA_ZYSK))));
            boolean strata = gra.getDziennik().stream().anyMatch(w -> w.tekst().startsWith("Inwestycja przepadła"));
            assertTrue(zwrot ^ strata);
            if (zwrot) {
                zwroty++;
            } else {
                straty++;
            }
        }
        assertTrue(zwroty > 40 && straty > 1, "zwroty " + zwroty + ", straty " + straty);
    }

    @Test
    void dokladnyZwiadPodajeDokladnaCeneIZuzywaRozkaz() {
        Gra gra = gra(5);
        for (int dzien = 0; dzien < 200 && !gra.czyKoniecGry(); dzien++) {
            if (gra.getDzien().getRaport().spokoj() || gra.getDzien().getBohaterowie().isEmpty()) {
                przezyjDzien(gra);
                continue;
            }
            int rozkazy = gra.getDzien().getPozostaleRozkazy();
            gra.wykonajRozkaz(new Rozkaz.DokladnyZwiad());
            RaportZwiadu raport = gra.getDzien().getRaport();
            int cena = gra.getDzien().kosztPrzekupstwa(gra.getLoch());
            assertEquals(cena, raport.lapowkaMin());
            assertEquals(cena, raport.lapowkaMax());
            assertEquals(gra.getDzien().getBohaterowie().size(), raport.maxBohaterow());
            assertEquals(rozkazy - 1, gra.getDzien().getPozostaleRozkazy(), "zwiad zużywa rozkaz");
            assertTrue(gra.powodOdmowy(new Rozkaz.DokladnyZwiad()) != null, "drugi raz nie trzeba");
            return;
        }
        throw new AssertionError("przez 200 dni nie było ataku");
    }
}
