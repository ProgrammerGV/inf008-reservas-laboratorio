package br.edu.ifba.inf008.lab.service;

import br.edu.ifba.inf008.lab.domain.ConflictException;
import br.edu.ifba.inf008.lab.domain.EquipmentType;
import br.edu.ifba.inf008.lab.domain.EquipmentUnit;
import br.edu.ifba.inf008.lab.domain.InvalidInputException;
import br.edu.ifba.inf008.lab.domain.MaintenanceBlock;
import br.edu.ifba.inf008.lab.domain.Occupancy;
import br.edu.ifba.inf008.lab.domain.Requester;
import br.edu.ifba.inf008.lab.domain.Reservation;
import br.edu.ifba.inf008.lab.domain.TimeInterval;
import br.edu.ifba.inf008.lab.persistence.CatalogDao;
import br.edu.ifba.inf008.lab.persistence.MaintenanceBlockDao;
import br.edu.ifba.inf008.lab.persistence.ReservationDao;
import br.edu.ifba.inf008.lab.persistence.Transaction;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/**
 * Serviço compartilhado pelos dois plugins, com um método para cada requisito funcional.
 * Limite conhecido: confere e grava sem travar a unidade, pois o enunciado prevê uma única instância
 * da aplicação; com várias instâncias, usar SELECT ... FOR UPDATE na unidade.
 */
public class LabService {
    private static final LabService INSTANCE = new LabService();
    private static final String REQUESTER_REQUIRED = "Selecione um solicitante.";
    private static final String UNIT_REQUIRED = "Selecione uma unidade.";

    private final CatalogDao catalogDao = new CatalogDao();
    private final ReservationDao reservationDao = new ReservationDao();
    private final MaintenanceBlockDao maintenanceBlockDao = new MaintenanceBlockDao();

    private LabService() {
    }

    public static LabService getInstance() {
        return INSTANCE;
    }

    /** RF1: unidades do tipo que estão livres durante todo o período. */
    public List<EquipmentUnit> findAvailableUnits(EquipmentType type, TimeInterval period) {
        requirePresent(type, "Selecione um tipo de equipamento.");
        List<EquipmentUnit> availableUnits = new ArrayList<>();
        try (Transaction transaction = new Transaction()) {
            for (EquipmentUnit unit : catalogDao.findUnitsByType(transaction, type)) {
                if (isFree(findOccupancies(transaction, unit), period)) {
                    availableUnits.add(unit);
                }
            }
        }
        return availableUnits;
    }

    /** RF2: confere a disponibilidade de novo no momento de gravar. */
    public void reserve(Requester requester, EquipmentUnit unit, TimeInterval period) {
        requirePresent(requester, REQUESTER_REQUIRED);
        requirePresent(unit, UNIT_REQUIRED);
        requireFutureStart(period);
        try (Transaction transaction = new Transaction()) {
            requireFree(transaction, unit, period);
            reservationDao.insertConfirmed(transaction, requester, unit, period);
            transaction.commit();
        }
    }

    /** RF3: todas as reservas do solicitante, inclusive as canceladas. */
    public List<Reservation> findReservations(Requester requester) {
        requirePresent(requester, REQUESTER_REQUIRED);
        try (Transaction transaction = new Transaction()) {
            return reservationDao.findByRequester(transaction, requester);
        }
    }

    /** RF4: o registro continua no banco, só o estado muda. */
    public void cancelReservation(long reservationId) {
        try (Transaction transaction = new Transaction()) {
            Reservation reservation = reservationDao.findById(transaction, reservationId);
            requirePresent(reservation, "Reserva não encontrada.");
            reservation.cancel(Instant.now());
            reservationDao.updateStatus(transaction, reservation);
            transaction.commit();
        }
    }

    /** RF5: bloqueia a unidade se ela estiver livre no período. */
    public void blockForMaintenance(EquipmentUnit unit, String reason, TimeInterval period) {
        requirePresent(unit, UNIT_REQUIRED);
        requireFutureStart(period);
        MaintenanceBlock block = new MaintenanceBlock(reason, period);
        try (Transaction transaction = new Transaction()) {
            requireFree(transaction, unit, period);
            maintenanceBlockDao.insert(transaction, unit, block);
            transaction.commit();
        }
    }

    public List<Requester> findRequesters() {
        try (Transaction transaction = new Transaction()) {
            return catalogDao.findRequesters(transaction);
        }
    }

    public List<EquipmentType> findTypes() {
        try (Transaction transaction = new Transaction()) {
            return catalogDao.findTypes(transaction);
        }
    }

    public List<EquipmentUnit> findUnits() {
        try (Transaction transaction = new Transaction()) {
            return catalogDao.findUnits(transaction);
        }
    }

    /** Reúne reservas e bloqueios na mesma lista, pois ambos são Occupancy. */
    private List<Occupancy> findOccupancies(Transaction transaction, EquipmentUnit unit) {
        List<Occupancy> occupancies = new ArrayList<>();
        occupancies.addAll(reservationDao.findByUnit(transaction, unit));
        occupancies.addAll(maintenanceBlockDao.findByUnit(transaction, unit));
        return occupancies;
    }

    /**
     * Ligação dinâmica: a variável é do tipo Occupancy, e o Java escolhe em execução
     * entre Reservation.blocks e MaintenanceBlock.blocks, conforme o objeto.
     */
    static boolean isFree(List<Occupancy> occupancies, TimeInterval period) {
        for (Occupancy occupancy : occupancies) {
            if (occupancy.blocks(period)) {
                return false;
            }
        }
        return true;
    }

    private void requireFree(Transaction transaction, EquipmentUnit unit, TimeInterval period) {
        if (!isFree(findOccupancies(transaction, unit), period)) {
            throw new ConflictException("A unidade " + unit + " já está ocupada nesse período.");
        }
    }

    private void requireFutureStart(TimeInterval period) {
        if (!period.startsAfter(Instant.now())) {
            throw new InvalidInputException("O início deve estar no futuro.");
        }
    }

    private void requirePresent(Object value, String message) {
        if (value == null) {
            throw new InvalidInputException(message);
        }
    }
}
