package com.example.turnbasedgame;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Esta é a classe principal da nossa aplicação.
 * A anotação @SpringBootApplication é uma anotação de conveniência que adiciona:
 * - @Configuration: Marca a classe como uma fonte de definições de beans para o contexto da aplicação.
 * - @EnableAutoConfiguration: Diz ao Spring Boot para começar a adicionar beans com base nas configurações do classpath, outros beans e várias propriedades.
 * - @ComponentScan: Diz ao Spring para procurar por outros componentes, configurações e serviços no pacote 'com.example.turnbasedgame', permitindo que ele encontre os controllers e serviços.
 */
@SpringBootApplication
public class TurnBasedGameApplication {

    /**
     * O método main usa o SpringApplication.run() para lançar a aplicação.
     * @param args Argumentos de linha de comando (não usaremos por enquanto).
     */
    public static void main(String[] args) {
        SpringApplication.run(TurnBasedGameApplication.class, args);
    }

}
