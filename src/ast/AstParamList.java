package ast;

public class AstParamList extends AstNode
{
	public AstType type;
	public String name;
	public AstParamList tail;

	public AstParamList(AstType type, String name, AstParamList tail)
	{
		serialNumber = AstNodeSerialNumber.getFresh();
		this.type = type;
		this.name = name;
		this.tail = tail;
	}
}
