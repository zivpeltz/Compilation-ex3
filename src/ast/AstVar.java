package ast;

import types.*;

public abstract class AstVar extends AstNode
{
	public Type type;

	public abstract Type semantMe();
}
