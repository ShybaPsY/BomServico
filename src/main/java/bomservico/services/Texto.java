package bomservico.services;

import java.text.Normalizer;
import java.util.Locale;

public final class Texto {
    private Texto() {
    }

    /** Minusculo, sem acento e sem espaco repetido: "Elétrica  Rápida" vira "eletrica rapida". */
    public static String simplificar(String texto) {
        return Normalizer.normalize(texto, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toLowerCase(Locale.ROOT)
                .replaceAll("\\s+", " ")
                .strip();
    }
}
