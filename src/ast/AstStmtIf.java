package ast;

import types.*;
import symboltable.*;

public class AstStmtIf extends AstStmt
{
	public AstExp cond;
	public AstStmtList body;
	public AstStmtList elseBody;

	public AstStmtIf(AstExp cond, AstStmtList body, AstStmtList elseBody)
	{
		serialNumber = AstNodeSerialNumber.getFresh();
		this.cond = cond;
		this.body = body;
		this.elseBody = elseBody;
	}


	public Type semantMe()
	{
		if (cond.semantMe() != TypeInt.getInstance()) throw error();

		SymbolTable st = SymbolTable.getInstance();
		st.beginScope();
		body.semantMe();
		st.endScope();

		if (elseBody != null)
		{
			st.beginScope();
			elseBody.semantMe();
			st.endScope();
		}
		return null;
	}
}
