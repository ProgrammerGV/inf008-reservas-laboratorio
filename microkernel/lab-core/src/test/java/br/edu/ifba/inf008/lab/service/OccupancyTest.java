package br.edu.ifba.inf008.lab.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.edu.ifba.inf008.lab.domain.InvalidInputException;
import br.edu.ifba.inf008.lab.domain.MaintenanceBlock;
import br.edu.ifba.inf008.lab.domain.Occupancy;
import br.edu.ifba.inf008.lab.domain.Reservation;
import br.edu.ifba.inf008.lab.domain.ReservationStatus;
import br.edu.ifba.inf008.lab.domain.TimeInterval;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.Test;

class OccupancyTest {
    private final TimeInterval tenToNoon = hours(10, 12);
    private final Occupancy confirmed = new Reservation(1, "CAM-01", tenToNoon, ReservationStatus.CONFIRMED);
    private final Occupancy cancelled = new Reservation(2, "CAM-03", tenToNoon, ReservationStatus.CANCELLED);
    private final Occupancy maintenance = new MaintenanceBlock("Calibração", tenToNoon);

    private static Instant hour(int hour) {
        return Instant.parse("2027-01-10T00:00:00Z").plusSeconds(hour * 3600L);
    }

    private static TimeInterval hours(int start, int end) {
        return new TimeInterval(hour(start), hour(end));
    }

    @Test
    void eachOccupancyDecidesIfItBlocks() {
        assertTrue(confirmed.blocks(tenToNoon));
        assertFalse(cancelled.blocks(tenToNoon));
        assertTrue(maintenance.blocks(tenToNoon));
    }

    @Test
    void unitIsFreeOnlyWhenNoOccupancyBlocks() {
        assertTrue(LabService.isFree(List.of(), tenToNoon));
        assertTrue(LabService.isFree(List.of(cancelled), tenToNoon));
        assertFalse(LabService.isFree(List.of(cancelled, confirmed), tenToNoon));
        assertFalse(LabService.isFree(List.of(cancelled, maintenance), tenToNoon));
    }

    @Test
    void overlapIgnoresAdjacentPeriods() {
        assertFalse(tenToNoon.overlaps(hours(12, 13)));
        assertFalse(tenToNoon.overlaps(hours(9, 10)));
        assertTrue(tenToNoon.overlaps(hours(11, 13)));
        assertTrue(tenToNoon.overlaps(hours(9, 13)));
        assertTrue(hours(9, 13).overlaps(tenToNoon));
    }

    @Test
    void invalidDataIsRejected() {
        assertThrows(InvalidInputException.class, () -> hours(12, 12));
        assertThrows(InvalidInputException.class, () -> hours(12, 10));
        assertThrows(InvalidInputException.class, () -> new MaintenanceBlock(" ", tenToNoon));
        assertThrows(InvalidInputException.class, () -> new MaintenanceBlock("x".repeat(256), tenToNoon));
    }

    @Test
    void reservationIsCancelledOnceAndOnlyBeforeItStarts() {
        Reservation reservation = new Reservation(1, "CAM-01", tenToNoon, ReservationStatus.CONFIRMED);
        assertThrows(InvalidInputException.class, () -> reservation.cancel(hour(10)));
        assertEquals(ReservationStatus.CONFIRMED, reservation.getStatus());

        reservation.cancel(hour(9));
        assertEquals(ReservationStatus.CANCELLED, reservation.getStatus());
        assertFalse(reservation.blocks(tenToNoon));
        assertThrows(InvalidInputException.class, () -> reservation.cancel(hour(9)));
    }
}
