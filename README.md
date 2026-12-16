# Kare harita üzerinde A* yol bulma (Java)

Küçük bir Swing sahnesi: bir kareye tıklayınca karakter oraya duvarların etrafından dolaşan en kısa
yoldan yürür. Yol A* algoritmasıyla bulunur.

![Karakterin haritada çizilen yolu](docs/screenshot.png)

## Kontroller

| Girdi | İşlev |
|---|---|
| Sol tık | Tıklanan kareye yürü |
| R | Yeni rastgele duvarlar |
| C | Bütün duvarları kaldır |

## Derleme ve çalıştırma

JDK 17 veya daha yenisi gerekir. Projede derleme aracı yoktur, `javac` ve `java` yeterli:

```sh
javac -d out src/pathfinding/*.java
java -cp out pathfinding.Main
```

## Kod

- `AStar.java`: Duvarları `boolean` bir ızgarada tutan, Manhattan uzaklığını sezgisel fonksiyon olarak
  kullanan A*. Yolu hücre listesi olarak döndürür; hedefe ulaşılamıyorsa liste boştur.
- `Player.java`: Yolu kare kare izler ve kalan yolu çizer.
- `GamePanel.java`: Harita, fare ve klavye girdisi, 60 FPS çalışan Swing `Timer` oyun döngüsü
  (güncelleme de çizim de Swing'in olay iş parçacığında çalışır).
- `Main.java`: Pencereyi açar.
