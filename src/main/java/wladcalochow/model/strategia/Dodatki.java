package wladcalochow.model.strategia;

/**
 * Parametry sposobów na nadmiar złota: wyprawa, inwestycja i dokładny zwiad. Wartości wybrał Marek 29.11.2026.
 * Użyte na ślepo średnio wychodzą na zero, a użyte mądrze dają trochę dni więcej (ekspert: zwiad +8,
 * wyprawa +16, inwestycja +6 na 600 grach). To prawdziwe wybory, a nie darmowe bonusy ani pułapki.
 */
public final class Dodatki {

    private Dodatki() {
    }

    // ---- wyprawa: potwór rusza na kilka dni po doświadczenie, jego łóżko czeka zajęte ----

    /** Ile dni trwa wyprawa. */
    public static final int WYPRAWA_DNI = 3;
    /** Koszt zaopatrzenia: tyle razy dzienny żołd uczestnika za każdy dzień wyprawy. */
    public static final double WYPRAWA_KOSZT = 2.0;
    /** Szansa, że uczestnik nie wróci. */
    public static final double WYPRAWA_SMIERC = 0.25;
    /** Ile poziomów (★) zdobywa uczestnik, który wraca. */
    public static final int WYPRAWA_POZIOMY = 3;
    /** Najwięcej potworów na jednej wyprawie. */
    public static final int WYPRAWA_MAKS = 1;

    // ---- inwestycja: złoto wraca za kilka dni z zyskiem (albo przepada) ----

    public static final int INWESTYCJA_DNI = 5;
    /** Zysk przy udanej inwestycji (0.3 = +30%). */
    public static final double INWESTYCJA_ZYSK = 0.30;
    /** Szansa, że inwestycja przepadnie w całości. */
    public static final double INWESTYCJA_RYZYKO = 0.10;

    // ---- dokładny zwiad: dokładna liczba bohaterów i cena łapówki; zużywa rozkaz jak każda akcja ----

    /** Cena: taka część górnej granicy widełek łapówki, ale nie mniej niż ZWIAD_MIN. */
    public static final double ZWIAD_CENA = 0.15;
    public static final int ZWIAD_MIN = 20;
}
