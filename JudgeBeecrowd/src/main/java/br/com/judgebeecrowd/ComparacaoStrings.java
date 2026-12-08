package br.com.judgebeecrowd;

import java.util.Scanner;

public class ComparacaoStrings {

	public static void main(String[] args) {

		Scanner scanner = new Scanner(System.in);

		String codigoInformado = scanner.nextLine();
		String codigoEsperado = scanner.nextLine();

		// Compare os dois textos exatamente como foram lidos.
		if (codigoInformado.equals(codigoEsperado)) {
			System.out.println("ACESSO LIBERADO");
		} else {
			System.out.println("ACESSO NEGADO");
		}

		scanner.close();
	}

}


