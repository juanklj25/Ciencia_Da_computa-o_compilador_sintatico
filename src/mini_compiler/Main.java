package mini_compiler;

import exceptions.SyntacticException;
import lexical.Scanner;
import lexical.Token;
import syntactic.Parser;

public class Main {
	
	public static void main(String[] args) {
		Scanner sc = new Scanner("programa_checkpoint2.mc");
		try {
			Parser parser = new Parser(sc);
			parser.PROGRAMA();
			System.out.println("Compilation successful");
		} catch (SyntacticException e) {
			System.out.println("Syntactic error: " + e.getMessage());
		} catch (Exception e) {
			System.out.println(e.getMessage());
		}
	}

}
