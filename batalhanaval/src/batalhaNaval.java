
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;
import javax.swing.*;
import java.util.Random;

public class batalhaNaval {

    // CORES PARA PERSONALIZAR ANA
    private static final Color COR_FUNDO = Color.WHITE;
    private static final Color COR_TABULEIRO = Color.DARK_GRAY;
    private static final Color COR_CABECALHO = Color.LIGHT_GRAY;
    private static final Color COR_BOTAO = new Color(135, 206, 235);

    private static final Random random = new Random();

    // IMAGENS
    private static BufferedImage imgPortaAvioes = carregarImagem("portaAvioes5casas.png.png");

    private static BufferedImage imgEncouracado = carregarImagem("encouraçado4casas.png.png");

    private static BufferedImage imgCruzador = carregarImagem("cruzador3casas.png.png");

    private static BufferedImage imgDestroier = carregarImagem("destroier2casas.png.png");

    private static BufferedImage imgSubmarino = carregarImagem("submarino1casa.png.png");

    private static BufferedImage imgExplosao = carregarImagem("explosao.png.png");

    private static BufferedImage imgAgua = carregarImagem("splashAgua.png.png");

    // INFORMAÇÕES DOS NAVIOS
    // 1 = Porta-aviões
    // 2 = Encouraçado
    // 3 = Cruzador
    // 4 = Destróier
    // 5 = Submarino

    private static String[] nomesNavios = {
            "",
            "Porta-aviões",
            "Encouraçado",
            "Cruzador",
            "Destróier",
            "Submarino"
    };

    private static int[] tamanhosNavios = {
            0, 5, 4, 3, 2, 1
    };

    // Quantidade de navios por nível
    private static int[] frotaFacil = {
            0, 1, 1, 1, 2, 4
    };

    private static int[] frotaDificil = {
            0, 1, 2, 2, 2, 6
    };

    // VARIÁVEIS DO JOGO
    private static int[][] mapa;
    private static JButton[][] botoes;

    private static BufferedImage[][] efeitos;
    private static boolean[][] revelarNavios;

    private static int[][] partesNavios;
    private static int[][] comprimentosNavios;
    private static BufferedImage[][] imagensCelulas;

    private static int tamanhoTabuleiro;
    private static int vidas;
    private static int acertos;
    private static int erros;
    private static int totalPartes;

    private static boolean jogoEncerrado;

    private static int[] frotaAtual;

    private static JLabel placar;
    private static JFrame janela;

