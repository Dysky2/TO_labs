# Lab 4 - Symulacja dysponowania PSP

Projekt symuluje przyjmowanie i obsługę zdarzeń przez jednostki Państwowej Straży Pożarnej w Krakowie.

## Co zostało zrealizowane

- utworzenie 10 jednostek po 5 samochodów oraz losowanie zdarzeń MZ i PZ,
- obsługa 70% zdarzeń MZ, 30% PZ i 5% fałszywych alarmów,
- losowe czasy dojazdu (0-3 s), działań (5-25 s) i powrotu (0-3 s),
- obliczanie odległości metodą haversine,
- dysponowanie najbliższych jednostek z uwzględnieniem liczby potrzebnych i dostępnych samochodów,
- obsługę samochodów w osobnych wątkach,
- graficzny interfejs Swing z mapą, statusem pojazdów i logiem zdarzeń.

## Zastosowane wzorce projektowe

- **Stan** - cykl życia pojazdu: `Free -> EnRoute -> AtScene -> Returning -> Free`,
- **Strategia** - wybór kolejności jednostek i strategia czasów,
- **Obserwator** - powiadamianie jednostek o zdarzeniach oraz UI i loggera o zmianie stanu pojazdów,
- **Iterator** - przechodzenie po jednostkach uporządkowanych według odległości od zdarzenia.

## Uruchomienie

Wymagane jest JDK 21 oraz Maven:

```bash
mvn clean compile
java -cp target/classes com.dysky.Main
```
