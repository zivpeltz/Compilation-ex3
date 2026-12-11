package ast;

import types.*;

public class AstStmtCall extends AstStmt
{
	public AstExpCall call;

	public AstStmtCall(AstExpCall call)
	{
		serialNumber = AstNodeSerialNumber.getFresh();
		this.call = call;
	}


	public Type semantMe()
	{
		call.semantMe();
		return null;
	}
}
