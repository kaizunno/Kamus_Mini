package kamusmini;

import java.util.HashMap;

/**
 * Sumber data kosakata. Setiap pasangan = {kata Inggris, kata Indonesia}.
 * Dari tabel ini dibentuk dua HashMap: Inggris->Indonesia dan Indonesia->Inggris.
 */
public final class KamusData {

    private KamusData() { }

    private static final String[][] PASANGAN = {
        {"apple", "apel"}, {"water", "air"}, {"fire", "api"}, {"tree", "pohon"},
        {"sun", "matahari"}, {"moon", "bulan"}, {"star", "bintang"}, {"sky", "langit"},
        {"river", "sungai"}, {"mountain", "gunung"}, {"sea", "laut"}, {"beach", "pantai"},
        {"rain", "hujan"}, {"wind", "angin"}, {"cloud", "awan"}, {"earth", "bumi"},
        {"stone", "batu"}, {"flower", "bunga"}, {"forest", "hutan"}, {"island", "pulau"},
        {"dog", "anjing"}, {"cat", "kucing"}, {"bird", "burung"}, {"fish", "ikan"},
        {"horse", "kuda"}, {"cow", "sapi"}, {"chicken", "ayam"}, {"duck", "bebek"},
        {"goat", "kambing"}, {"snake", "ular"}, {"elephant", "gajah"}, {"tiger", "harimau"},
        {"monkey", "monyet"}, {"rabbit", "kelinci"},
        {"mother", "ibu"}, {"father", "ayah"}, {"child", "anak"}, {"friend", "teman"},
        {"teacher", "guru"}, {"student", "siswa"}, {"doctor", "dokter"}, {"farmer", "petani"},
        {"eat", "makan"}, {"drink", "minum"}, {"sleep", "tidur"}, {"walk", "berjalan"},
        {"run", "berlari"}, {"read", "membaca"}, {"write", "menulis"}, {"speak", "berbicara"},
        {"listen", "mendengarkan"}, {"see", "melihat"}, {"buy", "membeli"}, {"sell", "menjual"},
        {"open", "membuka"}, {"close", "menutup"}, {"give", "memberi"}, {"take", "mengambil"},
        {"come", "datang"}, {"go", "pergi"}, {"sit", "duduk"}, {"stand", "berdiri"},
        {"learn", "belajar"}, {"teach", "mengajar"}, {"sing", "menyanyi"}, {"dance", "menari"},
        {"swim", "berenang"}, {"cook", "memasak"}, {"wash", "mencuci"}, {"think", "berpikir"},
        {"love", "mencintai"}, {"help", "membantu"}, {"work", "bekerja"}, {"play", "bermain"},
        {"big", "besar"}, {"small", "kecil"}, {"good", "baik"}, {"bad", "buruk"},
        {"hot", "panas"}, {"cold", "dingin"}, {"new", "baru"}, {"old", "tua"},
        {"beautiful", "cantik"}, {"fast", "cepat"}, {"slow", "lambat"}, {"happy", "bahagia"},
        {"sad", "sedih"}, {"strong", "kuat"}, {"weak", "lemah"}, {"clean", "bersih"},
        {"dirty", "kotor"}, {"heavy", "berat"}, {"easy", "mudah"}, {"difficult", "sulit"},
        {"expensive", "mahal"}, {"cheap", "murah"}, {"long", "panjang"}, {"short", "pendek"},
        {"high", "tinggi"}, {"low", "rendah"},
        {"red", "merah"}, {"blue", "biru"}, {"green", "hijau"}, {"yellow", "kuning"},
        {"black", "hitam"}, {"white", "putih"},
        {"rice", "nasi"}, {"bread", "roti"}, {"milk", "susu"}, {"egg", "telur"},
        {"meat", "daging"}, {"sugar", "gula"}, {"salt", "garam"}, {"coffee", "kopi"},
        {"tea", "teh"}, {"fruit", "buah"}, {"vegetable", "sayur"},
        {"book", "buku"}, {"house", "rumah"}, {"table", "meja"}, {"chair", "kursi"},
        {"door", "pintu"}, {"window", "jendela"}, {"mattress", "kasur"}, {"key", "kunci"},
        {"lamp", "lampu"}, {"car", "mobil"}, {"bicycle", "sepeda"}, {"ship", "kapal"},
        {"airplane", "pesawat"}, {"train", "kereta"}, {"road", "jalan"}, {"school", "sekolah"},
        {"market", "pasar"}, {"office", "kantor"}, {"city", "kota"}, {"village", "desa"},
        {"country", "negara"}, {"money", "uang"}, {"computer", "komputer"}, {"phone", "telepon"},
        {"time", "waktu"}, {"day", "hari"}, {"night", "malam"}, {"morning", "pagi"},
        {"year", "tahun"}, {"name", "nama"}, {"word", "kata"}, {"language", "bahasa"},
        {"one", "satu"}, {"two", "dua"}, {"three", "tiga"}, {"yes", "ya"},
        {"no", "tidak"}, {"please", "tolong"}
    };

    //HashMap arah Inggris -> Indonesia (key = kata Inggris, value = arti Indonesia)
    public static HashMap<String, String> buatInggrisKeIndonesia() {
        HashMap<String, String> map = new HashMap<>();
        for (String[] p : PASANGAN) {
            if (map.put(p[0], p[1]) != null) {
                throw new IllegalStateException("Kata Inggris ganda: " + p[0]);
            }
        }
        return map;
    }

    //HashMap arah Indonesia -> Inggris (key = kata Indonesia, value = arti Inggris)
    public static HashMap<String, String> buatIndonesiaKeInggris() {
        HashMap<String, String> map = new HashMap<>();
        for (String[] p : PASANGAN) {
            if (map.put(p[1], p[0]) != null) {
                throw new IllegalStateException("Kata Indonesia ganda: " + p[1]);
            }
        }
        return map;
    }
}
