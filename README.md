# Barcode Decoder - Scala Image Processor

## Descriere
Acest proiect este o aplicație dezvoltată în **Scala 3** concepută pentru a procesa imagini de tip barcode (coduri de bare) și a extrage informația numerică conținută de acestea. Sistemul parcurge fluxul complet de la citirea unei imagini brute color până la decodarea secvențelor de bare folosind principii de programare funcțională.

## 🚀 Funcționalități
* **Parsare Formate de Imagine:** Suport pentru citirea și scrierea fișierelor de imagine în formatele `PPM` (color), `PGM` (grayscale) și `PBM` (alb-negru).
* **Procesare de Imagine:** Convertirea imaginilor color în imagini binare (alb-negru) pentru a facilita izolarea barelor codului.
* **Algoritm de Decodare:** Identificarea automată a lățimii modulelor, a parității și a cifrelor corespunzătoare standardului de coduri de bare.
* **Imuabilitate:** Implementare bazată pe structuri de date imuabile și transformări de date fără efecte secundare.

## 🛠️ Tehnologii Utilizate
* **Scala 3.3.5:** Limbajul principal, utilizând facilități precum `enums`, `opaque types` și `pattern matching`.
* **SBT (Scala Build Tool):** Pentru gestionarea dependențelor și automatizarea procesului de build.
* **ScalaTest:** Suită de teste unitare pentru validarea corectitudinii decodării.

## 📂 Structura Proiectului
* `src/main/scala/Parser.scala`: Logica de citire/scriere a fișierelor de imagine (header, date binare).
* `src/main/scala/Convertor.scala`: Utilitar pentru transformarea imaginilor între formate (PPM -> PBM).
* `src/main/scala/Decoder.scala`: Inima proiectului - extrage secvențele de biți și le mapează pe cifre.
* `src/main/scala/Types.scala`: Definițiile tipurilor de date pentru imagini, pixeli și structura unui barcode.
* `InitialBarcodes/`: Set de imagini de intrare în format `.ppm`.
* `ProcessedBarcodes/`: Rezultatul procesării intermediare sub formă de fișiere `.pbm`.

## 🔧 Instalare și Rulare

### Precerințe
* Java SDK (minim versiunea 8).
* SBT (Scala Build Tool).

### Compilare
```bash
sbt compile
