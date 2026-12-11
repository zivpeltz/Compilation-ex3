package ast;

import types.*;

public class AstExpString extends AstExp
{
	public String value;

	public AstExpString(String value)
	{
		serialNumber = AstNodeSerialNumber.getFresh();
		this.value = value;
	}


	public Type semantMe()
	{
		return this.type = TypeString.getInstance();
	}
}
