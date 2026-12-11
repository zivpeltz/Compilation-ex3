package ast;

import types.*;
import symboltable.*;

public class AstExpCall extends AstExp
{
	public AstVar receiver;
	public String funcName;
	public AstExpList args;

	public AstExpCall(AstVar receiver, String funcName, AstExpList args)
	{
		serialNumber = AstNodeSerialNumber.getFresh();
		this.receiver = receiver;
		this.funcName = funcName;
		this.args = args;
	}


	public Type semantMe()
	{
		TypeFunction f;

		if (receiver == null)
		{
			f = SymbolTable.getInstance().findFunction(funcName);
		}
		else
		{
			Type t = receiver.semantMe();
			if (!t.isClass()) throw error();
			Type m = ((TypeClass) t).findMember(funcName);
			f = (m instanceof TypeFunction) ? (TypeFunction) m : null;
		}
		if (f == null) throw error();

		TypeList p = f.params;
		AstExpList a = args;
		for (; p != null && a != null; p = p.tail, a = a.tail)
		{
			if (!Type.canAssign(p.head, a.head.semantMe())) throw error();
		}
		if (p != null || a != null) throw error();

		return this.type = f.returnType;
	}
}
