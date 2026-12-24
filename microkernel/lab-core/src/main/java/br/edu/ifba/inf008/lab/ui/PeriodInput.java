package br.edu.ifba.inf008.lab.ui;

import br.edu.ifba.inf008.lab.domain.InvalidInputException;
import br.edu.ifba.inf008.lab.domain.TimeInterval;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import javafx.geometry.Pos;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;

/** Campos de início e fim usados nas telas dos dois plugins, sempre no horário da Bahia. */
public class PeriodInput extends HBox {
    private static final ZoneId BAHIA = ZoneId.of("America/Bahia");
    private static final DateTimeFormatter DISPLAY = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm").withZone(BAHIA);

    private final DatePicker startDate = createDatePicker();
    private final TextField startTime = createTimeField("10:00");
    private final DatePicker endDate = createDatePicker();
    private final TextField endTime = createTimeField("12:00");

    public PeriodInput() {
        super(8);
        setAlignment(Pos.CENTER_LEFT);
        getChildren().addAll(new Label("Início:"), startDate, startTime, new Label("Fim:"), endDate, endTime);
    }

    /** Converte o que foi digitado (horário da Bahia) em instantes, que são gravados em UTC. */
    public TimeInterval getPeriod() {
        return new TimeInterval(toInstant(startDate, startTime), toInstant(endDate, endTime));
    }

    public static String format(Instant instant) {
        return DISPLAY.format(instant);
    }

    private static Instant toInstant(DatePicker dateField, TextField timeField) {
        LocalDate date = dateField.getValue();
        if (date == null) {
            throw new InvalidInputException("Escolha as datas de início e fim.");
        }
        try {
            LocalTime time = LocalTime.parse(timeField.getText().trim());
            return date.atTime(time).atZone(BAHIA).toInstant();
        } catch (DateTimeParseException e) {
            throw new InvalidInputException("Hora inválida. Use o formato HH:mm, por exemplo 09:30.");
        }
    }

    private static DatePicker createDatePicker() {
        DatePicker picker = new DatePicker(LocalDate.now(BAHIA).plusDays(1));
        picker.setEditable(false);
        picker.setPrefWidth(130);
        return picker;
    }

    private static TextField createTimeField(String initialTime) {
        TextField field = new TextField(initialTime);
        field.setPrefColumnCount(4);
        return field;
    }
}
