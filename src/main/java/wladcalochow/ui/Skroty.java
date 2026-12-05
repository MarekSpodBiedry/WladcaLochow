package wladcalochow.ui;

import java.util.List;
import wladcalochow.ui.Doradca.Strona;

/**
 * Treść okna „Skróty klawiszowe” (klawisz ?): każdy klawisz gry, ekran po ekranie, i numery opcji w oknach.
 * Opisuje grę taką, jaka jest: gdy zmienia się pasek przycisków albo kolejność opcji, zmienia się tu też
 * (pilnuje tego OknoSkrotowTest).
 */
final class Skroty {

    static final List<Strona> STRONY = List.of(
            new Strona("Skróty klawiszowe: wszędzie", List.of(
                    "Enter i spacja: główny (zielony) przycisk, a w oknie wybrana opcja.",
                    "↑ ↓ PgUp PgDn: poza oknem przewijają dziennik (PgUp i PgDn o 5 wpisów), w oknie "
                            + "przesuwają wybór.",
                    "1–9: w oknie wybierają opcję o tym numerze. ← →: strony w oknach ze stronami. "
                            + "Esc zamyka okno.",
                    "Mysz: kliknięcie w przycisk albo opcję, najechanie zaznacza opcję, kółko przewija dziennik "
                            + "albo wybór w oknie.",
                    "?: to okno. Q: wyjście z gry, gdy terminal jest za mały.")),
            new Strona("Skróty klawiszowe: menu i poranek", List.of(
                    "Menu główne: K Kontynuuj · A Aktualizuj (tylko gdy jest nowa wersja) · W Wczytaj · "
                            + "O O grze · H Pomoc · Q Wyjście · N Nowa gra (też Enter).",
                    "Poranek: M Ministrowie · B Budżet · P Postawa · O Potwory · U Ulepszenia · H Pomoc · "
                            + "Q Wyjdź · Enter Rozpocznij dzień.",
                    "W samouczku rozkazy odblokowują się po kolei. Gdy rozkazy się skończą, przyciski "
                            + "rozkazów są przygaszone, a Potwory zostają.")),
            new Strona("Skróty klawiszowe: walka, wieczór, koniec gry", List.of(
                    "Walka: A Auto wł./wył. · F Przewiń do końca · H Pomoc · Enter Następny ruch, a gdy walka "
                            + "się skończy, Zakończ dzień.",
                    "Wieczór: S Podsumowanie · H Pomoc · Q Wyjdź · Enter Następny dzień.",
                    "Koniec gry: S Podsumowanie · H Pomoc · Q Menu · Enter Nowa gra.")),
            new Strona("Skróty klawiszowe: okna rozkazów", List.of(
                    "Ministrowie: 1–2 kandydaci na Ministra Finansów · 3–4 kandydaci na Ministra Pracy.",
                    "Budżet: 1 0% · 2 25% · 3 50% · 4 75% · 5 100% (limit rekrutacji) · 6 Inwestuj 25% · "
                            + "7 Inwestuj 50%.",
                    "Postawa: 1 Pełna obrona · 2 Odwód · 3 Przekupstwo · 4 Dokładny zwiad.")),
            new Strona("Skróty klawiszowe: okna rozkazów, ciąg dalszy", List.of(
                    "Ulepszenia: 1 Kopalnia · 2 Pułapki · 3 Zamek skarbca.",
                    "Potwory: 1–N potwory od najsilniejszego (numery sięgają 9, dalsze wybierasz strzałkami), "
                            + "każdy otwiera swoje okno.",
                    "Okno potwora: 1 Premia · 2 Zwolnij · 3 Szpital · 4 Wyprawa · 5 Wróć. Esc też wraca do "
                            + "listy.")),
            new Strona("Skróty klawiszowe: pozostałe okna", List.of(
                    "Podsumowanie dnia: 1 Następny dzień · 2 Obejrzyj loch.",
                    "Loch upadł: 1 Obejrzyj loch · 2 Nowa gra · 3 Menu główne.",
                    "Wczytaj grę: 1–9 kolejne sloty zapisu (dziesiąty strzałkami). Pusty albo uszkodzony slot "
                            + "nic nie robi.",
                    "Nowa gra, gdy wszystkie sloty są zajęte: 1–9 slot, którego zapis zastąpi nowa gra.")),
            new Strona("Skróty klawiszowe: pozostałe okna, ciąg dalszy", List.of(
                    "Nowa gra: 1 Z samouczkiem · 2 Bez samouczka.",
                    "Wybór ministrów na start: 1–2 kandydaci w samouczku, 1–3 bez samouczka.",
                    "O grze, Pomoc i Skróty: ← Wstecz · → Dalej (też Enter) · na ostatniej stronie 1 Nowa gra "
                            + "albo 1 Zamknij.",
                    "Rada doradcy: 1 Rozumiem. W Pomocy rano w samouczku: 1 Rozumiem · 2 Zasady gry.",
                    "Nowa wersja: 1 Zamknij.")));

    private Skroty() {
    }
}
