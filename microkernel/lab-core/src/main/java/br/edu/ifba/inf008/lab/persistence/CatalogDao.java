package br.edu.ifba.inf008.lab.persistence;

import br.edu.ifba.inf008.lab.domain.EquipmentType;
import br.edu.ifba.inf008.lab.domain.EquipmentUnit;
import br.edu.ifba.inf008.lab.domain.Requester;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

/** Lê os cadastros que já vêm prontos no banco. */
public class CatalogDao extends Dao {
    public List<Requester> findRequesters(Transaction transaction) {
        return find(transaction, "SELECT id, display_name FROM requesters ORDER BY display_name",
                row -> new Requester(row.getLong("id"), row.getString("display_name")));
    }

    public List<EquipmentType> findTypes(Transaction transaction) {
        return find(transaction, "SELECT id, name FROM equipment_types ORDER BY name",
                row -> new EquipmentType(row.getLong("id"), row.getString("name")));
    }

    public List<EquipmentUnit> findUnits(Transaction transaction) {
        return find(transaction, "SELECT id, asset_tag FROM equipment_units ORDER BY asset_tag", this::readUnit);
    }

    public List<EquipmentUnit> findUnitsByType(Transaction transaction, EquipmentType type) {
        return find(transaction,
                "SELECT id, asset_tag FROM equipment_units WHERE equipment_type_id = ? ORDER BY asset_tag",
                this::readUnit, type.getId());
    }

    private EquipmentUnit readUnit(ResultSet row) throws SQLException {
        return new EquipmentUnit(row.getLong("id"), row.getString("asset_tag"));
    }
}
