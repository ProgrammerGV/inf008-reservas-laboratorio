package br.edu.ifba.inf008.lab.persistence;

import br.edu.ifba.inf008.lab.domain.EquipmentUnit;
import br.edu.ifba.inf008.lab.domain.MaintenanceBlock;
import br.edu.ifba.inf008.lab.domain.TimeInterval;
import java.util.List;

public class MaintenanceBlockDao extends Dao {
    public List<MaintenanceBlock> findByUnit(Transaction transaction, EquipmentUnit unit) {
        return find(transaction,
                "SELECT reason, start_at, end_at FROM maintenance_blocks WHERE equipment_unit_id = ? ORDER BY start_at",
                row -> new MaintenanceBlock(row.getString("reason"), readPeriod(row)), unit.getId());
    }

    public void insert(Transaction transaction, EquipmentUnit unit, MaintenanceBlock block) {
        TimeInterval period = block.getPeriod();
        execute(transaction,
                "INSERT INTO maintenance_blocks (equipment_unit_id, reason, start_at, end_at) VALUES (?, ?, ?, ?)",
                unit.getId(), block.getReason(), toUtc(period.getStart()), toUtc(period.getEnd()));
    }
}
