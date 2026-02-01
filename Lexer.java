import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class Lexer {

    private String input;
    private int pos = 0;
    private int line = 1;
    private int column = 1;

    private SymbolTable symbolTable;

    private static final Set<String> KEYWORDS = Set.of(
        "public", "class", "private", "static", "final",
        "void", "int", "double", "if", "else", "return",
        "new", "String"
    );

    public Lexer(String input, SymbolTable symbolTable) {
        this.input = input;
        this.symbolTable = symbolTable;
    }

    public List<Token> tokenize() {
        List<Token> tokens = new ArrayList<>();

        while (pos < input.length()) {
            char c = input.charAt(pos);

            // espacios
            if (c == ' ' || c == '\t') {
                advance();
                continue;
            }

            // nueva línea
            if (c == '\n') {
                line++;
                column = 1;
                pos++;
                continue;
            }

            // comentarios
            if (c == '/' && peek() == '/') {
                skipLineComment();
                continue;
            }

            if (c == '/' && peek() == '*') {
                skipBlockComment();
                continue;
            }

            // identificadores / keywords
            if (Character.isLetter(c) || c == '_') {
                tokens.add(readIdentifier());
                continue;
            }

            // números
            if (Character.isDigit(c)) {
                tokens.add(readNumber());
                continue;
            }

            // cadenas
            if (c == '"') {
                tokens.add(readString());
                continue;
            }

            // operadores / separadores
            tokens.add(readSymbol());
        }

        return tokens;
    }

    // ================= AUX =================

    private void advance() {
        pos++;
        column++;
    }

    private char peek() {
        if (pos + 1 >= input.length()) return '\0';
        return input.charAt(pos + 1);
    }

    // ================= READERS =================

    private Token readIdentifier() {
        int startCol = column;
        StringBuilder sb = new StringBuilder();

        while (pos < input.length()) {
            char c = input.charAt(pos);
            if (Character.isLetterOrDigit(c) || c == '_') {
                sb.append(c);
                advance();
            } else {
                break;
            }
        }

        String lexeme = sb.toString();
        TokenType type = KEYWORDS.contains(lexeme)
                ? TokenType.KEYWORD
                : TokenType.IDENTIFIER;

        if (type == TokenType.IDENTIFIER) {
            symbolTable.add(lexeme, line);
        }

        return new Token(type, lexeme, line, startCol);
    }

    private Token readNumber() {
        int startCol = column;
        StringBuilder sb = new StringBuilder();
        boolean dotSeen = false;

        while (pos < input.length()) {
            char c = input.charAt(pos);
            if (Character.isDigit(c)) {
                sb.append(c);
            } else if (c == '.' && !dotSeen) {
                sb.append(c);
                dotSeen = true;
            } else {
                break;
            }
            advance();
        }

        return new Token(TokenType.NUMBER, sb.toString(), line, startCol);
    }

    private Token readString() {
        int startCol = column;
        StringBuilder sb = new StringBuilder();
        advance(); // consume "

        while (pos < input.length() && input.charAt(pos) != '"') {
            sb.append(input.charAt(pos));
            advance();
        }

        if (pos < input.length()) {
            advance(); // closing "
        }

        return new Token(TokenType.STRING, sb.toString(), line, startCol);
    }

    private Token readSymbol() {
        int startCol = column;
        char c = input.charAt(pos);
        advance();
        return new Token(TokenType.OPERATOR, String.valueOf(c), line, startCol);
    }

    // ================= COMMENTS =================

    private void skipLineComment() {
        while (pos < input.length() && input.charAt(pos) != '\n') {
            pos++;
        }
    }

    private void skipBlockComment() {
        pos += 2;
        while (pos < input.length() && !(input.charAt(pos) == '*' && peek() == '/')) {
            if (input.charAt(pos) == '\n') {
                line++;
                column = 1;
            }
            pos++;
        }
        pos += 2;
    }
}
