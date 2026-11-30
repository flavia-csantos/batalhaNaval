
//importar recursos gráficos
import java.awt.*;
//carrega e trabalha com imagens na memória
import java.awt.image.BufferedImage;
// Permite acessar arquivos armazenados nas pastas do projeto
import java.io.File;
// Faz a leitura dos arquivos de imagem
import javax.imageio.ImageIO;
// Importa os componentes da interface gráfica
import javax.swing.*;
// Gera números aleatórios para posicionar os navios
import java.util.Random;

//classe principal com as regras do jogo
public class batalhaNaval {

    // CORES QUE VOCÊ PODE MUDAR, ANA
    private static final Color COR_FUNDO = new Color(8, 77, 110);
    private static final Color COR_TABULEIRO = Color.BLACK;
    private static final Color COR_CABECALHO = new Color(84, 117, 157);
    private static final Color COR_BOTAO = new Color(41, 115, 187);
    
     // Objeto que sorteia posições aleatórias para os navios.
    private static final Random random = new Random();
    //-----------------------------------------
    // IMAGENS cada variável armazena a imagem de um navio
    //-----------------------------------------
    private static BufferedImage imgPortaAvioes =
            carregarImagem("portaAvioes5casas.png.png");

    private static BufferedImage imgEncouracado =
            carregarImagem("encouraçado4casas.png.png");

    private static BufferedImage imgCruzador =
            carregarImagem("cruzador3casas.png.png");

    private static BufferedImage imgDestroier =
            carregarImagem("destroier2casas.png.png");

    private static BufferedImage imgSubmarino =
            carregarImagem("submarino1casa.png.png");

    private static BufferedImage imgExplosao =
            carregarImagem("explosao.png.png");

    private static BufferedImage imgAgua =
            carregarImagem("splashAgua.png.png");
    //-----------------------------------------
    // INFORMAÇÕES DOS NAVIOS
    //-----------------------------------------
    // Nomes dos navios. O índice 0 fica vazio; os tipos válidos vão de 1 a 5
    private static String[] nomesNavios = {
            "",
            "Porta-aviões",
            "Encouraçado",
            "Cruzador",
            "Destróier",
            "Submarino"
    };
// TAMANHO DOS NAVIOS: cada posição informa quantas casas aquele tipo ocupa
    private static int[] tamanhosNavios = {
            0, 5, 4, 3, 2, 1
    };
// QUANTIDADE DE NAVIOS NO FÁCIL: altere os números para mudar a composição da frota
    private static int[] frotaFacil = {
            0, 1, 1, 1, 2, 4
    };
// QUANTIDADE DE NAVIOS NO DIFÍCIL: altere os números para mudar a composição da frota
    private static int[] frotaDificil = {
            0, 1, 2, 2, 2, 6
    };
    //-----------------------------------------
    // VARIÁVEIS DO JOGO
    //-----------------------------------------
    // MATRIZES: mapa guarda 0 para água e números de 1 a 5 para os tipos de navio.
    private static int[][] mapa;
    // Guarda o botão visual de cada casa do tabuleiro.
    private static JButton[][] botoes;

    // Guarda o efeito visual (explosão ou água) de cada casa.
    private static BufferedImage[][] efeitos;
    // Indica se a imagem do navio daquela casa deve ficar visível.
    private static boolean[][] revelarNavios;

    // Guarda o número da parte do navio que ocupa cada casa.
    private static int[][] partesNavios;
    // Guarda o comprimento total do navio que ocupa cada casa.
    private static int[][] comprimentosNavios;
    // Guarda a imagem do navio em cada casa ocupada.
    private static BufferedImage[][] imagensCelulas;

    // TAMANHO DO TABULEIRO: recebe 6 no fácil ou 8 no difícil.
    private static int tamanhoTabuleiro;
    // TIROS/TENTATIVAS RESTANTES do jogador.
    private static int vidas;
    // Quantidade de partes de navios já acertadas.
    private static int acertos;
    // Quantidade de tiros que acertaram água.
    private static int erros;
    // Total de casas ocupadas pelos navios; define quantos acertos são necessários para vencer.
    private static int totalPartes;

    // Impede jogadas depois que a partida termina.
    private static boolean jogoEncerrado;

    // Vetor com a frota escolhida para a partida atual.
    private static int[] frotaAtual;

