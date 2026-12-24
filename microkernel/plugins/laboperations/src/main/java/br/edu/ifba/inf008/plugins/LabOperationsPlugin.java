package br.edu.ifba.inf008.plugins;

import br.edu.ifba.inf008.interfaces.ICore;
import br.edu.ifba.inf008.interfaces.IPlugin;
import br.edu.ifba.inf008.interfaces.IUIController;

/** Plugin Operação do Laboratório: RF3, RF4 e RF5. */
public class LabOperationsPlugin implements IPlugin {
    @Override
    public boolean init() {
        IUIController uiController = ICore.getInstance().getUIController();
        return uiController.createTab("Operação: reservas do solicitante", new RequesterReservationsView())
                && uiController.createTab("Operação: manutenção", new MaintenanceView());
    }
}
