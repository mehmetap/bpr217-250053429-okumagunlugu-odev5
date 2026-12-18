# Okuma Günlüğü

Java konsol uygulaması; kitapları ve okuma oturumlarını çalışma klasörüne göre
`veri/kitaplar.csv` ve `veri/oturumlar.csv` dosyalarında UTF-8 olarak saklar.

Proje kökünde çalıştırmak için:

```sh
mkdir -p out
javac -encoding UTF-8 -d out src/main/java/okumagunlugu/*.java
java -cp out okumagunlugu.Main
```

`Kitap`, sıradan bir sınıftır; okuma oturumu eklendikçe okuma durumu, kitap
tamamlandığında da puanı değişebilir. Bu değişebilir durumu kapsüllemek için
`record` yerine sınıf kullanılmıştır.
