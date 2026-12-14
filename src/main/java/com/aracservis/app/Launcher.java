package com.aracservis.app;

/**
 * IDE'den (IntelliJ IDEA, Eclipse vb.) çalıştırırken kullanılacak ana sınıf.
 * JavaFX, modül tanımı olmayan projelerde Application sınıfının doğrudan
 * çalıştırılmasına izin vermediği için uygulama bu sınıf üzerinden başlatılır.
 */
public class Launcher {

    public static void main(String[] args) {
        App.main(args);
    }
}
