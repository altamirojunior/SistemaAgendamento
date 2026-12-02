package siagendamento;

import java.awt.EventQueue;
import siagendamento.telas.TelaLogin;

/**
 * Sistema Integrado de Agendamento - classe principal.
 * Abre a tela de login; as demais telas são abertas pelo menu principal.
 */
public class SistemaAgendamento {

    public static void main(String[] args) {
        EventQueue.invokeLater(new Runnable() {
            @Override
            public void run() {
                new TelaLogin().setVisible(true);
            }
        });
    }
}
