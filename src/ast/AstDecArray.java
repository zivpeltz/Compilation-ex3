package ast;

import types.*;
import symboltable.*;

public class AstDecArray extends AstDec
{
	public String name;
	public AstType elementType;

	public AstDecArray(String name, AstType elementType)
	{
		serialNumber = AstNodeSerialNumber.getFresh();
		this.name = name;
		this.elementType = elementType;
	}

	public Type semantMe()
	{
		SymbolTable st = SymbolTable.getInstance();

		Type elem = elementType.semantMe();
		if (elem == TypeVoid.getInstance()) throw error();
		if (st.existsInCurrentScope(name)) throw error();

		st.enterType(name, new TypeArray(name, elem));
		return null;
	}
}
