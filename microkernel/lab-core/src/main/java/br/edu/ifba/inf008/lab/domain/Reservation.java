package br.edu.ifba.inf008.lab.domain;

import java.time.Instant;

public class Reservation implements Occupancy {
    private final long id;
    private final String unitTag;
    private final TimeInterval period;
    private ReservationStatus status;

    public Reservation(long id, String unitTag, TimeInterval period, ReservationStatus status) {
        this.id = id;
        this.unitTag = unitTag;
        this.period = period;
        this.status = status;
    }

    /** Só a reserva confirmada ocupa a unidade. */
    @Override
    public boolean blocks(TimeInterval requestedPeriod) {
        return status == ReservationStatus.CONFIRMED && period.overlaps(requestedPeriod);
    }

    /** Único caminho para mudar o estado: não existe setStatus. */
    public void cancel(Instant now) {
        if (status != ReservationStatus.CONFIRMED) {
            throw new InvalidInputException("Esta reserva já está cancelada.");
        }
        if (!period.startsAfter(now)) {
            throw new InvalidInputException("Só é possível cancelar uma reserva antes do início.");
        }
        status = ReservationStatus.CANCELLED;
    }

    public long getId() {
        return id;
    }

    public String getUnitTag() {
        return unitTag;
    }

    public TimeInterval getPeriod() {
        return period;
    }

    public ReservationStatus getStatus() {
        return status;
    }
}
