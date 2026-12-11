package ast;

import types.*;
import symboltable.*;

public class AstDecClass extends AstDec
{
	public String name;
	public String fatherName;
	public AstDecList members;

	public AstDecClass(String name, String fatherName, AstDecList members)
	{
		serialNumber = AstNodeSerialNumber.getFresh();
		this.name = name;
		this.fatherName = fatherName;
		this.members = members;
	}


	public Type semantMe()
	{
		SymbolTable st = SymbolTable.getInstance();

		TypeClass father = null;
		if (fatherName != null)
		{
			Type t = st.findType(fatherName);
			if (t == null || !t.isClass()) throw error();
			father = (TypeClass) t;
		}

		if (st.existsInCurrentScope(name)) throw error();

		TypeClass cls = new TypeClass(father, name);
		st.enterType(name, cls);

		st.beginClassScope(cls);
		for (AstDecList it = members; it != null; it = it.tail)
		{
			if (it.head instanceof AstDecVar)
				((AstDecVar) it.head).semantMeAsField(cls);
			else
				((AstDecFunc) it.head).semantMeAsMethod(cls);
		}
		st.endClassScope();

		return null;
	}
}
