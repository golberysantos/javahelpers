package br.com.judgebeecrowd;

import java.util.Scanner;

public class ValidacaoException {

	static class Conta {
        private int saldo;

        Conta(int saldoInicial) {
            this.saldo = saldoInicial;
        }

        void depositar(int valor) {
            validarValor(valor);
            saldo += valor;
        }

        void sacar(int valor) {
            validarValor(valor);
            if (valor > saldo) {
                throw new IllegalArgumentException("Erro: saldo insuficiente");
            }
            saldo -= valor;
        }

        int getSaldo() {
            return saldo;
        }

        private void validarValor(int valor) {
            if (valor <= 0) {
                throw new IllegalArgumentException("Erro: valor invalido");
            }
        }
    }

    public static void main(String[] args) {
        String entrada = new Scanner(System.in).useDelimiter("\\A").next();

        String[] partes = entrada.trim().split("(<br\\s*/?>|\\s)+");
        String operacao = partes[0];
        Conta conta = new Conta(Integer.parseInt(partes[1]));
        int valor = Integer.parseInt(partes[2]);

        try {
            if (operacao.equals("DEPOSITO")) {
                conta.depositar(valor);
            } else if (operacao.equals("SAQUE")) {
                conta.sacar(valor);
            } else {
                System.out.println("Erro: operacao invalida");
                return;
            }
            System.out.println("Saldo final: " + conta.getSaldo());
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }
    }
}
/*
 * 
 * Desafio
 * 
 * No banco ByteBank, uma nova etapa do treinamento de desenvolvedores simula o
 * processamento de operacoes em contas digitais. A equipe quer avaliar se os
 * candidatos entendem como modelar comportamentos simples de objetos e como
 * tratar situacoes invalidas, como se fossem excecoes de negocio. Para isso,
 * cada teste descreve uma conta com saldo inicial e uma tentativa de operacao.
 * 
 * Implemente um programa que leia uma unica operacao bancaria e informe o
 * resultado final. Existem dois tipos de operacao: DEPOSITO e SAQUE. Se a
 * operacao for DEPOSITO, o valor deve ser somado ao saldo. Se for SAQUE, o
 * valor deve ser subtraido apenas se houver saldo suficiente. Considere como
 * erro qualquer valor menor ou igual a zero. Tambem e erro informar um tipo de
 * operacao diferente dos dois permitidos. Nesses casos, em vez de atualizar a
 * conta, o programa deve retornar uma mensagem de falha. O objetivo e
 * representar a ideia de uma classe Conta com metodos de deposito e saque, alem
 * de validacoes equivalentes ao lancamento de excecoes, embora a solucao final
 * deva apenas imprimir a resposta pedida. Entrada
 * 
 * A entrada contem tres linhas. A primeira linha possui uma string com o tipo
 * da operacao: DEPOSITO ou SAQUE. A segunda linha contem uma string
 * representando um numero inteiro com o saldo inicial da conta. A terceira
 * linha contem uma string representando um numero inteiro com o valor da
 * operacao. Saída
 * 
 * Se a operacao for valida, imprima Saldo final: X, em que X e o saldo apos o
 * processamento. Se o tipo for invalido, imprima Erro: operacao invalida. Se o
 * valor for menor ou igual a zero, imprima Erro: valor invalido. Se um saque
 * exceder o saldo, imprima Erro: saldo insuficiente. Exemplos
 * 
 * A tabela abaixo apresenta exemplos de entrada e saída: Entrada Saída DEPOSITO
 * 100 50 Saldo final: 150 SAQUE 80 30 Saldo final: 50 SAQUE 20 40 Erro: saldo
 * insuficiente PIX 100 10 Erro: operacao invalida
 */