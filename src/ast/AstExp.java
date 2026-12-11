package ast;

import types.*;

public abstract class AstExp extends AstNode
{
	public Type type;

	public abstract Type semantMe();
}