    // Componente de texto que mostra os números do jogo.
    private static JLabel placar;
    // Janela principal do tabuleiro.
    private static JFrame janela;
    //-----------------------------------------
    // CARREGAR IMAGEM
    //-----------------------------------------
// CARREGAR IMAGEM: testa diferentes pastas e devolve a imagem encontrada; se falhar, devolve null.
    private static BufferedImage carregarImagem(String nome) {
        // Possíveis caminhos onde os arquivos de imagem podem estar.
        String[] caminhos = {
                "batalhanaval/img/" + nome,
                "img/" + nome,
                "../batalhanaval/img/" + nome
        };

        // Testa os caminhos um por um.
        for (String caminho : caminhos) {
            try {
                // Cria uma referência ao arquivo no caminho atual.
                File arquivo = new File(caminho);
                // Se o arquivo existir, tenta carregar sua imagem.
                if (arquivo.exists()) {
                    // Devolve a imagem e encerra este método.
                    return ImageIO.read(arquivo);
                }
            // Trata uma falha de leitura sem encerrar imediatamente o jogo.
            } catch (Exception e) {
                System.out.println("Erro ao carregar imagem: " + nome);
            }
        }

        // AVISO: nenhum dos caminhos testados continha a imagem.
        System.out.println("Imagem não encontrada: " + nome);
        return null;
    }
    // ----------------------------------------
    // IDENTIFICAR IMAGEM DO NAVIO
    // ----------------------------------------
// IDENTIFICAR IMAGEM: recebe o tipo numérico e devolve a imagem correspondente.
    private static BufferedImage imagemDoNavio(int tipo) {
        // switch escolhe qual caso executar conforme o valor de tipo.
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
    // ----------------------------------------
    // MENU INICIAL
    // ----------------------------------------
// MENU INICIAL: cria a janela para escolher a dificuldade ou sair.
    public static void criarMenu() {
        // Cria a janela do menu.
        JFrame menu = new JFrame("Batalha Naval");

        // TAMANHO DO MENU em pixels: largura e altura.
        menu.setSize(420, 230);
        // Centraliza a janela na tela.
        menu.setLocationRelativeTo(null);
        // Encerra o programa quando o menu é fechado.
        menu.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // Painel que organiza os componentes do menu.
        JPanel painel = new JPanel(new GridBagLayout());
        painel.setBackground(COR_FUNDO);

        // Define posições e espaçamentos dos componentes no painel.
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(8, 5, 8, 5);

        JLabel lblNivel = new JLabel("Nível:");

        // Opções de dificuldade mostradas na lista.
        String[] niveis = {
                "Fácil (6x6)",
                "Difícil (8x8)"
        };

        // Lista suspensa para escolher Fácil ou Difícil.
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

        // Executa este bloco quando o botão Iniciar é clicado.
        btnIniciar.addActionListener(e -> {
            // Fecha o menu antes de abrir o tabuleiro.
            menu.dispose();
            // Índice 0 significa Fácil; a outra opção inicia o modo Difícil.
            if (cbNivel.getSelectedIndex() == 0) {
                // MODO FÁCIL: 6x6 e 30 tiros. ALTERAR TIROS DO FÁCIL mudando 30.
                iniciarTabuleiro(6, 30, frotaFacil, "Batalha Naval - Fácil");
            } else {
                // MODO DIFÍCIL: 8x8 e 40 tiros. ALTERAR TIROS DO DIFÍCIL mudando 40.
                iniciarTabuleiro(8, 40, frotaDificil, "Batalha Naval - Difícil");
            }
        });

        // O botão Sair encerra a aplicação.
        btnSair.addActionListener(e -> System.exit(0));

        menu.setVisible(true);
    }
    // ----------------------------------------
    // CALCULAR TOTAL DE PARTES DOS NAVIOS
    // ----------------------------------------
// CALCULAR TOTAL DE PARTES: soma quantidade de navios × tamanho de cada tipo.
    private static int calcularTotalPartes() {
        // Começa a soma em zero.
        int total = 0;
        // Percorre os tipos de navios de 1 a 5; o índice 0 não é utilizado.
        // Cria uma linha da legenda para cada tipo de navio.
        for (int i = 1; i <= 5; i++) {
            // Acrescenta ao total todas as casas ocupadas por esse tipo de navio.
            total += frotaAtual[i] * tamanhosNavios[i];
        }
        return total;
    }
    // ----------------------------------------
    // POSICIONAR NAVIOS NA HORIZONTAL
    // ----------------------------------------
// POSICIONAR NAVIOS: sorteia posições horizontais, evitando sobreposição e bordas.
    private static void posicionarNavios() {
        // Controla se todos os navios conseguiram ser colocados.
        boolean conseguiuPosicionar = false;

        // Se algum navio não couber após várias tentativas, recomeça a distribuição.
        while (!conseguiuPosicionar) {
            for (int l = 0; l < tamanhoTabuleiro; l++) {
                for (int col = 0; col < tamanhoTabuleiro; col++) {
                    mapa[l][col] = 0;
                    imagensCelulas[l][col] = null;
                    partesNavios[l][col] = 0;
                    comprimentosNavios[l][col] = 0;
                }
            }

            conseguiuPosicionar = true;

            for (int tipo = 1; tipo <= 5; tipo++) {
                for (int quantidade = 0; quantidade < frotaAtual[tipo]; quantidade++) {
                    int comprimento = tamanhosNavios[tipo];
                    boolean posicionado = false;
                    // Tentativas para POSICIONAR este navio; não são os tiros do jogador.
                    int tentativas = 0;

                    // Limite de 1000 sorteios. ALTERAR TENTATIVAS DE POSICIONAMENTO mudando 1000.
                    while (!posicionado && tentativas < 1000) {
                        // Conta mais uma tentativa de encontrar uma posição.
                        tentativas++;
                        // Sorteia uma linha dentro dos limites do tabuleiro.
                        int linha = random.nextInt(tamanhoTabuleiro);
                        // Sorteia a coluna inicial do navio.
                        int coluna = random.nextInt(tamanhoTabuleiro);

                        // Confere se o navio cabe na horizontal sem ultrapassar a borda.
                        boolean cabe = (coluna + comprimento <= tamanhoTabuleiro);

                        if (cabe) {
                            for (int parte = 0; parte < comprimento; parte++) {
                                // Se uma casa já estiver ocupada, esta posição não pode ser usada.
                                if (mapa[linha][coluna + parte] != 0) {
                                    cabe = false;
                                    // Interrompe a verificação ao encontrar uma casa ocupada.
                                    break;
                                }
                            }
                        }

                        if (cabe) {
                            for (int parte = 0; parte < comprimento; parte++) {
                                int col = coluna + parte;
                                // Registra o tipo do navio na matriz do jogo.
                                mapa[linha][col] = tipo;
                                // Associa a imagem correta à casa.
                                imagensCelulas[linha][col] = imagemDoNavio(tipo);
                                // Registra qual parte do navio está nesta casa.
                                partesNavios[linha][col] = parte;
                                // Registra o tamanho completo do navio.
                                comprimentosNavios[linha][col] = comprimento;
                            }
                            posicionado = true;
                        }
                    }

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
    // ----------------------------------------
    // ATUALIZAR IMAGEM DO BOTÃO
    // ----------------------------------------
// ATUALIZAR BOTÃO: redesenha uma casa usando sua cor, imagem do navio e efeito do tiro.
    private static void atualizarBotao(int linha, int coluna) {
        JButton botao = botoes[linha][coluna];

        BufferedImage imagem = imagensCelulas[linha][coluna];
        BufferedImage efeito = efeitos[linha][coluna];

        // Cria uma imagem temporária de 70x60 pixels para montar o conteúdo do botão.
        BufferedImage resultado = new BufferedImage(
                70, 60, BufferedImage.TYPE_INT_ARGB);

        // Ferramenta gráfica usada para desenhar na imagem temporária.
        Graphics2D g = resultado.createGraphics();

        // Fundo do quadrado
        g.setColor(COR_BOTAO);
        g.fillRect(0, 0, 70, 60);

        // Mostrar navio quando necessário
        // Mostra o navio somente se a casa estiver liberada para revelação e tiver imagem.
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

        // Mostrar efeito do tiro
        // Desenha o efeito de explosão/água por cima do fundo e do navio.
        if (efeito != null) {
            g.drawImage(efeito, 0, 0, 70, 60, null);
        }

        // Libera os recursos gráficos após terminar o desenho.
        g.dispose();

        ImageIcon icone = new ImageIcon(resultado);
        botao.setIcon(icone);
        botao.setDisabledIcon(icone);
        botao.setText("");
        botao.repaint();
    }
    // ----------------------------------------
    // MOSTRAR EFEITO DO TIRO
    // ----------------------------------------
// MOSTRAR EFEITO: guarda a imagem de explosão/água e atualiza o botão.
    private static void mostrarEfeito(int linha, int coluna, BufferedImage imagem) {
        efeitos[linha][coluna] = imagem;
        atualizarBotao(linha, coluna);

        // Para explosão, agenda a remoção do efeito depois de um tempo.
        if (imagem == imgExplosao && imagem != null) {
            // 1200 ms = 1,2 segundo. ALTERAR DURAÇÃO DA EXPLOSÃO mudando 1200.
            Timer tempo = new Timer(1200, e -> {
                efeitos[linha][coluna] = null;
                atualizarBotao(linha, coluna);
            });
            // Faz o temporizador disparar apenas uma vez.
            tempo.setRepeats(false);
            tempo.start();
        }
    }
    // ----------------------------------------
    // LEGENDA
    // ----------------------------------------
// LEGENDA: mostra a quantidade, o nome, o tamanho e a imagem de cada navio.
    private static JPanel criarLegenda() {
        // Organiza a legenda em cinco linhas e uma coluna.
        JPanel painel = new JPanel(new GridLayout(5, 1, 4, 4));
        painel.setBorder(
                BorderFactory.createTitledBorder(
                        "Frota de embarcações"));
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
    // ----------------------------------------
    // INICIAR TABULEIRO
    //----------------------------------------
// INICIAR TABULEIRO: configura a partida e constrói a janela do jogo.
    // Parâmetros: tamanho do tabuleiro, tiros disponíveis, frota e título da janela.
    public static void iniciarTabuleiro(
            int tamanho,
            int tiros,
            int[] frota,
            String titulo) {

        // Guarda a dimensão escolhida (6 ou 8).
        tamanhoTabuleiro = tamanho;
        // Define a quantidade inicial de tiros. ALTERAR NÚMERO DE TENTATIVAS na chamada do menu.
        vidas = tiros;
        acertos = 0;
        erros = 0;

        // Copia a frota para evitar modificar os vetores padrão.
        frotaAtual = frota.clone();
        // Calcula quantas casas de navios precisam ser acertadas para vencer.
        totalPartes = calcularTotalPartes();
        // Marca a partida como ativa.
        jogoEncerrado = false;

        // Cria as matrizes quadradas de acordo com o tamanho escolhido.
        mapa = new int[tamanho][tamanho];
        botoes = new JButton[tamanho][tamanho];
        efeitos = new BufferedImage[tamanho][tamanho];
        revelarNavios = new boolean[tamanho][tamanho];
        imagensCelulas = new BufferedImage[tamanho][tamanho];
        partesNavios = new int[tamanho][tamanho];
        comprimentosNavios = new int[tamanho][tamanho];

        // Distribui os navios antes de exibir o tabuleiro.
        posicionarNavios();

        janela = new JFrame(titulo);
        janela.setSize(850, 680);
        janela.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        janela.setLayout(new BorderLayout(8, 8));

        placar = new JLabel(
                "Tiros restantes: " + vidas
                        + " | Acertos: 0/" + totalPartes
                        + " | Água: 0",
                SwingConstants.CENTER);
        placar.setFont(new Font("Arial", Font.BOLD, 16));

        janela.add(placar, BorderLayout.NORTH);

        // Grade com cabeçalhos de coordenadas e botões das casas.
        JPanel grade = new JPanel(
                new GridLayout(tamanho + 1, tamanho + 1, 2, 2));
        grade.setBackground(COR_TABULEIRO);

        // Letras usadas para identificar as linhas.
        char[] letras = {'A', 'B', 'C', 'D', 'E', 'F', 'G', 'H'};

        // Percorre linhas incluindo a primeira linha reservada aos números.
        for (int l = 0; l <= tamanho; l++) {
            // Percorre colunas incluindo a primeira coluna reservada às letras.
            for (int col = 0; col <= tamanho; col++) {
                if (l == 0 && col == 0) {
                    grade.add(new JLabel(""));
                } else if (l == 0) {
                    grade.add(criarCabecalho(String.valueOf(col)));
                } else if (col == 0) {
                    grade.add(criarCabecalho(
                            String.valueOf(letras[l - 1])));
                } else {
                    // Converte a posição visual para o índice da matriz, que começa em zero.
                    final int linha = l - 1;
                    // Guarda a coluna da matriz para uso dentro do evento do botão.
                    final int coluna = col - 1;

                    // Cria o botão que representa uma casa do tabuleiro.
                    JButton botao = new JButton();
                    botao.setBackground(COR_BOTAO);
                    botao.setOpaque(true);
                    botao.setFocusPainted(false);
                    botao.setMargin(new Insets(0, 0, 0, 0));

                    // Salva o botão na matriz para atualizá-lo posteriormente.
                    botoes[linha][coluna] = botao;

                    // Define a ação executada quando o jogador clica nesta casa.
                    botao.addActionListener(e -> {
                        // Se a partida acabou, ignora o clique.
                        if (jogoEncerrado) {
                            return;
                        }

                        // Desativa esta casa para impedir que seja clicada novamente.
                        botao.setEnabled(false);
                        // Cada clique válido consome um tiro. ALTERAR REGRA DE TENTATIVAS neste ponto.
                        vidas--;

                        // Consulta o mapa: zero é água; valores de 1 a 5 são navios.
                        int tipo = mapa[linha][coluna];

                        // Se não for zero, o jogador acertou uma parte de navio.
                        if (tipo != 0) {
                            // Soma um acerto.
                            acertos++;
                            // Libera a imagem do navio nesta casa.
                            revelarNavios[linha][coluna] = true;
                            if (imgExplosao != null) {
                                mostrarEfeito(linha, coluna, imgExplosao);
                            // Caso seja zero, o tiro acertou água.
                        } else {
                                botao.setText("O");
                                botao.setForeground(Color.RED);
                            }
                        } else {
                            // Soma um tiro na água.
                            erros++;
                            if (imgAgua != null) {
                                mostrarEfeito(linha, coluna, imgAgua);
                            } else {
                                botao.setText("X");
                                botao.setForeground(Color.BLUE);
                            }
                        }

                        // Atualiza os números exibidos no placar.
                        placar.setText(
                                "Tiros restantes: " + vidas
                                        + " | Acertos: " + acertos
                                        + "/" + totalPartes
                                        + " | Água: " + erros);

                        // VITÓRIA: todas as partes dos navios foram acertadas.
                        if (acertos == totalPartes) {
                            jogoEncerrado = true;
                            desativarTudo();
                            revelarGabarito();
                            finalizarPartida("Parabéns! Você venceu!");
                        // DERROTA: os tiros disponíveis chegaram a zero.
                        } else if (vidas == 0) {
                            jogoEncerrado = true;
                            desativarTudo();
                            revelarGabarito();
                            finalizarPartida("Game Over! Seus tiros acabaram.");
                        }
                    });

                    grade.add(botao);
                }
            }
        }

        JPanel centro = new JPanel(new BorderLayout(8, 8));
        centro.add(grade, BorderLayout.CENTER);
        centro.add(criarLegenda(), BorderLayout.EAST);
        centro.setBorder(
                BorderFactory.createEmptyBorder(8, 8, 8, 8));

        janela.add(centro, BorderLayout.CENTER);
        janela.setLocationRelativeTo(null);
        janela.setVisible(true);
    }

// CRIAR CABEÇALHO: monta as etiquetas das letras e números do tabuleiro.
    private static JLabel criarCabecalho(String texto) {
        JLabel label = new JLabel(texto, SwingConstants.CENTER);
        label.setOpaque(true);
        label.setBackground(COR_CABECALHO);
        label.setFont(new Font("Arial", Font.BOLD, 14));
        return label;
    }
    // ----------------------------------------
    // REVELAR NAVIOS E ÁGUA RESTANTE NO FINAL
    // ----------------------------------------
// REVELAR GABARITO: no fim da partida, mostra todos os navios e as casas de água restantes.
    public static void revelarGabarito() {
        for (int l = 0; l < tamanhoTabuleiro; l++) {
            for (int col = 0; col < tamanhoTabuleiro; col++) {
                if (mapa[l][col] != 0) {
                    revelarNavios[l][col] = true;
                } else {
                    // Preenche a água que ficou por clicar com a imagem splashAgua
                    if (efeitos[l][col] == null) {
                        efeitos[l][col] = imgAgua;
                    }
                }
                atualizarBotao(l, col);
            }
        }
    }

// DESATIVAR TUDO: impede novos cliques em todas as casas.
    public static void desativarTudo() {
        for (int l = 0; l < tamanhoTabuleiro; l++) {
            for (int col = 0; col < tamanhoTabuleiro; col++) {
                botoes[l][col].setEnabled(false);
            }
        }
    }

// FINALIZAR PARTIDA: mostra o resultado e pergunta se o jogador deseja jogar novamente.
    public static void finalizarPartida(String mensagem) {
        // Abre uma caixa de diálogo com as opções Sim e Não.
        int opcao = JOptionPane.showConfirmDialog(
                janela,
                mensagem + "\n\nDeseja jogar novamente?",
                "Fim de jogo",
                JOptionPane.YES_NO_OPTION);

        // Fecha a janela do tabuleiro.
        janela.dispose();

        // Se escolher Sim, volta ao menu; caso contrário, encerra o programa.
        if (opcao == JOptionPane.YES_OPTION) {
            criarMenu();
        } else {
            System.exit(0);
        }
    }

// MAIN: ponto de entrada do programa Java.
    public static void main(String[] args) {
        // Inicia a interface Swing na fila própria de eventos gráficos.
        SwingUtilities.invokeLater(() -> criarMenu());
    }
}
