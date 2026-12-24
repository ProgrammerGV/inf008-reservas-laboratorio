package br.edu.ifba.inf008.lab.persistence;

import br.edu.ifba.inf008.lab.domain.EquipmentUnit;
import br.edu.ifba.inf008.lab.domain.Requester;
import br.edu.ifba.inf008.lab.domain.Reservation;
import br.edu.ifba.inf008.lab.domain.ReservationStatus;
import br.edu.ifba.inf008.lab.domain.TimeInterval;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public class ReservationDao extends Dao {
    private static final String SELECT =
            "SELECT r.id, u.asset_tag, r.start_at, r.end_at, r.status "
            + "FROM reservations r JOIN equipment_units u ON u.id = r.equipment_unit_id ";

    /** Traz também as canceladas: quem decide se elas ocupam a unidade é Reservation.blocks. */
    public List<Reservation> findByUnit(Transaction transaction, EquipmentUnit unit) {
        return find(transaction, SELECT + "WHERE r.equipment_unit_id = ? ORDER BY r.start_at",
                this::readReservation, unit.getId());
    }

    public List<Reservation> findByRequester(Transaction transaction, Requester requester) {
        return find(transaction, SELECT + "WHERE r.requester_id = ? ORDER BY r.start_at",
                this::readReservation, requester.getId());
    }

    /** Devolve null quando a reserva não existe. */
    public Reservation findById(Transaction transaction, long id) {
        List<Reservation> found = find(transaction, SELECT + "WHERE r.id = ?", this::readReservation, id);
        return found.isEmpty() ? null : found.get(0);
    }

    public void insertConfirmed(Transaction transaction, Requester requester, EquipmentUnit unit, TimeInterval period) {
        execute(transaction,
                "INSERT INTO reservations (requester_id, equipment_unit_id, start_at, end_at, status) "
                + "VALUES (?, ?, ?, ?, ?)",
                requester.getId(), unit.getId(), toUtc(period.getStart()), toUtc(period.getEnd()),
                ReservationStatus.CONFIRMED.name());
    }

    public void updateStatus(Transaction transaction, Reservation reservation) {
        execute(transaction, "UPDATE reservations SET status = ? WHERE id = ?",
                reservation.getStatus().name(), reservation.getId());
    }

    private Reservation readReservation(ResultSet row) throws SQLException {
        return new Reservation(row.getLong("id"), row.getString("asset_tag"), readPeriod(row),
                ReservationStatus.valueOf(row.getString("status")));
    }
}
