package br.edu.ifba.inf008.lab.domain;

public class MaintenanceBlock implements Occupancy {
    private static final int MAX_REASON_LENGTH = 255;

    private final String reason;
    private final TimeInterval period;

    public MaintenanceBlock(String reason, TimeInterval period) {
        if (reason == null || reason.isBlank()) {
            throw new InvalidInputException("Informe o motivo da manutenção.");
        }
        if (reason.length() > MAX_REASON_LENGTH) {
            throw new InvalidInputException("O motivo deve ter no máximo " + MAX_REASON_LENGTH + " caracteres.");
        }
        this.reason = reason;
        this.period = period;
    }

    /** Manutenção não tem estado: basta haver sobreposição. */
    @Override
    public boolean blocks(TimeInterval requestedPeriod) {
        return period.overlaps(requestedPeriod);
    }

    public String getReason() {
        return reason;
    }

    public TimeInterval getPeriod() {
        return period;
    }
}
