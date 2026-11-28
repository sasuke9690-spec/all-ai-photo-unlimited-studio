# ALL AI PHOTO – UNLIMITED STUDIO

Nowy projekt Android od podstaw. Interfejs w języku polskim, przygotowany pod architekturę hybrydową: modele lokalne oraz zdalne.

## Budowanie APK
GitHub Actions uruchamia kompilację po każdym pushu do `main` lub ręcznie z zakładki Actions. Artefakt `ALL-AI-PHOTO-debug` zawiera testowy APK.

## Stan
To wczesny szkielet aplikacji (0.1), a nie gotowy edytor AI. Obecna wersja zapewnia ekran, wybór zdjęcia i ustawienia. Nie wykonuje jeszcze generowania ani edycji AI. Kolejne etapy muszą dodać rzeczywiste adaptery modeli, bezpieczne przechowywanie kluczy, przetwarzanie obrazu, testy i podpisywanie wydania.

## Uwagi
Tryb offline zależy od dostępności i licencji modeli oraz pamięci i mocy urządzenia. Usługi online mogą wymagać własnego endpointu i klucza API.
