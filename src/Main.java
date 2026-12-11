import java.io.*;

import java_cup.runtime.Symbol;
import ast.*;

public class Main
{
	static final boolean DEBUG = false;

	static public void main(String argv[])
	{
		Lexer l = null;
		String inputFileName = argv[0];
		String outputFileName = argv[1];
		String result;

		try
		{
			l = new Lexer(new FileReader(inputFileName));
			Parser p = new Parser(l);
			AstDecList ast = (AstDecList) p.parse().value;

			if (DEBUG)
			{
				ast.printMe();
				AstGraphviz.getInstance().finalizeFile();
			}

			ast.semantMe();

			result = "OK";
		}
		catch (SemanticException e)
		{
			result = "ERROR(" + e.line + ")";
		}
		catch (Throwable e)
		{
			String msg = e.getMessage();
			if (msg != null && msg.equals("LEXICAL_ERROR"))
			{
				result = "ERROR";
			}
			else if (msg != null && msg.startsWith("SYNTAX_ERROR:"))
			{
				result = "ERROR(" + msg.substring("SYNTAX_ERROR:".length()) + ")";
			}
			else
			{
				e.printStackTrace();
				result = "ERROR(" + (l != null ? l.getLine() : 0) + ")";
			}
		}

		try (PrintWriter fileWriter = new PrintWriter(outputFileName))
		{
			fileWriter.print(result);
		}
		catch (IOException e)
		{
			e.printStackTrace();
		}
	}
}
