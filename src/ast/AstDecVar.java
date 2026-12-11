package ast;

import types.*;
import symboltable.*;

public class AstDecVar extends AstDec
{
	public AstType type;
	public String name;
	public AstExp initialValue;

	public VarKind kind;
	public int index;

	public AstDecVar(AstType type, String name, AstExp initialValue)
	{
		serialNumber = AstNodeSerialNumber.getFresh();
		this.type = type;
		this.name = name;
		this.initialValue = initialValue;
	}


	public Type semantMe()
	{
		SymbolTable st = SymbolTable.getInstance();

		Type t = declaredType();
		if (st.existsInCurrentScope(name)) throw error();
		checkInitialValue(t);

		SymbolTableEntry e = st.enter(name, t);
		kind = e.kind;
		index = e.varIndex;
		return null;
	}

	private Type declaredType()
	{
		Type t = type.semantMe();
		if (t == TypeVoid.getInstance()) throw error();
		return t;
	}

	private void checkInitialValue(Type t)
	{
		if (initialValue == null) return;
		if (!Type.canAssign(t, initialValue.semantMe())) throw error();
	}


	public void semantMeAsField(TypeClass cls)
	{
		Type t = declaredType();
		if (cls.findMember(name) != null) throw error();
		checkInitialValue(t);

		cls.addMember(name, t);
		SymbolTable.getInstance().enter(name, t);
		kind = VarKind.FIELD;
	}
}
