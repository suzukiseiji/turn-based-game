# Simple Turn-Based Game (Spring Boot)

Este é um projeto de aprendizado para criar um jogo de turnos simples usando Java e Spring Boot. O objetivo é construir uma aplicação com uma arquitetura limpa e escalável.

## Contexto para o Gemini (Assistente de IA)

- **Framework:** Java 17, Spring Boot 3.x, Maven.
- **Arquitetura:** Arquitetura em Camadas (Clean Architecture).
  - `domain`: Entidades puras, sem dependências de framework. É o coração da lógica de negócio.
  - `application`: Services que orquestram a lógica de negócio, usando as entidades do domínio.
  - `web`: Controllers REST e DTOs para interação com o mundo exterior. Camada de tradução entre HTTP e a aplicação.
- **Preferências do Usuário:**
  - Utilizar `Records` do Java para DTOs (são imutáveis e expressivos).
  - Utilizar `Enums` para conjuntos de valores fixos (quando aplicável).
  - Foco em explicações e aprendizado contínuo.
- **Lógica de Jogo Implementada:**
  - Personagens (`Character`) com HP, Poder de Ataque e Chance de Acerto (`hitChance`).
  - O método `attack` no domínio retorna `true` para acerto e `false` para erro.
  - O `GameService` interpreta o resultado do ataque e gera um log de batalha detalhado.

---

## Visão Geral da Arquitetura

O projeto está dividido nas seguintes camadas:

- `com.example.turnbasedgame.domain`: Contém as entidades e regras de negócio principais. Ex: `Character` (com atributos como `hp`, `attackPower`, `hitChance`).
- `com.example.turnbasedgame.application`: Contém os serviços que executam as tarefas da aplicação. Ex: `GameService` (gerencia o estado do jogo, personagens e a lógica dos turnos).
- `com.example.turnbasedgame.web`: Contém os Controllers da API REST e os DTOs (Data Transfer Objects). Ex: `GameController`, `GameStatusDTO`, `AttackResultDTO`.

## Como Executar o Projeto

1.  Certifique-se de ter o Java 17 (ou superior) e o Maven instalados.
2.  Navegue até a raiz do projeto no terminal.
3.  Execute o comando:
    ```bash
    mvn spring-boot:run
    ```
4.  A aplicação estará rodando em `http://localhost:8080`.

## Endpoints da API

A API pode ser acessada pelo base path `/api/game`.

### 1. Iniciar um Novo Jogo

Inicia ou reinicia o estado do jogo. O Herói é criado com 90% de chance de acerto e o Goblin com 75%.

- **URL:** `/api/game/start`
- **Método:** `POST`
- **Exemplo de Resposta (Sucesso):**
  ```
  Novo jogo iniciado! Herói vs Goblin.
  ```

### 2. Atacar

Executa um turno de combate. O jogador ataca o inimigo, e o inimigo contra-ataca se ainda estiver vivo. Os ataques podem errar.

- **URL:** `/api/game/attack`
- **Método:** `POST`
- **Exemplo de Resposta (com acertos):**
  ```json
  {
    "playerHp": 90,
    "enemyHp": 30,
    "turnLog": [
      "Herói ataca Goblin causando 20 de dano.",
      "Goblin agora tem 30 de HP.",
      "Goblin contra-ataca Herói causando 10 de dano.",
      "Herói agora tem 90 de HP."
    ],
    "gameOver": false
  }
  ```
- **Exemplo de Resposta (com erros):**
  ```json
  {
    "playerHp": 100,
    "enemyHp": 50,
    "turnLog": [
      "Herói ataca Goblin, mas erra!",
      "Goblin tenta contra-atacar, mas erra!"
    ],
    "gameOver": false
  }
  ```

### 3. Verificar Status

Retorna o HP atual do jogador e do inimigo.

- **URL:** `/api/game/status`
- **Método:** `GET`
- **Exemplo de Resposta (JSON):**
  ```json
  {
    "playerHp": 90,
    "enemyHp": 30,
    "message": "O jogo está em andamento."
  }
  ```