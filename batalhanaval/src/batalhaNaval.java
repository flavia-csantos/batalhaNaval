import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
// import java.awt.image.BufferedImage;
// import javax.imageio.ImageIO;
// import java.io.File;
// import java.util.Random;

//Pode modificar a cor do fundo, tamanho da tela, tamanho dos botões, tamanho da fonte, etc.
public class batalhaNaval extends JFrame {
    //COLOCAR IF CASO FACIL (Rodar Matriz 6x6), CASO contrario (8x8)
    String[] nivelJogo = {
        "Fácil", "Difícil"
    };

    // Adicionado o JLabel para nivel
    JLabel lblnivel = new JLabel("Nível:");
    
    JComboBox<String> cbonivel = new JComboBox<>(nivelJogo);

    JButton btnSalvar = new JButton("Salvar");
    JButton btnCancelar = new JButton("Cancelar");
    JButton btnSair = new JButton("Sair");

    public batalhaNaval() {
        setTitle("Nível do Jogo");
        setSize(420, 230);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel painel = new JPanel(new GridBagLayout());
        painel.setBackground(Color.WHITE);

        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(8, 5, 8, 5);
        c.fill = GridBagConstraints.HORIZONTAL;

        // Nível
        c.gridx = 0;
        c.gridy = 2;
        painel.add(lblnivel, c);

        c.gridx = 1;
        c.gridwidth = 3;
        painel.add(cbonivel, c);

        // Botões
        JPanel painelBotoes = new JPanel(
            new FlowLayout(FlowLayout.CENTER, 10, 5)
        );
        painelBotoes.setBackground(Color.WHITE);

        painelBotoes.add(btnSalvar);
        painelBotoes.add(btnSair);

        c.gridx = 0;
        c.gridy = 3;
        c.gridwidth = 4;
        painel.add(painelBotoes, c);

        add(painel);

        // Botão Salvar
        btnSalvar.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                JOptionPane.showMessageDialog(
                    null,
                    "Nível Selecionado: " + cbonivel.getSelectedItem()
                );
            }
        });

        // Botão Sair
        btnSair.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                System.exit(0);
            }
        });

    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                new batalhaNaval().setVisible(true);
            }
        });
    }
}
