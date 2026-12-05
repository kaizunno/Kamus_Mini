package kamusmini;

/**
 * Custom checked exception (mewarisi Exception) yang dilempar ketika
 * kosa kata tidak ditemukan di kamus, atau ketika input kosong.
 */
public class KosaKataTidakDitemukanException extends Exception {
    private static final long serialVersionUID = 1L;


    //Pesan Exception
    public static final String PESAN = "kosa kata belum ada di kamus mini ini";

    public KosaKataTidakDitemukanException() {
        super(PESAN);
    }
}
