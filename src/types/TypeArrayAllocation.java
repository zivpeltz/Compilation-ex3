package types;

public class TypeArrayAllocation extends Type
{
	public Type elementType;

	public TypeArrayAllocation(Type elementType)
	{
		this.name = "new " + elementType.name + "[]";
		this.elementType = elementType;
	}
}
