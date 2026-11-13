
public class Principal {

    public static void main(String[] args) {

        // Executa a interface gráfica na thread do Swing
        javax.swing.SwingUtilities.invokeLater(new Runnable() {

            public void run() {

                // Cria e exibe o menu inicial
                batalhaNaval menu = new batalhaNaval();
                menu.setVisible(true);

            }
        });
    }
}
