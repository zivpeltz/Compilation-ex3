package ast;

import types.*;
import symboltable.*;

public class AstType extends AstNode
{
	public String name;

	public AstType(String name)
	{
		serialNumber = AstNodeSerialNumber.getFresh();
		this.name = name;
	}


	public Type semantMe()
	{
		Type t = SymbolTable.getInstance().findType(name);
		if (t == null) throw error();
		return t;
	}
}
