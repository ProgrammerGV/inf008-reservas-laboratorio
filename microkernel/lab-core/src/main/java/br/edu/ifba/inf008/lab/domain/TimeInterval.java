package br.edu.ifba.inf008.lab.domain;

import java.time.Instant;

/** Período com início e fim. Só existe se o início for anterior ao fim. */
public class TimeInterval {
    private final Instant start;
    private final Instant end;

    public TimeInterval(Instant start, Instant end) {
        if (start == null || end == null) {
            throw new InvalidInputException("Informe o início e o fim do período.");
        }
        if (!start.isBefore(end)) {
            throw new InvalidInputException("O início deve ser anterior ao fim.");
        }
        this.start = start;
        this.end = end;
    }

    /** Única regra de sobreposição do sistema. Períodos que só se encostam não se sobrepõem. */
    public boolean overlaps(TimeInterval other) {
        return start.isBefore(other.end) && other.start.isBefore(end);
    }

    public boolean startsAfter(Instant moment) {
        return start.isAfter(moment);
    }

    public Instant getStart() {
        return start;
    }

    public Instant getEnd() {
        return end;
    }
}
