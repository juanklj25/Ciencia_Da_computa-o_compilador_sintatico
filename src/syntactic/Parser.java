package syntactic;

import exceptions.SyntacticException;
import lexical.Scanner;
import lexical.Token;
import util.TokenType;

public class Parser {

	private Scanner scanner;
	private Token token;

	public Parser(Scanner scanner) throws Exception {
		this.scanner = scanner;
		token = this.scanner.nextToken();
	}
	public void atual(TokenType expectedType) throws Exception{
		if(token.getType()== expectedType){
			token = scanner.nextToken();
		}else{
			throw new SyntacticException("esperando "+expectedType+" encontrado "+token.getType()+token.getText());
		}
	}

	public void PROGRAMA() throws Exception{
		atual(TokenType.MAIN);
		atual(TokenType.LEFT_KEY);
		VAR();
		PROXIMOS_TUDO();
		atual(TokenType.RIGHT_KEY);
		if(token != null){
			throw new SyntacticException("Erro no token"+ token.getType()+token.getText());
		}
	}

	private void PROXIMOS_TUDO() throws Exception {
		while(TokenType.PRINT ==token.getType()
				||TokenType.IF ==token.getType()
				||TokenType.IDENTIFIER ==token.getType()
				||TokenType.INPUT ==token.getType()){
			PROXIMO();
		};
	}

	private void PROXIMO() throws Exception {
		if(token.getType() == TokenType.PRINT){
			atual(TokenType.PRINT);
			atual(TokenType.LEFT_PAR);
			if (token.getType() == TokenType.IDENTIFIER || token.getType() == TokenType.STRING_LITERAL) {
				token = scanner.nextToken();
			} else {
				throw new SyntacticException("Esperando um indetificador ou um Strig" + token.getType());
			}
			atual(TokenType.RIGHT_PAR);
			atual(TokenType.SEMICOLON);
		} else if (token.getType() == TokenType.IDENTIFIER) {
			atual(TokenType.IDENTIFIER);
			atual(TokenType.ASSIGNMENT);
			expressao_A();
			atual(TokenType.SEMICOLON);
		} else if (token.getType() == TokenType.IF){
			atual(TokenType.IF);
			ESPRESSAO_R();
			atual(TokenType.THEN);
			atual(TokenType.LEFT_KEY);
			PROXIMOS_TUDO();
			atual(TokenType.RIGHT_KEY);
		}else if (token.getType() == TokenType.INPUT){
			atual(TokenType.INPUT);
			atual(TokenType.LEFT_PAR);
			atual(TokenType.IDENTIFIER);
			atual(TokenType.RIGHT_PAR);
			atual(TokenType.SEMICOLON);
		}
	}

	private void expressao_A() throws Exception {
		A();
		while (token.getType() == TokenType.MATH_OPERATOR) {
			if (!token.getText().equals("*") && !token.getText().equals("/")) {
				token = scanner.nextToken();
				A();
			} else {
				break;
			}
		}
	}

	private void A() throws Exception {
		fator_A();
		while (token.getType() == TokenType.MATH_OPERATOR) {
			if (token.getText().equals("*") || token.getText().equals("/")) {
				token = scanner.nextToken();
				fator_A();
			} else {
				break;
			}
		}
	}

	private void fator_A() throws Exception {
		if (token.getType() == TokenType.IDENTIFIER || token.getType() == TokenType.NUMBER) {
			token = scanner.nextToken();
		} else if (token.getType() == TokenType.LEFT_PAR) {
			atual(TokenType.LEFT_PAR);
			expressao_A();
			atual(TokenType.RIGHT_PAR);
		} else {
			throw new SyntacticException("Esperando ID, numero ou '(', encontrado " + token.getType() + " (" + token.getText() + ")");
		}
	}

	private void ESPRESSAO_R() throws Exception {
		R();
		while(token.getType() == TokenType.LOGIC_E ||token.getType() == TokenType.LOGIC_OU ){
			token = scanner.nextToken();
			R();
		}
	}
	private void R() throws Exception {
		if (token.getType() == TokenType.LEFT_PAR){
			atual(TokenType.LEFT_PAR);
			ESPRESSAO_R();
			atual(TokenType.RIGHT_PAR);
		}else{
			expressao_A();
			if (token.getType() == TokenType.REL_OPERATOR){
				token =scanner.nextToken();
				expressao_A();
			}
		}
	}

	private void VAR() throws Exception {
		if (token.getType() ==TokenType.VAR){
			atual(TokenType.VAR);
			atual(TokenType.LEFT_KEY);
			todo_texto();
			atual(TokenType.RIGHT_KEY);
		}
	}

	private void todo_texto() throws Exception {
		while(TokenType.IDENTIFIER == token.getType()){
			texto();
			atual(TokenType.SEMICOLON);
		}
	}

	private void texto() throws Exception {
		atual(TokenType.IDENTIFIER);
		atual(TokenType.TWOPOINT);
		atual(TokenType.INT);
	}

}
