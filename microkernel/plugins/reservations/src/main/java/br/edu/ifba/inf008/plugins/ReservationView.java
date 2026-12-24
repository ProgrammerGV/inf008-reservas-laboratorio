package br.edu.ifba.inf008.plugins;

import br.edu.ifba.inf008.lab.domain.EquipmentType;
import br.edu.ifba.inf008.lab.domain.EquipmentUnit;
import br.edu.ifba.inf008.lab.domain.Requester;
import br.edu.ifba.inf008.lab.ui.LabView;
import br.edu.ifba.inf008.lab.ui.PeriodInput;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.layout.HBox;

/** Tela do RF1 (consultar disponibilidade) e do RF2 (reservar unidade). */
public class ReservationView extends LabView {
    private final PeriodInput periodInput = new PeriodInput();
    private final ComboBox<EquipmentType> typeBox = createComboBox("Tipo de equipamento");
    private final ListView<EquipmentUnit> availableUnits = new ListView<>();
    private final ComboBox<Requester> requesterBox = createComboBox("Solicitante");
    private final ComboBox<EquipmentUnit> unitBox = createComboBox("Unidade");

    public ReservationView() {
        availableUnits.setPrefHeight(150);
        availableUnits.setPlaceholder(new Label("Nenhuma unidade listada"));

        showContent(
                new Label("Período (horário da Bahia)"),
                periodInput,
                new Label("Consultar unidades livres"),
                new HBox(8, typeBox, createButton("Consultar disponibilidade", this::searchAvailableUnits)),
                availableUnits,
                new Label("Reservar uma unidade no período acima"),
                new HBox(8, requesterBox, unitBox, createButton("Reservar", this::reserveUnit)));
    }

    @Override
    protected void loadCatalog() {
        typeBox.getItems().setAll(service.findTypes());
        requesterBox.getItems().setAll(service.findRequesters());
        unitBox.getItems().setAll(service.findUnits());
    }

    private void searchAvailableUnits() {
        availableUnits.getItems().clear();
        availableUnits.getItems().setAll(service.findAvailableUnits(typeBox.getValue(), periodInput.getPeriod()));
        showMessage("Unidades livres no período: " + availableUnits.getItems().size());
    }

    private void reserveUnit() {
        service.reserve(requesterBox.getValue(), unitBox.getValue(), periodInput.getPeriod());
        // A lista pode ter ficado desatualizada com a nova reserva.
        availableUnits.getItems().clear();
        showMessage("Reserva confirmada: " + unitBox.getValue() + " para " + requesterBox.getValue() + ".");
    }
}
