package ast;

import types.*;

public class AstStmtDecVar extends AstStmt
{
	public AstDecVar var;

	public AstStmtDecVar(AstDecVar var)
	{
		serialNumber = AstNodeSerialNumber.getFresh();
		this.var = var;
	}


	public Type semantMe()
	{
		return var.semantMe();
	}
}
