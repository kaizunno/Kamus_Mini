package kamusmini;

import java.util.HashMap;

//Logika inti kamus: pencarian kata memakai HashMap
public class KamusMini {

    //Arah terjemahan; toString() dipakai sebagai teks di JComboBox
    public enum Arah {
        INGGRIS_KE_INDONESIA("Inggris -> Indonesia"),
        INDONESIA_KE_INGGRIS("Indonesia -> Inggris");

        private final String label;

        Arah(String label) { this.label = label; }

        @Override
        public String toString() { return label; }
    }

    public static final int MINIMAL_ENTRI = 100;

    // Penerapan HashMap: dua map terpisah agar pencarian di kedua arah sama-sama cepat.
    private final HashMap<String, String> inggrisKeIndonesia;
    private final HashMap<String, String> indonesiaKeInggris;

    public KamusMini() {
        this.inggrisKeIndonesia = KamusData.buatInggrisKeIndonesia();
        this.indonesiaKeInggris = KamusData.buatIndonesiaKeInggris();
        verifikasiJumlahEntri();
    }

    private void verifikasiJumlahEntri() {
        if (inggrisKeIndonesia.size() < MINIMAL_ENTRI
                || inggrisKeIndonesia.size() != indonesiaKeInggris.size()) {
            throw new IllegalStateException("Jumlah entri kamus tidak valid: "
                    + inggrisKeIndonesia.size() + " / " + indonesiaKeInggris.size());
        }
    }

    public int jumlahEntri() {
        return inggrisKeIndonesia.size();
    }

    /**
     * Menerjemahkan kata sesuai arah.
     *
     * @throws KosaKataTidakDitemukanException jika input kosong atau kata tidak ada di HashMap
     */
    public String terjemahkan(Arah arah, String input) throws KosaKataTidakDitemukanException {
        // Normalisasi input: hapus spasi tepi dan ubah ke huruf kecil
        String kunci = (input == null) ? "" : input.trim().toLowerCase();

        // Exception handling: input kosong dianggap tidak ditemukan
        if (kunci.isEmpty()) {
            throw new KosaKataTidakDitemukanException();
        }

        HashMap<String, String> peta = (arah == Arah.INGGRIS_KE_INDONESIA)
                ? inggrisKeIndonesia : indonesiaKeInggris;

        // HashMap.get() mengembalikan null bila key tidak ada
        String hasil = peta.get(kunci);
        if (hasil == null) {
            throw new KosaKataTidakDitemukanException();
        }
        return hasil;
    }
}
