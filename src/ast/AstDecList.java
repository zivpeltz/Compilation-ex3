package ast;

import types.*;

public class AstDecList extends AstNode
{
	public AstDec head;
	public AstDecList tail;

	public AstDecList(AstDec head, AstDecList tail)
	{
		serialNumber = AstNodeSerialNumber.getFresh();
		this.head = head;
		this.tail = tail;
	}

	public Type semantMe()
	{
		for (AstDecList it = this; it != null; it = it.tail)
		{
			it.head.semantMe();
		}
		return null;
	}
}
