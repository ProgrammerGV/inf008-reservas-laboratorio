package br.edu.ifba.inf008.plugins;

import br.edu.ifba.inf008.lab.domain.Requester;
import br.edu.ifba.inf008.lab.domain.Reservation;
import br.edu.ifba.inf008.lab.ui.LabView;
import br.edu.ifba.inf008.lab.ui.PeriodInput;
import java.util.function.Function;
import javafx.beans.property.SimpleStringProperty;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.HBox;

/** Tela do RF3 (listar reservas) e do RF4 (cancelar reserva). */
public class RequesterReservationsView extends LabView {
    private final ComboBox<Requester> requesterBox = createComboBox("Solicitante");
    private final TableView<Reservation> table = new TableView<>();

    public RequesterReservationsView() {
        addColumn("Reserva", 80, reservation -> String.valueOf(reservation.getId()));
        addColumn("Unidade", 80, reservation -> reservation.getUnitTag());
        addColumn("Início", 150, reservation -> PeriodInput.format(reservation.getPeriod().getStart()));
        addColumn("Fim", 150, reservation -> PeriodInput.format(reservation.getPeriod().getEnd()));
        addColumn("Estado", 120, reservation -> reservation.getStatus().name());
        table.setPrefHeight(300);
        table.setPlaceholder(new Label("Nenhuma reserva listada"));

        showContent(
                new HBox(8, requesterBox, createButton("Listar reservas", this::listReservations)),
                table,
                createButton("Cancelar reserva selecionada", this::cancelSelectedReservation));
    }

    private void addColumn(String title, double width, Function<Reservation, String> cellText) {
        TableColumn<Reservation, String> column = new TableColumn<>(title);
        column.setPrefWidth(width);
        column.setCellValueFactory(row -> new SimpleStringProperty(cellText.apply(row.getValue())));
        table.getColumns().add(column);
    }

    @Override
    protected void loadCatalog() {
        requesterBox.getItems().setAll(service.findRequesters());
    }

    private void listReservations() {
        table.getItems().clear();
        table.getItems().setAll(service.findReservations(requesterBox.getValue()));
        showMessage("Reservas encontradas: " + table.getItems().size());
    }

    private void cancelSelectedReservation() {
        Reservation selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showMessage("Selecione uma reserva na tabela.");
            return;
        }
        service.cancelReservation(selected.getId());
        listReservations();
        showMessage("Reserva " + selected.getId() + " cancelada.");
    }
}
