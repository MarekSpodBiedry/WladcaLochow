# Władca Lochów

<img src="zasoby/ikona.png" alt="Ikona gry" width="96" align="right">

**W zwykłych grach jesteś bohaterem, który schodzi do lochu po skarb. Tutaj jest odwrotnie:
loch jest Twój, a bohaterowie to włamywacze.** Przetrwaj jak najwięcej dni.

![Menu z rekordem](docs/podglad-menu.png)

## Instalacja

**Windows**, w PowerShellu:

```powershell
irm https://msblink.pl/WladcaLochow | iex
```

Instalator sam pobierze Javę, jeśli jej nie masz, i doda skrót na pulpit. Nie wymaga
uprawnień administratora. Gra sama sprawdza aktualizacje.

**Linux i macOS:** zainstaluj Javę 21+, pobierz
[wladca-lochow.jar](https://github.com/MarekSpodBiedry/WladcaLochow/releases/latest/download/wladca-lochow.jar)
i uruchom `java -jar wladca-lochow.jar`.

## Jak się gra

![Poranek w lochu](docs/podglad-poranek.png)

Rano wydajesz najwyżej 2 rozkazy, resztę dnia gra rozgrywa sama:

1. **Rozkazy:** ministrowie, budżet, postawa wobec ataku, potwory, ulepszenia.
2. **Rekrutacja:** ministrowie zatrudniają potwory i wysyłają część do kopalni.
3. **Obrona:** bohaterowie atakują, a Ty możesz ich przekupić albo przyjąć walkę.
4. **Żołd:** potwór bez zapłaty traci morale i w końcu odchodzi.

![Walka pod bramą lochu](docs/podglad-walka.png)

Loch upada po trzech przegranych obronach bez wygranej pomiędzy. Pierwsza gra
**z samouczkiem** prowadzi Cię przez pierwsze 5 dni.

## Co jest w grze

- **Ministrowie z charakterem:** skąpy albo rozrzutny, każdy z cechą i wadą.
- **Potwory z imionami:** gobliny, orki i ogry zdobywają doświadczenie i chcą wyższego żołdu.
- **Łapówki, które drożeją,** wyprawy po doświadczenie, inwestycje i dokładny zwiad.
- **Stażyści,** którzy czasem coś zepsują.
- **Rekord w menu** i statystyki całego panowania po upadku lochu.

![Statystyki po upadku lochu](docs/podglad-koniec.png)

## Sterowanie

Litery z przycisków na dole ekranu, Enter i myszka. W oknach cyfry 1–9 i A–C, strony przewija
się ← →. **`?` pokazuje wszystkie klawisze.** Terminal musi mieć co najmniej 108 × 30 znaków.

## Autorzy

**Autor:** [MarekSpodBiedry](https://github.com/MarekSpodBiedry)

**Współtwórcy:** [JMK33](https://github.com/JMK33), [Kubirrooo](https://github.com/Kubirrooo),
[MaciejSwider](https://github.com/MaciejSwider)

## Dla programistów

Java 21 i Maven. Budowanie i testy:

```bash
mvn package
```

Kod: `model` (istoty, ministrowie, walka, dzień), `silnik` (stan gry, zapis), `ui` (terminal).
Balansu pilnują symulacje po 300 gier w `BalansSymulacjaTest`. Wydanie powstaje samo
po zmianie `<version>` w `pom.xml`. Szczegółowe zasady: [docs/Opis_gry.docx](docs/Opis_gry.docx).
