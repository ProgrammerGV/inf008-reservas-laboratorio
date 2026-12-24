package br.edu.ifba.inf008.lab.ui;

import br.edu.ifba.inf008.lab.domain.DomainException;
import br.edu.ifba.inf008.lab.persistence.PersistenceException;
import br.edu.ifba.inf008.lab.service.LabService;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

/** O que há em comum entre as telas: serviço, mensagem, tratamento de erros e recarga dos cadastros. */
public abstract class LabView extends VBox {
    protected final LabService service = LabService.getInstance();
    private final Label message = new Label();

    protected LabView() {
        super(10);
        setPadding(new Insets(16));
        message.setWrapText(true);
    }

    /** Cada tela preenche aqui as suas listas de seleção. */
    protected abstract void loadCatalog();

    /** Chamado no fim do construtor de cada tela, quando os campos dela já existem. */
    protected void showContent(Node... content) {
        getChildren().addAll(content);
        getChildren().addAll(message, createButton("Recarregar cadastros", this::reloadCatalog));
        runSafely(this::reloadCatalog);
    }

    private void reloadCatalog() {
        loadCatalog();
        showMessage("");
    }

    protected void showMessage(String text) {
        message.setText(text);
    }

    protected Button createButton(String text, Runnable action) {
        Button button = new Button(text);
        button.setOnAction(event -> runSafely(action));
        return button;
    }

    protected static <T> ComboBox<T> createComboBox(String prompt) {
        ComboBox<T> comboBox = new ComboBox<>();
        comboBox.setPromptText(prompt);
        return comboBox;
    }

    /** Único lugar das telas que trata erros: mostra a mensagem em vez de fechar a aplicação. */
    private void runSafely(Runnable action) {
        try {
            action.run();
        } catch (DomainException | PersistenceException e) {
            showMessage(e.getMessage());
        }
    }
}
