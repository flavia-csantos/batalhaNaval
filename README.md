# BatalhaNaval
Este é um repositório relacionado a um jogo de Batalha Naval em Java proposto em sala de aula, com interface gráfica em Swing, para um jogador só. Você tenta afundar uma frota escondida pelo computador antes que os tiros acabem.

# Como o jogo funciona:

Um menu permite escolher a dificuldade ou sair.
Os navios são sorteados no tabuleiro, sempre na horizontal.
Cada clique gasta um tiro e mostra uma explosão com a parte do navio, ou um respingo de água.
Você vence ao acertar todas as partes e perde se os tiros acabarem. No fim, o jogo pergunta se quer jogar de novo.

| Jogo                   | Fácil        | Difícil      |
|------------------------|:------------:|:------------:|
| Tabuleiro              |   6x6        |   8x8        |
| Tiros                  |   30         |   40         |
| Casas com navio        |   20 de 36   |   29 de 64   |
| Porta-aviões (5 casas) |   1          |   1          |
| Encouraçado (4)        |   1          |   2          |
| Cruzador (3)           |   1          |   2          |
| Destróier (2)          |   2          |   2          |
| Submarino (1)          |   4          |   6          |
						   
# Organização:

Tudo fica dentro da pasta batalhanaval/:

src/Principal.java: inicia o programa abrindo o menu.
src/batalhaNaval.java: concentra o resto (menu, tabuleiro, sorteio, tiros, imagens e fim de jogo).
img/: imagens dos navios, efeitos e fundos.

As principais partes do código são posicionarNavios() (sorteio), iniciarTabuleiro() (tela e cliques) e atualizarBotao(), que recorta a imagem do navio para cada casa mostrar só o seu pedaço.
