import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;
import javax.swing.*;
import java.util.Random;

public class batalhaNaval extends JFrame {

    // ------------------------------------------------
    // PERSONALIZAÇÃO DO JOGO
    // ------------------------------------------------

    // ANA, VOCE PODE ALTERAR

    private static final Color COR_FUNDO = Color.WHITE;
    private static final Color COR_TABULEIRO = Color.DARK_GRAY;
    private static final Color COR_CABECALHO = Color.LIGHT_GRAY;
    private static final Color COR_BOTAO = new Color(135, 206, 235);
    private static final Color COR_ACERTO = Color.RED;
    private static final Color COR_ERRO = Color.BLUE;

    // ANA, VOCE PODE ALTERAR

    private static final Font FONTE_BOTAO = new Font("Arial", Font.BOLD, 15);

    private static final Font FONTE_PLACAR = new Font("Arial", Font.BOLD, 16);

    private static final Font FONTE_CABECALHO = new Font("Arial", Font.BOLD, 14);

    private static final Font FONTE_LEGENDA = new Font("Arial", Font.PLAIN, 13);

    // ------------------------------------------------
    // CARREGAMENTO DAS IMAGENS
    // ------------------------------------------------

    private static BufferedImage carregarImagem(String nome) {

        String[] caminhos = {
                "batalhanaval/img/" + nome,
                "img/" + nome,
                "../batalhanaval/img/" + nome
        };

        for (String caminho : caminhos) {
            try {
                File arquivo = new File(caminho);

                if (arquivo.exists()) {
                    BufferedImage imagem = ImageIO.read(arquivo);

                    if (imagem != null) {
                        System.out.println(
                                "Imagem carregada: " +
                                        arquivo.getAbsolutePath());
                        return imagem;
                    }
                }

            } catch (Exception e) {
                System.out.println(
                        "Erro ao carregar " + nome + ": " + e.getMessage());
            }
        }

        System.out.println("Imagem não encontrada: " + nome);
        return null;
    }

    // EMBARCAÇÕES

    private static final BufferedImage imgPortaAvioes = carregarImagem("portaAvioes5casas.png.png");

    private static final BufferedImage imgEncouracado = carregarImagem("encouraçado4casas.png.png");

    private static final BufferedImage imgCruzador = carregarImagem("cruzador3casas.png.png");

    private static final BufferedImage imgDestroier = carregarImagem("destroier2casas.png.png");

    private static final BufferedImage imgSubmarino = carregarImagem("submarino1casa.png.png");

    // EFEITOS

    private static final BufferedImage imgExplosao = carregarImagem("explosao.png.png");

    private static final BufferedImage imgAgua = carregarImagem("splashAgua.png.png");

    // ------------------------------------------------
    // INFORMAÇÕES DA FROTA
    // ------------------------------------------------

    private static final String[] nomesNavios = {
            "Porta-aviões (5 casas)",
            "Encouraçado (4 casas)",
            "Cruzador (3 casas)",
            "Destróier (2 casas)",
            "Submarino (1 casa)"
    };

    private static final int[] tamanhosNavios = {
            5, 4, 3, 2, 1
    };

    private static BufferedImage imagemDoNavio(int tipo) {

        switch (tipo) {
            case 1:
                return imgPortaAvioes;

            case 2:
                return imgEncouracado;

            case 3:
                return imgCruzador;

            case 4:
                return imgDestroier;

            case 5:
                return imgSubmarino;

            default:
                return null;
        }
    }

    // ------------------------------------------------
    // BOTÃO PERSONALIZADO
    // DESENHA A EMBARCAÇÃO E O EFEITO EM CAMADAS
    // ------------------------------------------------

    static class BotaoNaval extends JButton {

        private BufferedImage imagemNavio;
        private BufferedImage efeito;

        private int parteNavio;
        private int comprimentoNavio;

        private boolean revelarNavio = false;

        public BotaoNaval() {

            setFont(FONTE_BOTAO);

            setBackground(COR_BOTAO);

            setOpaque(true);

            setFocusPainted(false);

            setMargin(new Insets(0, 0, 0, 0));
        }

        // Configura a parte da embarcação
        // que será desenhada neste botão.

        public void configurarNavio(
                BufferedImage imagem,
                int parte,
                int comprimento) {

            this.imagemNavio = imagem;
            this.parteNavio = parte;
            this.comprimentoNavio = comprimento;
        }

        // Revela a embarcação.

        public void revelarNavio() {

            revelarNavio = true;

            repaint();
        }

        // Define o efeito de água ou explosão.

        public void definirEfeito(BufferedImage imagem) {

            efeito = imagem;

            repaint();

            // Remove a explosão depois de 800 milissegundos.
            if (imagem == imgExplosao) {

                Timer temporizador = new Timer(800, e -> {

                    // Só remove se o efeito atual ainda for a explosão.
                    if (efeito == imgExplosao) {
                        efeito = null;
                        repaint();
                    }

                });

                temporizador.setRepeats(false);

                temporizador.start();
            }
        }

