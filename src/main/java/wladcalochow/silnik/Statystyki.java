package wladcalochow.silnik;

import java.io.Serializable;
import wladcalochow.model.BilansDnia;
import wladcalochow.model.strategia.Rozkaz;

/**
 * Liczby z całej rozgrywki, pokazywane po upadku lochu. Dostaje bilans każdego zakończonego dnia i go dolicza.
 * Nie zna terminala ani ekranu: sam tylko liczy.
 */
public class Statystyki implements Serializable {

    private static final long serialVersionUID = 1L;

    private int obronyWygrane;
    private int obronyPrzegrane;
    private int lapowki;
    private int zlotoLapowek;
    private int spokojneDni;
    private int najdluzszaSeriaWygranych;
    private int seriaWygranych;
    private int zarobioneZloto;
    private int wydaneZloto;
    private int najwiecejZlota;
    private int straconeZloto;
    private int potworyZatrudnione;
    private int potworyPolegle;
    private int potworyOdeszle;
    private int dni;
    private int kopalnia;
    private int lupy;
    private int zold;
    private int pensje;
    private int rekrutacja;
    private int rozkazy;
    private int awanse;
    private int ministrowieOdeszli;
    private int najlepszyDzien;
    private int najgorszyDzien;
    private int rozkazyRazem;
    private int zmianyMinistraFinansow;
    private int zmianyMinistraPracy;
    private int zmianyLimituRekrutacji;
    private int zmianyPostawy;
    private int premie;
    private int zwolnienia;
    private int zwolnieniRanni;
    private int leczenia;
    private int wyprawy;
    private int potworyNaWyprawach;
    private int inwestycje;
    private int zwiady;
    private int ulepszenia;

    /**
     * Dolicza jeden wykonany rozkaz. Wołać przed jego wykonaniem: zwolniony potwór znika z lochu,
     * a ranny przestaje być ranny po szpitalu.
     */
    void doliczRozkaz(Rozkaz rozkaz) {
        rozkazyRazem++;
        switch (rozkaz) {
            case Rozkaz.ZmianaMinistraFinansow r -> zmianyMinistraFinansow++;
            case Rozkaz.ZmianaMinistraPracy r -> zmianyMinistraPracy++;
            case Rozkaz.LimitRekrutacji r -> zmianyLimituRekrutacji++;
            case Rozkaz.ZmianaPostawy r -> zmianyPostawy++;
            case Rozkaz.Premia r -> premie++;
            case Rozkaz.Zwolnienie r -> {
                zwolnienia++;
                if (r.potwor().czyRanny()) {
                    zwolnieniRanni++;
                }
            }
            case Rozkaz.Szpital r -> leczenia++;
            case Rozkaz.Wyprawa r -> {
                wyprawy++;
                potworyNaWyprawach += r.potwory().size();
            }
            case Rozkaz.Inwestycja r -> inwestycje++;
            case Rozkaz.DokladnyZwiad r -> zwiady++;
            case Rozkaz.ZakupUlepszenia r -> ulepszenia++;
        }
    }

    /** Dolicza jeden zakończony dzień. */
    void dolicz(BilansDnia bilans) {
        int zmianaZlota = bilans.getZlotoWieczorem() - bilans.getZlotoRano();
        najlepszyDzien = dni == 0 ? zmianaZlota : Math.max(najlepszyDzien, zmianaZlota);
        najgorszyDzien = dni == 0 ? zmianaZlota : Math.min(najgorszyDzien, zmianaZlota);
        dni++;
        kopalnia += bilans.getKopalnia();
        lupy += bilans.getLupy();
        zold += bilans.getZold();
        pensje += bilans.getPensje();
        rekrutacja += bilans.getRekrutacja();
        rozkazy += bilans.getRozkazy();
        awanse += bilans.getAwanse().size();
        ministrowieOdeszli += bilans.getOdeszliMinistrowie().size();
        switch (bilans.getObrona()) {
            case WYGRANA -> {
                obronyWygrane++;
                seriaWygranych++;
                najdluzszaSeriaWygranych = Math.max(najdluzszaSeriaWygranych, seriaWygranych);
            }
            // Przegrana obrona przerywa serię. Dni bez walki (spokój, łapówka) jej nie przerywają i nie wydłużają.
            case PRZEGRANA, BEZ_OBRONCOW -> {
                obronyPrzegrane++;
                seriaWygranych = 0;
            }
            case PRZEKUPSTWO -> {
                lapowki++;
                zlotoLapowek += bilans.getLapowka();
            }
            case SPOKOJ -> spokojneDni++;
            case NIEROZEGRANA -> {
            }
        }
        zarobioneZloto += bilans.przychody();
        wydaneZloto += bilans.wydatki();
        najwiecejZlota = Math.max(najwiecejZlota, bilans.getZlotoWieczorem());
        straconeZloto += bilans.getSkradzione() + bilans.getSpladrowane();
        potworyZatrudnione += bilans.getZatrudnieni().size();
        potworyPolegle += bilans.getPolegli().size();
        potworyOdeszle += bilans.getOdeszli().size();
    }

