package ast;

import types.*;

public class AstExpNew extends AstExp
{
	public AstType allocType;
	public AstExp size;

	public AstExpNew(AstType allocType, AstExp size)
	{
		serialNumber = AstNodeSerialNumber.getFresh();
		this.allocType = allocType;
		this.size = size;
	}


	public Type semantMe()
	{
		Type t = allocType.semantMe();

		if (size == null)
		{
			if (!t.isClass()) throw error();
			return this.type = t;
		}

		if (t == TypeVoid.getInstance()) throw error();
		if (size.semantMe() != TypeInt.getInstance()) throw error();
		if (size instanceof AstExpInt && ((AstExpInt) size).value <= 0) throw error();

		return this.type = new TypeArrayAllocation(t);
	}
}
