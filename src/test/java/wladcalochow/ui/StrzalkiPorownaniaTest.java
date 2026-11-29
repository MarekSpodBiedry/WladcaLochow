package wladcalochow.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

/** Strzałka pokazuje kierunek liczby (▲ więcej, ▼ mniej), a kolor, czy to dobrze. */
class StrzalkiPorownaniaTest {

    private static Dialog.Kawalek kawalek(List<Dialog.Kawalek> komorka) {
        return komorka.get(0);
    }

    @Test
    void nizszaPensjaToZielonaStrzalkaWDol() {
        Dialog.Kawalek k = kawalek(Wiersze.porownaj("10", 10, 20, false));
        assertTrue(k.tekst().endsWith("▼"), k.tekst());
        assertEquals(Paleta.ZIELEN, k.kolor());
    }

    @Test
    void wyzszaPensjaToCzerwonaStrzalkaWGore() {
        Dialog.Kawalek k = kawalek(Wiersze.porownaj("30", 30, 20, false));
        assertTrue(k.tekst().endsWith("▲"), k.tekst());
        assertEquals(Paleta.CZERWIEN, k.kolor());
    }

    @Test
    void wiekszeZnizkiToZielonaStrzalkaWGore() {
        Dialog.Kawalek k = kawalek(Wiersze.porownaj("25%", 0.25, 0.10, true));
        assertTrue(k.tekst().endsWith("▲"), k.tekst());
        assertEquals(Paleta.ZIELEN, k.kolor());
    }
}
