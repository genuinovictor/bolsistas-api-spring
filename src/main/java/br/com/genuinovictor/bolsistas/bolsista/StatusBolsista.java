package br.com.genuinovictor.bolsistas.bolsista;

import java.util.EnumSet;
import java.util.Set;

public enum StatusBolsista {
    ATIVO,
    SUSPENSO,
    DESLIGADO;

    /** Transições permitidas. Desligamento é definitivo. */
    public Set<StatusBolsista> proximos() {
        return switch (this) {
            case ATIVO -> EnumSet.of(SUSPENSO, DESLIGADO);
            case SUSPENSO -> EnumSet.of(ATIVO, DESLIGADO);
            case DESLIGADO -> EnumSet.noneOf(StatusBolsista.class);
        };
    }
}
