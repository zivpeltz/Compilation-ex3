package ast;

import types.*;
import symboltable.*;

public class AstStmtReturn extends AstStmt
{
	public AstExp exp;

	public AstStmtReturn(AstExp exp)
	{
		serialNumber = AstNodeSerialNumber.getFresh();
		this.exp = exp;
	}


	public Type semantMe()
	{
		Type expected = SymbolTable.getInstance().currentFunction.returnType;
		boolean isVoid = (expected == TypeVoid.getInstance());

		if (exp == null)
		{
			if (!isVoid) throw error();
		}
		else
		{
			if (isVoid) throw error();
			if (!Type.canAssign(expected, exp.semantMe())) throw error();
		}
		return null;
	}
}
