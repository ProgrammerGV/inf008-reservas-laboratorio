package br.edu.ifba.inf008.plugins;

import br.edu.ifba.inf008.interfaces.ICore;
import br.edu.ifba.inf008.interfaces.IPlugin;

/** Plugin Reservas: RF1 e RF2. */
public class ReservationsPlugin implements IPlugin {
    @Override
    public boolean init() {
        return ICore.getInstance().getUIController().createTab("Reservas", new ReservationView());
    }
}