    // ------------------------------------------------
    // CARREGAR IMAGENS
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
                    return ImageIO.read(arquivo);
                }

            } catch (Exception e) {
                System.out.println("Erro ao carregar imagem: " + nome);
            }
        }

        System.out.println("Imagem não encontrada: " + nome);
        return null;
    }

    // ------------------------------------------------
    // IDENTIFICAR IMAGEM DO NAVIO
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

        JLabel lblNivel = new JLabel("Nível:");

        String[] niveis = {
                "Fácil (6x6)",
                "Difícil (8x8)"
        };

        JComboBox<String> cbNivel = new JComboBox<>(niveis);

        JButton btnIniciar = new JButton("Iniciar Jogo");
        JButton btnSair = new JButton("Sair");

        c.gridx = 0;
        c.gridy = 0;
        painel.add(lblNivel, c);

        c.gridx = 1;
        painel.add(cbNivel, c);

        JPanel painelBotoes = new JPanel();
        painelBotoes.add(btnIniciar);
        painelBotoes.add(btnSair);

        c.gridx = 0;
        c.gridy = 1;
        c.gridwidth = 2;
        painel.add(painelBotoes, c);

        menu.add(painel);

        btnIniciar.addActionListener(e -> {

            menu.dispose();

            if (cbNivel.getSelectedIndex() == 0) {

                iniciarTabuleiro(
                        6, 30, frotaFacil,
                        "Batalha Naval - Fácil");

            } else {

                iniciarTabuleiro(
                        8, 40, frotaDificil,
                        "Batalha Naval - Difícil");
            }
        });

        btnSair.addActionListener(e -> System.exit(0));

        menu.setVisible(true);
    }

    // ------------------------------------------------
    // CALCULAR QUANTIDADE TOTAL DE PARTES
    // ------------------------------------------------

    private static int calcularTotalPartes() {

        int total = 0;

        for (int i = 1; i <= 5; i++) {
            total += frotaAtual[i] * tamanhosNavios[i];
        }

        return total;
    }

    // ------------------------------------------------
    // POSICIONAR NAVIOS ALEATORIAMENTE NA HORIZONTAL
    // ------------------------------------------------

    private static void posicionarNavios() {

        boolean conseguiuPosicionar = false;

        // Tenta novamente caso não consiga posicionar toda a frota.

        while (!conseguiuPosicionar) {

            // Limpa o tabuleiro antes de uma nova tentativa.

            for (int l = 0; l < tamanhoTabuleiro; l++) {

                for (int c = 0; c < tamanhoTabuleiro; c++) {

                    mapa[l][c] = 0;
                    imagensCelulas[l][c] = null;
                    partesNavios[l][c] = 0;
                    comprimentosNavios[l][c] = 0;
                }
            }

            conseguiuPosicionar = true;

            // Percorre os cinco tipos de embarcação.

            for (int tipo = 1; tipo <= 5; tipo++) {

                // Posiciona a quantidade de cada tipo.

                for (int quantidade = 0; quantidade < frotaAtual[tipo]; quantidade++) {

                    int comprimento = tamanhosNavios[tipo];

                    boolean posicionado = false;
                    int tentativas = 0;

                    // Procura uma posição livre.

                    while (!posicionado && tentativas < 1000) {

                        tentativas++;

                        int linha = random.nextInt(tamanhoTabuleiro);
                        int coluna = random.nextInt(tamanhoTabuleiro);

                        // Verifica se o navio cabe na horizontal.

                        boolean cabe = coluna + comprimento <= tamanhoTabuleiro;

                        // Verifica se todas as casas estão livres.

                        if (cabe) {

                            for (int parte = 0; parte < comprimento; parte++) {

                                if (mapa[linha][coluna + parte] != 0) {

                                    cabe = false;
                                    break;
                                }
                            }
                        }

                        // Posiciona o navio horizontalmente.

                        if (cabe) {

                            for (int parte = 0; parte < comprimento; parte++) {

                                int c = coluna + parte;

                                mapa[linha][c] = tipo;

                                imagensCelulas[linha][c] = imagemDoNavio(tipo);

                                partesNavios[linha][c] = parte;

                                comprimentosNavios[linha][c] = comprimento;
                            }

                            posicionado = true;
                        }
                    }

                    // Se não conseguir posicionar, reinicia a frota.

                    if (!posicionado) {

                        conseguiuPosicionar = false;
                        break;
                    }
                }

                if (!conseguiuPosicionar) {
                    break;
                }
            }
        }
    }

    // ------------------------------------------------
    // MOSTRAR IMAGEM NO BOTÃO
    // ------------------------------------------------

    private static void atualizarBotao(int linha, int coluna) {

        JButton botao = botoes[linha][coluna];

        BufferedImage imagem = imagensCelulas[linha][coluna];
        BufferedImage efeito = efeitos[linha][coluna];

        BufferedImage resultado = new BufferedImage(
                70, 60, BufferedImage.TYPE_INT_ARGB);

        Graphics2D g = resultado.createGraphics();

        // Mostra a parte correspondente do navio.

        if (revelarNavios[linha][coluna] && imagem != null) {

            int parte = partesNavios[linha][coluna];
            int comprimento = comprimentosNavios[linha][coluna];

            int inicio = parte * imagem.getWidth() / comprimento;
            int fim = (parte + 1) * imagem.getWidth() / comprimento;

            g.drawImage(
                    imagem,
                    0, 0, 70, 60,
                    inicio, 0, fim, imagem.getHeight(),
                    null);
        }

        // Mostra o efeito de tiro.

        if (efeito != null) {
            g.drawImage(efeito, 0, 0, 70, 60, null);
        }

        g.dispose();

        if ((revelarNavios[linha][coluna] && imagem != null)
                || efeito != null) {

            ImageIcon icone = new ImageIcon(resultado);

            botao.setIcon(icone);
            botao.setDisabledIcon(icone);
            botao.setText("");
        }
    }

    // ------------------------------------------------
    // MOSTRAR EFEITO DO TIRO
    // ------------------------------------------------

    private static void mostrarEfeito(
            int linha, int coluna, BufferedImage imagem) {

        efeitos[linha][coluna] = imagem;

        atualizarBotao(linha, coluna);

        if (imagem == imgExplosao && imagem != null) {

            Timer tempo = new Timer(1200, e -> {

                efeitos[linha][coluna] = null;
                atualizarBotao(linha, coluna);
            });

            tempo.setRepeats(false);
            tempo.start();
        }
    }

    // ------------------------------------------------
    // LEGENDA
    // ------------------------------------------------

    private static JPanel criarLegenda() {

        JPanel painel = new JPanel(new GridLayout(5, 1, 4, 4));

        painel.setBorder(
                BorderFactory.createTitledBorder("Frota de embarcações"));

        painel.setPreferredSize(new Dimension(255, 330));

        for (int i = 1; i <= 5; i++) {

            JLabel label = new JLabel(
                    frotaAtual[i] + "x " + nomesNavios[i]
                            + " (" + tamanhosNavios[i] + " casas)");

            BufferedImage imagem = imagemDoNavio(i);

            if (imagem != null) {

                Image redimensionada = imagem.getScaledInstance(
                        75, 35, Image.SCALE_SMOOTH);

                label.setIcon(new ImageIcon(redimensionada));
            }

            painel.add(label);
        }

        return painel;
    }

    // ------------------------------------------------
    // INICIAR TABULEIRO
    // ------------------------------------------------

    public static void iniciarTabuleiro(
            int tamanho,
            int tiros,
            int[] frota,
            String titulo) {

        tamanhoTabuleiro = tamanho;
        vidas = tiros;
        acertos = 0;
        erros = 0;

        frotaAtual = frota.clone();

        totalPartes = calcularTotalPartes();

        jogoEncerrado = false;

        // Criar matrizes.

        mapa = new int[tamanho][tamanho];
        botoes = new JButton[tamanho][tamanho];

        efeitos = new BufferedImage[tamanho][tamanho];
        revelarNavios = new boolean[tamanho][tamanho];

        imagensCelulas = new BufferedImage[tamanho][tamanho];

        partesNavios = new int[tamanho][tamanho];
        comprimentosNavios = new int[tamanho][tamanho];

        // Posicionar frota.

        posicionarNavios();

        // Criar janela.

        janela = new JFrame(titulo);
        janela.setSize(850, 680);
        janela.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        janela.setLayout(new BorderLayout(8, 8));

        // PLACAR

        placar = new JLabel(
                "Tiros restantes: " + vidas
                        + " | Acertos: 0/" + totalPartes
                        + " | Água: 0",
                SwingConstants.CENTER);

        placar.setFont(new Font("Arial", Font.BOLD, 16));

        janela.add(placar, BorderLayout.NORTH);

        // GRADE

        JPanel grade = new JPanel(
                new GridLayout(tamanho + 1, tamanho + 1, 2, 2));

        grade.setBackground(COR_TABULEIRO);

        char[] letras = {
                'A', 'B', 'C', 'D', 'E', 'F', 'G', 'H'
        };

        for (int l = 0; l <= tamanho; l++) {

            for (int c = 0; c <= tamanho; c++) {

                if (l == 0 && c == 0) {

                    grade.add(new JLabel(""));

                } else if (l == 0) {

                    grade.add(criarCabecalho(String.valueOf(c)));

                } else if (c == 0) {

                    grade.add(criarCabecalho(
                            String.valueOf(letras[l - 1])));

                } else {

                    final int linha = l - 1;
                    final int coluna = c - 1;

                    JButton botao = new JButton();

                    botao.setBackground(COR_BOTAO);
                    botao.setOpaque(true);
                    botao.setFocusPainted(false);
                    botao.setMargin(new Insets(0, 0, 0, 0));

                    botoes[linha][coluna] = botao;

                    // EVENTO DE CLIQUE

                    botao.addActionListener(e -> {

                        if (jogoEncerrado) {
                            return;
                        }

                        botao.setEnabled(false);

                        // Cada clique consome um tiro.

                        vidas--;

                        int tipo = mapa[linha][coluna];

                        if (tipo != 0) {

                            // ACERTOU

                            acertos++;

                            revelarNavios[linha][coluna] = true;

                            mostrarEfeito(
                                    linha, coluna, imgExplosao);

                            if (imgExplosao == null) {
                                botao.setText("O");
                                botao.setForeground(Color.RED);
                            }

                        } else {

                            // TIRO NA ÁGUA

                            erros++;

                            mostrarEfeito(
                                    linha, coluna, imgAgua);

                            if (imgAgua == null) {
                                botao.setText("X");
                                botao.setForeground(Color.BLUE);
                            }

                        }

                        // ATUALIZAR PLACAR

                        placar.setText(
                                "Tiros restantes: " + vidas
                                        + " | Acertos: " + acertos
                                        + "/" + totalPartes
                                        + " | Água: " + erros);

                        // VERIFICAR VITÓRIA OU DERROTA

                        if (acertos == totalPartes) {

                            jogoEncerrado = true;

                            desativarTudo();
                            revelarGabarito();

                            finalizarPartida(
                                    "Parabéns! Você venceu!");

                        } else if (vidas == 0) {

                            jogoEncerrado = true;

                            desativarTudo();
                            revelarGabarito();

                            finalizarPartida(
                                    "Game Over! Seus tiros acabaram.");
                        }
                    });

                    grade.add(botao);
                }
            }
        }

        // ORGANIZAÇÃO DA JANELA

        JPanel centro = new JPanel(new BorderLayout(8, 8));

        centro.add(grade, BorderLayout.CENTER);
        centro.add(criarLegenda(), BorderLayout.EAST);

        centro.setBorder(
                BorderFactory.createEmptyBorder(8, 8, 8, 8));

        janela.add(centro, BorderLayout.CENTER);

        janela.setLocationRelativeTo(null);
        janela.setVisible(true);
    }

    // ------------------------------------------------
    // CABEÇALHO DO TABULEIRO
    // ------------------------------------------------

    private static JLabel criarCabecalho(String texto) {

        JLabel label = new JLabel(texto, SwingConstants.CENTER);

        label.setOpaque(true);
        label.setBackground(COR_CABECALHO);
        label.setFont(new Font("Arial", Font.BOLD, 14));

        return label;
    }

    // ------------------------------------------------
    // REVELAR NAVIOS NO FINAL
    // ------------------------------------------------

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

    // ------------------------------------------------
    // DESATIVAR BOTÕES
    // ------------------------------------------------

    public static void desativarTudo() {

        for (int l = 0; l < tamanhoTabuleiro; l++) {

            for (int c = 0; c < tamanhoTabuleiro; c++) {

                botoes[l][c].setEnabled(false);
            }
        }
    }

    // ------------------------------------------------
    // FINALIZAR PARTIDA
    // ------------------------------------------------

    public static void finalizarPartida(String mensagem) {

        int opcao = JOptionPane.showConfirmDialog(
                janela,
                mensagem + "\n\nDeseja jogar novamente?",
                "Fim de jogo",
                JOptionPane.YES_NO_OPTION);

        janela.dispose();

        if (opcao == JOptionPane.YES_OPTION) {
            criarMenu();
        } else {
            System.exit(0);
        }
    }

    // ------------------------------------------------
    // MÉTODO PRINCIPAL
    // ------------------------------------------------

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> criarMenu());
    }
}
