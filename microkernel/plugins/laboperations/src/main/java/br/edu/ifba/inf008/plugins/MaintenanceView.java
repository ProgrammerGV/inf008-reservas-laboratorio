package br.edu.ifba.inf008.plugins;

import br.edu.ifba.inf008.lab.domain.EquipmentUnit;
import br.edu.ifba.inf008.lab.ui.LabView;
import br.edu.ifba.inf008.lab.ui.PeriodInput;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

/** Tela do RF5 (bloquear unidade para manutenção). */
public class MaintenanceView extends LabView {
    private final ComboBox<EquipmentUnit> unitBox = createComboBox("Unidade");
    private final TextField reasonField = new TextField();
    private final PeriodInput periodInput = new PeriodInput();

    public MaintenanceView() {
        reasonField.setPromptText("Motivo da manutenção");
        reasonField.setMaxWidth(400);

        showContent(
                unitBox,
                reasonField,
                new Label("Período (horário da Bahia)"),
                periodInput,
                createButton("Bloquear unidade", this::blockUnit));
    }

    @Override
    protected void loadCatalog() {
        unitBox.getItems().setAll(service.findUnits());
    }

    private void blockUnit() {
        service.blockForMaintenance(unitBox.getValue(), reasonField.getText(), periodInput.getPeriod());
        showMessage("Unidade " + unitBox.getValue() + " bloqueada para manutenção.");
    }
}
