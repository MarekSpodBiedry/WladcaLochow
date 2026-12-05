package wladcalochow.silnik;

import java.io.Serializable;
import wladcalochow.model.BilansDnia;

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

    /** Dolicza jeden zakończony dzień. */
    void dolicz(BilansDnia bilans) {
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
}
