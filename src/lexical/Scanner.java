package lexical;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;

import util.TokenType;

public class Scanner {
	private int state;
	private char[] sourceCode;
	private int pos;
	
	public Scanner(String filename) {
		try {
			String content = new String(Files.readAllBytes(Paths.get(filename)), StandardCharsets.UTF_8);
			sourceCode = content.toCharArray();
			pos = 0;
		} catch (IOException e) {
			e.printStackTrace();
		}
	}
	
	public Token nextToken() throws Exception {
		char currentChar;
		String content = "";
		state = 0;
		
		while (true) {
			if(isEoF()) {
				return null;
			}
			currentChar = nextChar();
			
			switch(state) {
			case 0:
				if(isLetter(currentChar)) {
					content+=currentChar;
					state = 1;
				} else if (isDigit(currentChar)) {
					content += currentChar;
					this.state = 2;
				} else if(isMathOperator(currentChar)) {
					content+=currentChar;
					return new Token(TokenType.MATH_OPERATOR, content);
				}else if(isSpace(currentChar)) {
					this.state = 0;
				} else if (istwopoint(currentChar)) {
					return new Token(TokenType.TWOPOINT,content);
				} else {
					throw new Exception("Unrecognized symbol \'" + currentChar + "\'");
				}
				break;
			case 1:
				if(isLetter(currentChar) || isDigit(currentChar)) {
					content+=currentChar;
					state = 1;
				} else {
					back();
					return new Token(TokenType.IDENTIFIER, content);
				}
				break;
			case 2:
				if(isDigit(currentChar)) {
					content += currentChar;
					this.state = 2;
				} else if(isLetter(currentChar)) {
					throw new Exception("Number Malformed: expected number received \'"+currentChar+"\'");
				} else {
					back();
					return new Token(TokenType.NUMBER, content);
				}
				break;
			}
		}
	}
	
	private boolean isLetter(char c) {
		return (c>='a' && c <= 'z') || (c>='A' && c <= 'Z');		
	}
	
	private boolean isSpace(char currentChar) {
		return (currentChar == ' ' || currentChar == '\n' || currentChar == '\t' || currentChar == '\r');
	}
	
	private boolean isDigit(char c) {
		return c >= '0' && c <= '9';
	}
	
	private boolean isMathOperator(char c) {
		return (c == '+' || c == '-' || c == '*' || c == '/');
	}
	
	private boolean isRelOperator(char c) {
		return c == '>' || c == '<' || c == '=' || c == '!';
	}

	private boolean istwopoint(char c){ return c == ':';}
	
	private char nextChar() {
		return sourceCode[pos++];
	}
	
	private void back() {
		pos--;
	}
	
	private boolean isEoF() {
		return pos >= sourceCode.length;
	}
	
}
