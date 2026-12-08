package br.com.judgebeecrowd;

import java.util.Scanner;

public class StringsECondicionais {

	public static void main(String[] args) {
		Scanner scanner = new Scanner(System.in);

		String operacao = scanner.nextLine();

		// A validacao deve ser exata, respeitando maiusculas e minusculas.
		// Compare a entrada com os tres codigos permitidos.
		boolean operacaoValida = operacao.equals("DEPOSITO") || operacao.equals("SAQUE")
				|| operacao.equals("TRANSFERENCIA");

		// TODO: atualize a variavel operacaoValida para true se a operacao for
		// DEPOSITO, SAQUE ou TRANSFERENCIA.

		System.out.println(operacaoValida ? "VALID" : "INVALID");
		

		scanner.close();

	}

}
