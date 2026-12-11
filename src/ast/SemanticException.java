package ast;

public class SemanticException extends RuntimeException
{
	public final int line;

	public SemanticException(int line)
	{
		super("SEMANTIC_ERROR:" + line);
		this.line = line;
	}
}
