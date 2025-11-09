package lexical;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.HashMap;

import util.TokenType;

public class Scanner {
	private char[] sourceCode;
	private int pos;
	private HashMap<String, TokenType> keywords;

	public Scanner(String filename) {
		try {
			String content = new String(Files.readAllBytes(Paths.get(filename)), StandardCharsets.UTF_8);
			sourceCode = content.toCharArray();
			pos = 0;
			initKeywords();
		} catch (IOException e) {
			e.printStackTrace();
		}
	}
	private void initKeywords() {
		keywords = new HashMap<>();
		keywords.put("main", TokenType.MAIN);
		keywords.put("var", TokenType.VAR);
		keywords.put("int", TokenType.INT);
		keywords.put("if", TokenType.IF);
		keywords.put("then", TokenType.THEN);
		keywords.put("input", TokenType.INPUT);
		keywords.put("print", TokenType.PRINT);
		keywords.put("E", TokenType.LOGIC_E);
		keywords.put("OU", TokenType.LOGIC_OU);
	}

	public Token nextToken() throws Exception {
		char currentChar;
		String content = "";

		if (isEoF()) {
			return null;
		}

		while (true) {
			if (isEoF()) {
				return null;
			}
			currentChar = nextChar();

			if (isSpace(currentChar)) {
				continue;
			}

			if (currentChar == '#') {
				while (!isEoF() && nextChar() != '\n');
				continue;
			}

			if (currentChar == '"') {
				content = "";
				while (!isEoF() && (currentChar = nextChar()) != '"') {
					content += currentChar;
				}
				return new Token(TokenType.STRING_LITERAL, content);
			}
			if (isLetter(currentChar)) {
				content = "" + currentChar;
				while (!isEoF() && (isLetter(proximo()) || isDigit(proximo()))) {
					content += nextChar();
				}
				if (keywords.containsKey(content)) {
					return new Token(keywords.get(content), content);
				}
				return new Token(TokenType.IDENTIFIER, content);
			}

			if (isDigit(currentChar)) {
				content = "" + currentChar;
				while (!isEoF() && isDigit(proximo())) {
					content += nextChar();
				}
				return new Token(TokenType.NUMBER, content);
			}
			if (currentChar == '<') {
				content = "" + currentChar;
				if (proximo() == '-') {
					content += nextChar();
					return new Token(TokenType.ASSIGNMENT, content);
				} else if (proximo() == '=') {
					content += nextChar();
					return new Token(TokenType.REL_OPERATOR, content);
				}
			}
			if (currentChar == '!') {
				if (proximo() == '=') {
					content = "" + currentChar + nextChar();
					return new Token(TokenType.REL_OPERATOR, content);
				}
			}
			if (currentChar == '>') {
				return new Token(TokenType.REL_OPERATOR, ">");
			}
				switch (currentChar) {
					case '{':
						return new Token(TokenType.LEFT_KEY, "{");
					case '}':
						return new Token(TokenType.RIGHT_KEY, "}");
					case '(':
						return new Token(TokenType.LEFT_PAR, "(");
					case ')':
						return new Token(TokenType.RIGHT_PAR, ")");
					case ';':
						return new Token(TokenType.SEMICOLON, ";");
					case ':':
						return new Token(TokenType.TWOPOINT, ":");
					case '+':
						return new Token(TokenType.MATH_OPERATOR,"+");
					case '-':
						return new Token(TokenType.MATH_OPERATOR,"-");
					case '*':
						return new Token(TokenType.MATH_OPERATOR,"*");
					case '/':
						return new Token(TokenType.MATH_OPERATOR, "/");
				}

			throw new Exception("Unrecognized symbol '" + currentChar + "'");
		}
	}

	private boolean isLetter(char c) {
		return (c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z');
	}

	private boolean isSpace(char c) {
		return (c == ' ' || c == '\n' || c == '\t' || c == '\r');
	}

	private boolean isDigit(char c) {
		return c >= '0' && c <= '9';
	}

	private char nextChar() {
		return sourceCode[pos++];
	}

	private char proximo() {
		return sourceCode[pos];
	}

	private boolean isEoF() {
		return pos >= sourceCode.length;
	}
}