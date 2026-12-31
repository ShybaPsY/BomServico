package bomservico.services;

import java.time.Clock;
import java.time.Duration;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.Map;

/** Conta quantas vezes cada chave apareceu dentro de uma janela de tempo. Fica so na memoria. */
public class Limitador {
    private static final int MAXIMO_DE_CHAVES = 10_000;

    private final int limite;
    private final long janela;
    private final Clock relogio;
    private final Map<String, Deque<Long>> vezes = new HashMap<>();

    public Limitador(int limite, Duration janela, Clock relogio) {
        this.limite = limite;
        this.janela = janela.toMillis();
        this.relogio = relogio;
    }

    public synchronized boolean estourou(String chave) {
        Deque<Long> fila = vezes.get(chave);
        if (fila == null)
            return false;
        limpar(fila);
        return fila.size() >= limite;
    }

    public synchronized void contar(String chave) {
        if (vezes.size() >= MAXIMO_DE_CHAVES)
            vezes.values().removeIf(fila -> {
                limpar(fila);
                return fila.isEmpty();
            });
        vezes.computeIfAbsent(chave, c -> new ArrayDeque<>()).addLast(relogio.millis());
    }

    public synchronized void zerar(String chave) {
        vezes.remove(chave);
    }

    private void limpar(Deque<Long> fila) {
        long corte = relogio.millis() - janela;
        while (!fila.isEmpty() && fila.peekFirst() <= corte)
            fila.removeFirst();
    }
}