    public int getObronyWygrane() {
        return obronyWygrane;
    }

    /** Przegrane walki i dni, w których nie było komu bronić lochu. */
    public int getObronyPrzegrane() {
        return obronyPrzegrane;
    }

    /** Ile razy bohaterowie wzięli łapówkę i odeszli bez walki. */
    public int getLapowki() {
        return lapowki;
    }

    /** Suma złota wypłaconego w łapówkach. */
    public int getZlotoLapowek() {
        return zlotoLapowek;
    }

    public int getSpokojneDni() {
        return spokojneDni;
    }

    public int getNajdluzszaSeriaWygranych() {
        return najdluzszaSeriaWygranych;
    }

    public int getZarobioneZloto() {
        return zarobioneZloto;
    }

    public int getWydaneZloto() {
        return wydaneZloto;
    }

    public int getNajwiecejZlota() {
        return najwiecejZlota;
    }

    /** Złoto zabrane przez bohaterów: kradzieże w walce i plądrowanie skarbca. */
    public int getStraconeZloto() {
        return straconeZloto;
    }

    public int getPotworyZatrudnione() {
        return potworyZatrudnione;
    }

    public int getPotworyPolegle() {
        return potworyPolegle;
    }

    public int getPotworyOdeszle() {
        return potworyOdeszle;
    }

    /** Ile zakończonych dni policzono (dla zapisu sprzed tej funkcji: od dnia wczytania). */
    public int getDni() {
        return dni;
    }

    public int getKopalnia() {
        return kopalnia;
    }

    /** Złoto zabrane bohaterom po wygranych walkach. */
    public int getLupy() {
        return lupy;
    }

    public int getZold() {
        return zold;
    }

    public int getPensje() {
        return pensje;
    }

    public int getRekrutacja() {
        return rekrutacja;
    }

    public int getRozkazy() {
        return rozkazy;
    }

    public int getAwanse() {
        return awanse;
    }

    public int getMinistrowieOdeszli() {
        return ministrowieOdeszli;
    }

    /** Największy przyrost złota w skarbcu przez jeden dzień (rano → wieczorem). */
    public int getNajlepszyDzien() {
        return najlepszyDzien;
    }

    /** Najmniejsza zmiana złota przez jeden dzień: ujemna, gdy w skarbcu ubyło. */
    public int getNajgorszyDzien() {
        return najgorszyDzien;
    }

    public int getRozkazyRazem() {
        return rozkazyRazem;
    }

    public int getZmianyMinistraFinansow() {
        return zmianyMinistraFinansow;
    }

    public int getZmianyMinistraPracy() {
        return zmianyMinistraPracy;
    }

    public int getZmianyLimituRekrutacji() {
        return zmianyLimituRekrutacji;
    }

    public int getZmianyPostawy() {
        return zmianyPostawy;
    }

    public int getPremie() {
        return premie;
    }

    /** Potwory zwolnione rozkazem Władcy (nie liczą się tu te, które odeszły same). */
    public int getZwolnienia() {
        return zwolnienia;
    }

    /** Ilu ze zwolnionych było rannych. */
    public int getZwolnieniRanni() {
        return zwolnieniRanni;
    }

    /** Potwory wyleczone rozkazem „Szpital”. */
    public int getLeczenia() {
        return leczenia;
    }

    public int getWyprawy() {
        return wyprawy;
    }

    /** Ile potworów łącznie wyruszyło na wyprawy. */
    public int getPotworyNaWyprawach() {
        return potworyNaWyprawach;
    }

    public int getInwestycje() {
        return inwestycje;
    }

    public int getZwiady() {
        return zwiady;
    }

    public int getUlepszenia() {
        return ulepszenia;
    }
}
