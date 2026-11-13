
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;
import javax.swing.*;
import java.util.Random;

public class batalhaNaval {

    // ------------------------------------------------
    // PERSONALIZAR ANA 
    // ------------------------------------------------

    private static final Color COR_FUNDO = Color.WHITE;
    private static final Color COR_TABULEIRO = Color.DARK_GRAY;
    private static final Color COR_CABECALHO = Color.LIGHT_GRAY;
    private static final Color COR_BOTAO = new Color(135, 206, 235);
    private static final Color COR_ACERTO = Color.RED;
    private static final Color COR_ERRO = Color.BLUE;

    private static final Font FONTE_BOTAO =
            new Font("Arial", Font.BOLD, 15);

    private static final Font FONTE_PLACAR =
            new Font("Arial", Font.BOLD, 16);

    private static final Font FONTE_CABECALHO =
            new Font("Arial", Font.BOLD, 14);

    private static final Font FONTE_LEGENDA =
            new Font("Arial", Font.PLAIN, 13);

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
                        "Erro ao carregar " + nome + ": " +
                        e.getMessage());
            }
        }

        System.out.println("Imagem não encontrada: " + nome);

        return null;
    }

    // ------------------------------------------------
    // IMAGENS DAS EMBARCAÇÕES
    // ------------------------------------------------

    private static final BufferedImage imgPortaAvioes =
            carregarImagem("portaAvioes5casas.png.png");

    private static final BufferedImage imgEncouracado =
            carregarImagem("encouraçado4casas.png.png");

    private static final BufferedImage imgCruzador =
            carregarImagem("cruzador3casas.png.png");

    private static final BufferedImage imgDestroier =
            carregarImagem("destroier2casas.png.png");

    private static final BufferedImage imgSubmarino =
            carregarImagem("submarino1casa.png.png");

    // ------------------------------------------------
    // IMAGENS DOS EFEITOS
    // ------------------------------------------------

    private static final BufferedImage imgExplosao =
            carregarImagem("explosao.png.png");

    private static final BufferedImage imgAgua =
            carregarImagem("splashAgua.png.png");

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

    private static final int TOTAL_PARTES = 15;

    // ------------------------------------------------
    // VARIÁVEIS DO JOGO
    // ------------------------------------------------

    private static int[][] mapa;
    private static JButton[][] botoes;

    private static BufferedImage[][] efeitos;
    private static BufferedImage[][] imagensCelulas;

    private static int[][] partesNavios;
    private static int[][] comprimentosNavios;

    private static boolean[][] revelarNavios;

    private static int vidas;
    private static int acertos;
    private static int erros;

    private static boolean jogoEncerrado;

    private static JLabel placar;
    private static JFrame janela;

    private static int tamanhoTabuleiro;

    // ------------------------------------------------
    // IDENTIFICAR A IMAGEM DE CADA EMBARCAÇÃO
    // ------------------------------------------------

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
    // COMBINAR A EMBARCAÇÃO COM O EFEITO
    // ------------------------------------------------

    private static void atualizarBotao(int linha, int coluna) {

        JButton botao = botoes[linha][coluna];

        BufferedImage imagemNavio = imagensCelulas[linha][coluna];
        BufferedImage efeito = efeitos[linha][coluna];

        BufferedImage imagemFinal = new BufferedImage(
                70, 60, BufferedImage.TYPE_INT_ARGB);

        Graphics2D g2 = imagemFinal.createGraphics();

        g2.setRenderingHint(
                RenderingHints.KEY_INTERPOLATION,
                RenderingHints.VALUE_INTERPOLATION_BICUBIC);

        // PRIMEIRA CAMADA: EMBARCAÇÃO

        if (revelarNavios[linha][coluna] && imagemNavio != null) {

            int parte = partesNavios[linha][coluna];
            int comprimento = comprimentosNavios[linha][coluna];

            int inicio =
                    (parte * imagemNavio.getWidth()) / comprimento;

            int fim =
                    ((parte + 1) * imagemNavio.getWidth()) / comprimento;

            g2.drawImage(
                    imagemNavio,
                    0, 0, 70, 60,
                    inicio, 0, fim, imagemNavio.getHeight(),
                    null);
        }

        // SEGUNDA CAMADA: EXPLOSÃO OU ÁGUA

        if (efeito != null) {

            g2.drawImage(
                    efeito,
                    0, 0, 70, 60,
                    null);
        }

        g2.dispose();

        // EXIBE A IMAGEM SEM CLAREAR QUANDO DESABILITADA

        if ((revelarNavios[linha][coluna] && imagemNavio != null)
                || efeito != null) {

            ImageIcon icone = new ImageIcon(imagemFinal);

            botao.setIcon(icone);

            botao.setDisabledIcon(icone);
            botao.setDisabledSelectedIcon(icone);

            botao.setText("");

        } else {

            botao.setIcon(null);
            botao.setDisabledIcon(null);
            botao.setDisabledSelectedIcon(null);
        }
    }

    // ------------------------------------------------
    // DEFINIR O EFEITO DE ÁGUA OU EXPLOSÃO
    // ------------------------------------------------

    private static void definirEfeito(
            int linha,
            int coluna,
            BufferedImage imagem) {

        efeitos[linha][coluna] = imagem;

        atualizarBotao(linha, coluna);

        // REMOVE A EXPLOSÃO DEPOIS DE 1200 MILISSEGUNDOS

        if (imagem == imgExplosao) {

            Timer temporizador = new Timer(1200, e -> {

                if (efeitos[linha][coluna] == imgExplosao) {

                    efeitos[linha][coluna] = null;

                    atualizarBotao(linha, coluna);
                }
            });

            temporizador.setRepeats(false);
            temporizador.start();
        }
    }

    // ------------------------------------------------
    // MENU INICIAL
    // ------------------------------------------------

    public static void criarMenu() {

        JFrame menu = new JFrame("Batalha Naval");

        menu.setSize(420, 230);
        menu.setLocationRelativeTo(null);

        menu.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel painel = new JPanel(new GridBagLayout());

        painel.setBackground(COR_FUNDO);

        GridBagConstraints c = new GridBagConstraints();

        c.insets = new Insets(8, 5, 8, 5);
        c.fill = GridBagConstraints.HORIZONTAL;

        JLabel lblnivel = new JLabel("Nível:");

        String[] nivelJogo = {
            "Fácil (6x6)",
            "Difícil (8x8)"
        };

        JComboBox<String> cbonivel =
                new JComboBox<>(nivelJogo);

        JButton btnSalvar = new JButton("Iniciar Jogo");
        JButton btnSair = new JButton("Sair");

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

        menu.add(painel);

        // INICIAR JOGO

        btnSalvar.addActionListener(e -> {

            String nivel = (String) cbonivel.getSelectedItem();

            menu.dispose();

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

        // SAIR DO JOGO

        btnSair.addActionListener(e -> {
            System.exit(0);
        });

        menu.setVisible(true);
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

        tamanhoTabuleiro = tamanho;

        vidas = totalVidas;
        acertos = 0;
        erros = 0;

        jogoEncerrado = false;

        janela = new JFrame(titulo);

        janela.setDefaultCloseOperation(
                JFrame.EXIT_ON_CLOSE);

        janela.setSize(850, 680);

        janela.setLayout(
                new BorderLayout(8, 8));

        // MATRIZES DO JOGO

        mapa = new int[tamanho][tamanho];
        botoes = new JButton[tamanho][tamanho];

        efeitos = new BufferedImage[tamanho][tamanho];
        imagensCelulas = new BufferedImage[tamanho][tamanho];

        partesNavios = new int[tamanho][tamanho];
        comprimentosNavios = new int[tamanho][tamanho];

        revelarNavios = new boolean[tamanho][tamanho];

        // ------------------------------------------------
        // PLACAR
        // ------------------------------------------------

        placar = new JLabel(
                "Chances: " + vidas +
                " | Acertos: 0/" + TOTAL_PARTES +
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

        // EMBARALHA AS LINHAS

        for (int i = tamanho - 1; i > 0; i--) {

            int j = random.nextInt(i + 1);

            int aux = linhas[i];

            linhas[i] = linhas[j];

            linhas[j] = aux;
        }

        // CADA EMBARCAÇÃO OCUPA UMA LINHA EXCLUSIVA

        for (int i = 0; i < tamanhosNavios.length; i++) {

            int comprimento = tamanhosNavios[i];

            int linha = linhas[i];

            int colunaInicial =
                    random.nextInt(tamanho - comprimento + 1);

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

                    JButton botao = new JButton();

                    botao.setFont(FONTE_BOTAO);
                    botao.setBackground(COR_BOTAO);

                    botao.setOpaque(true);
                    botao.setFocusPainted(false);

                    botao.setMargin(
                            new Insets(0, 0, 0, 0));

                    // --------------------------------------------
                    // EVENTO DE CLIQUE
                    // --------------------------------------------

                    botao.addActionListener(e -> {

                        if (jogoEncerrado ||
                                !botao.isEnabled()) {

                            return;
                        }

                        // IMPEDE CLICAR NOVAMENTE NA MESMA CASA

                        botao.setEnabled(false);

                        int tipo = mapa[linha][coluna];

                        // ----------------------------------
                        // ACERTOU UMA EMBARCAÇÃO
                        // ----------------------------------

                        if (tipo != 0) {

                            acertos++;

                            revelarNavios[linha][coluna] = true;

                            definirEfeito(
                                    linha,
                                    coluna,
                                    imgExplosao);

                            if (imgExplosao == null) {

                                botao.setText("O");
                                botao.setForeground(COR_ACERTO);
                            }

                        // ----------------------------------
                        // ERROU: ÁGUA
                        // ----------------------------------

                        } else {

                            erros++;
                            vidas--;

                            definirEfeito(
                                    linha,
                                    coluna,
                                    imgAgua);

                            if (imgAgua == null) {

                                botao.setText("X");
                                botao.setForeground(COR_ERRO);
                            }
                        }

                        // --------------------------------
                        // ATUALIZAÇÃO DO PLACAR
                        // --------------------------------

                        placar.setText(
                                "Chances: " + vidas +
                                " | Acertos: " + acertos +
                                "/" + TOTAL_PARTES +
                                " | Erros: " + erros);

                        // --------------------------------
                        // VERIFICA O FIM DO JOGO
                        // --------------------------------

                        if (acertos >= TOTAL_PARTES) {

                            jogoEncerrado = true;

                            desativarTudo();
                            revelarGabarito();

                            finalizarPartida(
                                    "Parabéns! Você venceu!");

                        } else if (vidas <= 0) {

                            jogoEncerrado = true;

                            desativarTudo();
                            revelarGabarito();

                            finalizarPartida(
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

        configurarPartesNavios();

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

    public static void configurarPartesNavios() {

        for (int tipo = 1; tipo <= 5; tipo++) {

            BufferedImage imagem = imagemDoNavio(tipo);

            for (int l = 0; l < tamanhoTabuleiro; l++) {

                int inicio = -1;

                for (int c = 0; c <= tamanhoTabuleiro; c++) {

                    boolean parteDoNavio =
                            c < tamanhoTabuleiro &&
                            mapa[l][c] == tipo;

                    if (parteDoNavio && inicio == -1) {
                        inicio = c;
                    }

                    if (!parteDoNavio && inicio != -1) {

                        int comprimento = c - inicio;

                        // CADA BOTÃO RECEBE UMA PARTE
                        // DA IMAGEM COMPLETA DO NAVIO

                        for (int parte = 0;
                                parte < comprimento;
                                parte++) {

                            int coluna = inicio + parte;

                            imagensCelulas[l][coluna] = imagem;

                            partesNavios[l][coluna] = parte;

                            comprimentosNavios[l][coluna] =
                                    comprimento;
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

    public static void revelarGabarito() {

        for (int l = 0; l < tamanhoTabuleiro; l++) {

            for (int c = 0; c < tamanhoTabuleiro; c++) {

                if (mapa[l][c] != 0) {

                    revelarNavios[l][c] = true;

                    atualizarBotao(l, c);
                }
            }
        }
    }

    // ------------------------------------------------------
    // FINALIZAR PARTIDA E PERGUNTAR SE DESEJA JOGAR NOVAMENTE
    // ------------------------------------------------------

    public static void finalizarPartida(String mensagem) {

        int opcao = JOptionPane.showConfirmDialog(
                janela,
                mensagem + "\n\nDeseja jogar novamente?",
                "Fim de jogo",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );

        janela.dispose();

        if (opcao == JOptionPane.YES_OPTION) {

            criarMenu();

        } else {

            System.exit(0);
        }
    }

    // ------------------------------------------------------
    // DESATIVAR TODOS OS BOTÕES
    // ------------------------------------------------------

    public static void desativarTudo() {

        for (int l = 0; l < tamanhoTabuleiro; l++) {

            for (int c = 0; c < tamanhoTabuleiro; c++) {

                if (botoes[l][c] != null) {

                    botoes[l][c].setEnabled(false);
                }
            }
        }
    }

    // ------------------------------------------------------
    // MÉTODO PRINCIPAL
    // ------------------------------------------------------

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> criarMenu());
    }
}