        // Desenha as imagens em camadas.

        @Override
        protected void paintComponent(Graphics g) {

            super.paintComponent(g);

            Graphics2D g2 = (Graphics2D) g.create();

            g2.setRenderingHint(
                    RenderingHints.KEY_INTERPOLATION,
                    RenderingHints.VALUE_INTERPOLATION_BILINEAR);

            Insets margem = getInsets();

            int x = margem.left;
            int y = margem.top;

            int largura = getWidth() - margem.left - margem.right;
            int altura = getHeight() - margem.top - margem.bottom;

            // PRIMEIRA CAMADA: EMBARCAÇÃO

            if (revelarNavio &&
                    imagemNavio != null &&
                    comprimentoNavio > 0) {

                int inicio = (parteNavio * imagemNavio.getWidth()) / comprimentoNavio;

                int fim = ((parteNavio + 1) * imagemNavio.getWidth()) / comprimentoNavio;

                g2.drawImage(
                        imagemNavio,
                        x,
                        y,
                        x + largura,
                        y + altura,
                        inicio,
                        0,
                        fim,
                        imagemNavio.getHeight(),
                        null);
            }

            // SEGUNDA CAMADA: EXPLOSÃO OU ÁGUA

            if (efeito != null) {

                g2.drawImage(
                        efeito,
                        x,
                        y,
                        largura,
                        altura,
                        null);
            }

            g2.dispose();
        }
    }

    // ------------------------------------------------
    // REDIMENSIONAMENTO DAS IMAGENS
    // ------------------------------------------------

    private static ImageIcon ajustarImagem(
            BufferedImage imagem,
            int largura,
            int altura) {

        if (imagem == null || largura <= 0 || altura <= 0) {
            return null;
        }

        Image redimensionada = imagem.getScaledInstance(
                largura,
                altura,
                Image.SCALE_SMOOTH);

        return new ImageIcon(redimensionada);
    }

    // ------------------------------------------------
    // MENU INICIAL
    // ------------------------------------------------

    String[] nivelJogo = {
            "Fácil (6x6)",
            "Difícil (8x8)"
    };

    JLabel lblnivel = new JLabel("Nível:");

    JComboBox<String> cbonivel = new JComboBox<>(nivelJogo);

    JButton btnSalvar = new JButton("Iniciar Jogo");

    JButton btnSair = new JButton("Sair");

    public batalhaNaval() {

        setTitle("Batalha Naval");
        setSize(420, 230);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel painel = new JPanel(new GridBagLayout());
        painel.setBackground(COR_FUNDO);

        GridBagConstraints c = new GridBagConstraints();

        c.insets = new Insets(8, 5, 8, 5);
        c.fill = GridBagConstraints.HORIZONTAL;

        c.gridx = 0;
        c.gridy = 0;

        painel.add(lblnivel, c);

        c.gridx = 1;
        c.gridwidth = 2;

        painel.add(cbonivel, c);

        JPanel painelBotoes = new JPanel();

        painelBotoes.setBackground(COR_FUNDO);

        painelBotoes.add(btnSalvar);
        painelBotoes.add(btnSair);

        c.gridx = 0;
        c.gridy = 1;
        c.gridwidth = 3;

        painel.add(painelBotoes, c);

        add(painel);

        btnSalvar.addActionListener(e -> {

            String nivel = (String) cbonivel.getSelectedItem();

            dispose();
            // ------------------------------------------------------------------------------------------------------------
            // O TOTAL DE VIDA DE ACORDO COM O MAPA (ANA, VERIFICAR SE ESTÁ CORRETO DE
            // ACORDO COM O MATERIAL DA PROFESSORA)
            // ------------------------------------------------------------------------------------------------------------
            if ("Fácil (6x6)".equals(nivel)) {

                iniciarTabuleiro(
                        6,
                        15,
                        "Batalha Naval - Fácil (6x6)");

            } else {

                iniciarTabuleiro(
                        8,
                        25,
                        "Batalha Naval - Difícil (8x8)");
            }
        });

        btnSair.addActionListener(e -> {
            System.exit(0);
        });
    }

    // ------------------------------------------------
    // LEGENDA DAS EMBARCAÇÕES
    // ------------------------------------------------

