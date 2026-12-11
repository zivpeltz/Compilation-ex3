package ast;

import types.*;
import symboltable.*;

public class AstDecFunc extends AstDec
{
	public AstType returnType;
	public String name;
	public AstParamList params;
	public AstStmtList body;

	public int numLocals;

	public AstDecFunc(AstType returnType, String name, AstParamList params, AstStmtList body)
	{
		serialNumber = AstNodeSerialNumber.getFresh();
		this.returnType = returnType;
		this.name = name;
		this.params = params;
		this.body = body;
	}


	public Type semantMe()
	{
		SymbolTable st = SymbolTable.getInstance();

		TypeFunction f = semantSignature();
		if (st.existsInCurrentScope(name)) throw error();

		st.enter(name, f);
		semantBody(f);
		return null;
	}

	private TypeFunction semantSignature()
	{
		Type ret = returnType.semantMe();

		TypeList first = null, last = null;
		for (AstParamList p = params; p != null; p = p.tail)
		{
			Type t = p.type.semantMe();
			if (t == TypeVoid.getInstance()) throw p.error();
			TypeList node = new TypeList(t, null);
			if (first == null) first = node; else last.tail = node;
			last = node;
		}
		return new TypeFunction(ret, name, first);
	}

	private void semantBody(TypeFunction f)
	{
		SymbolTable st = SymbolTable.getInstance();
		st.beginFunctionScope(f);

		TypeList t = f.params;
		for (AstParamList p = params; p != null; p = p.tail, t = t.tail)
		{
			if (st.existsInCurrentScope(p.name)) throw p.error();
			st.enterParam(p.name, t.head);
		}
		body.semantMe();

		numLocals = st.getLocalCount();
		st.endFunctionScope();
	}


	public void semantMeAsMethod(TypeClass cls)
	{
		TypeFunction f = semantSignature();

		if (cls.findOwnMember(name) != null) throw error();

		Type inherited = (cls.father == null) ? null : cls.father.findMember(name);
		if (inherited != null)
		{
			if (!(inherited instanceof TypeFunction)) throw error();
			if (!sameSignature(f, (TypeFunction) inherited)) throw error();
		}

		cls.addMember(name, f);
		SymbolTable.getInstance().enter(name, f);
		semantBody(f);
	}

	private static boolean sameSignature(TypeFunction a, TypeFunction b)
	{
		if (a.returnType != b.returnType) return false;
		TypeList x = a.params, y = b.params;
		for (; x != null && y != null; x = x.tail, y = y.tail)
		{
			if (x.head != y.head) return false;
		}
		return x == null && y == null;
	}
}
