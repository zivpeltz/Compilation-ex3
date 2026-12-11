package types;

public abstract class Type
{
	/******************************/
	/*  Every type has a name ... */
	/******************************/
	public String name;

	public boolean isClass() { return false; }
	public boolean isArray() { return false; }

	public static boolean canAssign(Type target, Type source)
	{
		if (target == null || source == null) return false;

		if (source instanceof TypeArrayAllocation)
		{
			return target.isArray() &&
				((TypeArray) target).elementType == ((TypeArrayAllocation) source).elementType;
		}

		if (source == TypeNil.getInstance())
		{
			return target.isClass() || target.isArray();
		}

		if (target.isClass() && source.isClass())
		{
			return ((TypeClass) source).isSubclassOf((TypeClass) target);
		}

		return target == source && target != TypeVoid.getInstance();
	}

	public static boolean canCompare(Type a, Type b)
	{
		if (a == null || b == null) return false;

		Type nil = TypeNil.getInstance();
		if (a == nil && b == nil) return true;
		if (a == nil) return b.isClass() || b.isArray();
		if (b == nil) return a.isClass() || a.isArray();

		if (a.isClass() && b.isClass())
		{
			return ((TypeClass) a).isSubclassOf((TypeClass) b) ||
			       ((TypeClass) b).isSubclassOf((TypeClass) a);
		}

		return a == b && a != TypeVoid.getInstance();
	}
}