    private static JPanel criarLegenda() {

        JPanel painel = new JPanel(
                new GridLayout(5, 1, 4, 4));

        painel.setBorder(
                BorderFactory.createTitledBorder(
                        "Frota de embarcações"));

        painel.setPreferredSize(
                new Dimension(255, 330));

        for (int i = 0; i < tamanhosNavios.length; i++) {

            JLabel label = new JLabel(nomesNavios[i]);

            label.setFont(FONTE_LEGENDA);

            BufferedImage imagem = imagemDoNavio(i + 1);

            if (imagem != null) {

                label.setIcon(
                        ajustarImagem(imagem, 105, 42));
            }

            label.setHorizontalTextPosition(
                    SwingConstants.RIGHT);

            label.setVerticalTextPosition(
                    SwingConstants.CENTER);

            painel.add(label);
        }

        return painel;
    }

    // ------------------------------------------------
    // MONTAGEM DO TABULEIRO
    // ------------------------------------------------

    public static void iniciarTabuleiro(
            int tamanho,
            int totalVidas,
            String titulo) {

        JFrame janela = new JFrame(titulo);

        janela.setDefaultCloseOperation(
                JFrame.EXIT_ON_CLOSE);

        janela.setSize(850, 680);

        janela.setLayout(
                new BorderLayout(8, 8));

        int[][] mapa = new int[tamanho][tamanho];

        BotaoNaval[][] botoes = new BotaoNaval[tamanho][tamanho];

        // CONTROLE DO JOGO

        final int[] vidas = { totalVidas };

        final int[] acertos = { 0 };

        final int[] erros = { 0 };

        final int totalPartes = 15;

        final boolean[] jogoEncerrado = { false };

        // ------------------------------------------------
        // PLACAR
        // ------------------------------------------------

        JLabel placar = new JLabel(
                "Chances: " + vidas[0] +
                        " | Acertos: 0/" + totalPartes +
                        " | Erros: 0",
                SwingConstants.CENTER);

        placar.setFont(FONTE_PLACAR);

        janela.add(placar, BorderLayout.NORTH);

        // =================================================
        // POSICIONAMENTO DOS CINCO NAVIOS
        // =================================================

        int[] linhas = new int[tamanho];

        for (int i = 0; i < tamanho; i++) {
            linhas[i] = i;
        }

        Random random = new Random();

        // Embaralha as linhas.

        for (int i = tamanho - 1; i > 0; i--) {

            int j = random.nextInt(i + 1);

            int aux = linhas[i];

            linhas[i] = linhas[j];

            linhas[j] = aux;
        }

        // Cada embarcação ocupa uma linha exclusiva.

        for (int i = 0; i < tamanhosNavios.length; i++) {

            int comprimento = tamanhosNavios[i];

            int linha = linhas[i];

            int colunaInicial = random.nextInt(tamanho - comprimento + 1);

            for (int j = 0; j < comprimento; j++) {

                mapa[linha][colunaInicial + j] = i + 1;
            }
        }

        // =================================================
        // CRIAÇÃO DA GRADE
        // =================================================

        char[] letras = {
                'A', 'B', 'C', 'D',
                'E', 'F', 'G', 'H'
        };

        JPanel grade = new JPanel(
                new GridLayout(
                        tamanho + 1,
                        tamanho + 1,
                        2,
                        2));

        grade.setBackground(COR_TABULEIRO);

        for (int l = 0; l <= tamanho; l++) {

            for (int c = 0; c <= tamanho; c++) {

                if (l == 0 && c == 0) {

                    grade.add(new JLabel(""));

                } else if (l == 0) {

                    grade.add(
                            criarCabecalho(
                                    String.valueOf(c)));

                } else if (c == 0) {

                    grade.add(
                            criarCabecalho(
                                    String.valueOf(letras[l - 1])));

                } else {

                    final int linha = l - 1;

                    final int coluna = c - 1;

                    BotaoNaval botao = new BotaoNaval();

                    // --------------------------------------------
                    // EVENTO DE CLIQUE
                    // --------------------------------------------

                    botao.addActionListener(e -> {

                        if (jogoEncerrado[0] ||
                                !botao.isEnabled()) {
                            return;
                        }

                        // Impede clicar novamente na mesma casa.

                        botao.setEnabled(false);

                        int tipo = mapa[linha][coluna];

                        // ----------------------------------
                        // ACERTOU UMA EMBARCAÇÃO
                        // ----------------------------------

                        if (tipo != 0) {

                            acertos[0]++;

                            // Revela a embarcação nesta casa.
                            botao.revelarNavio();

                            // Coloca a explosão sobre o navio.
                            botao.definirEfeito(imgExplosao);

                            if (imgExplosao == null) {
                                botao.setText("O");
                                botao.setForeground(COR_ACERTO);
                            } else {
                                botao.setText("");
                            }

                            // --------------------------------
                            // ERROU: ÁGUA
                            // --------------------------------

                        } else {

                            erros[0]++;

                            vidas[0]--;

                            botao.definirEfeito(imgAgua);

                            if (imgAgua == null) {
                                botao.setText("X");
                                botao.setForeground(COR_ERRO);
                            } else {
                                botao.setText("");
                            }
                        }

                        // --------------------------------
                        // ATUALIZAÇÃO DO PLACAR
                        // --------------------------------

                        placar.setText(
                                "Chances: " + vidas[0] +
                                        " | Acertos: " +
                                        acertos[0] + "/" + totalPartes +
                                        " | Erros: " + erros[0]);

                        // --------------------------------
                        // VERIFICA O FIM DO JOGO
                        // --------------------------------

                        if (acertos[0] >= totalPartes) {

                            jogoEncerrado[0] = true;

                            desativarTudo(botoes, tamanho);

                            revelarGabarito(
                                    mapa,
                                    botoes,
                                    tamanho);

                            JOptionPane.showMessageDialog(
                                    janela,
                                    "Parabéns! Você venceu!");

                        } else if (vidas[0] <= 0) {

                            jogoEncerrado[0] = true;

                            desativarTudo(botoes, tamanho);

                            revelarGabarito(
                                    mapa,
                                    botoes,
                                    tamanho);

                            JOptionPane.showMessageDialog(
                                    janela,
                                    "Game Over! Suas chances acabaram.");
                        }
                    });

                    botoes[linha][coluna] = botao;

                    grade.add(botao);
                }
            }
        }

        // ------------------------------------------------
        // CONFIGURAÇÃO DAS IMAGENS DOS NAVIOS
        // ------------------------------------------------

        configurarPartesNavios(
                mapa,
                botoes,
                tamanho);

        // ------------------------------------------------
        // ORGANIZAÇÃO DA JANELA
        // ------------------------------------------------

        JPanel centro = new JPanel(
                new BorderLayout(8, 8));

        centro.add(
                grade,
                BorderLayout.CENTER);

        centro.add(
                criarLegenda(),
                BorderLayout.EAST);

        centro.setBorder(
                BorderFactory.createEmptyBorder(
                        8, 8, 8, 8));

        janela.add(
                centro,
                BorderLayout.CENTER);

        janela.setLocationRelativeTo(null);

        janela.setVisible(true);
    }

