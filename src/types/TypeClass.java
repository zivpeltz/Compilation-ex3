package types;

public class TypeClass extends Type
{
	/*********************************************************************/
	/* If this class does not extend a father class this should be null  */
	/*********************************************************************/
	public TypeClass father;

	public TypeClassVarDecList dataMembers;

	public TypeClass(TypeClass father, String name)
	{
		this.name = name;
		this.father = father;
		this.dataMembers = null;
	}

	@Override
	public boolean isClass() { return true; }

	public void addMember(String memberName, Type t)
	{
		TypeClassVarDecList node =
			new TypeClassVarDecList(new TypeClassVarDec(t, memberName), null);
		if (dataMembers == null) { dataMembers = node; return; }
		TypeClassVarDecList it = dataMembers;
		while (it.tail != null) it = it.tail;
		it.tail = node;
	}

	public Type findOwnMember(String memberName)
	{
		for (TypeClassVarDecList it = dataMembers; it != null; it = it.tail)
		{
			if (it.head.name.equals(memberName)) return it.head.t;
		}
		return null;
	}

	public Type findMember(String memberName)
	{
		for (TypeClass c = this; c != null; c = c.father)
		{
			Type t = c.findOwnMember(memberName);
			if (t != null) return t;
		}
		return null;
	}

	public boolean isSubclassOf(TypeClass other)
	{
		for (TypeClass c = this; c != null; c = c.father)
		{
			if (c == other) return true;
		}
		return false;
	}
}