    // ------------------------------------------------------
    // CONFIGURAR AS PARTES DE CADA EMBARCAÇÃO
    // ------------------------------------------------------

    public static void configurarPartesNavios(
            int[][] mapa,
            BotaoNaval[][] botoes,
            int tamanho) {

        for (int tipo = 1; tipo <= 5; tipo++) {

            BufferedImage imagem = imagemDoNavio(tipo);

            for (int l = 0; l < tamanho; l++) {

                int inicio = -1;

                for (int c = 0; c <= tamanho; c++) {

                    boolean parteDoNavio = c < tamanho && mapa[l][c] == tipo;

                    if (parteDoNavio &&
                            inicio == -1) {

                        inicio = c;
                    }

                    if (!parteDoNavio &&
                            inicio != -1) {

                        int comprimento = c - inicio;

                        // Cada botão recebe uma parte
                        // da imagem completa do navio.

                        for (int parte = 0; parte < comprimento; parte++) {

                            BotaoNaval botao = botoes[l][inicio + parte];

                            botao.configurarNavio(
                                    imagem,
                                    parte,
                                    comprimento);
                        }

                        inicio = -1;
                    }
                }
            }
        }
    }

    // ------------------------------------------------------
    // CABEÇALHO DO TABULEIRO
    // ------------------------------------------------------

    private static JLabel criarCabecalho(String texto) {

        JLabel label = new JLabel(
                texto,
                SwingConstants.CENTER);

        label.setOpaque(true);

        label.setBackground(COR_CABECALHO);

        label.setFont(FONTE_CABECALHO);

        return label;
    }

    // ------------------------------------------------------
    // REVELAR OS NAVIOS AO TERMINAR A PARTIDA
    // ------------------------------------------------------

    public static void revelarGabarito(
            int[][] mapa,
            BotaoNaval[][] botoes,
            int tamanho) {

        for (int l = 0; l < tamanho; l++) {

            for (int c = 0; c < tamanho; c++) {

                if (mapa[l][c] != 0) {

                    // Revela todas as embarcações.
                    botoes[l][c].revelarNavio();

                    // Não remove o efeito de explosão
                    // das casas que já foram atingidas.
                }
            }
        }
    }

    // ------------------------------------------------------
    // DESATIVAR TODOS OS BOTÕES
    // ------------------------------------------------------

    public static void desativarTudo(
            BotaoNaval[][] botoes,
            int tamanho) {

        for (int l = 0; l < tamanho; l++) {

            for (int c = 0; c < tamanho; c++) {

                if (botoes[l][c] != null) {

                    botoes[l][c].setEnabled(false);
                }
            }
        }
    }

    // ------------------------------------------------------
    // MÉTODO PRINCIPAL
    // -----------------------------------------------------

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            new batalhaNaval().setVisible(true);
        });
    }
}

