package symboltable;

import java.io.PrintWriter;
import types.*;

public class SymbolTable
{
	public static boolean DEBUG = false;

	private int hashArraySize = 13;
	private SymbolTableEntry[] table = new SymbolTableEntry[hashArraySize];
	private SymbolTableEntry top;
	private int topIndex = 0;

	private int depth = 0;
	private int classDepth = -1;
	public TypeClass currentClass = null;
	public TypeFunction currentFunction = null;
	private int paramCount = 0;
	private int localCount = 0;

	private int hash(String s)
	{
		if (s.charAt(0) == 'l') {return 1;}
		if (s.charAt(0) == 'm') {return 1;}
		if (s.charAt(0) == 'r') {return 3;}
		if (s.charAt(0) == 'i') {return 6;}
		if (s.charAt(0) == 'd') {return 6;}
		if (s.charAt(0) == 'k') {return 6;}
		if (s.charAt(0) == 'f') {return 6;}
		if (s.charAt(0) == 'S') {return 6;}
		return 12;
	}

	public SymbolTableEntry enter(String name, Type t)
	{
		return enter(name, t, false, false);
	}

	public SymbolTableEntry enterType(String name, Type t)
	{
		return enter(name, t, true, false);
	}

	public SymbolTableEntry enterParam(String name, Type t)
	{
		return enter(name, t, false, true);
	}

	private SymbolTableEntry enter(String name, Type t, boolean isTypeName, boolean isParam)
	{
		int hashValue = hash(name);
		SymbolTableEntry next = table[hashValue];
		SymbolTableEntry e = new SymbolTableEntry(name, t, hashValue, next, top, topIndex++);
		e.isTypeName = isTypeName;
		e.scopeDepth = depth;
		if (isParam)                                      e.kind = VarKind.PARAM;
		else if (depth == 0)                              e.kind = VarKind.GLOBAL;
		else if (currentClass != null && depth == classDepth) e.kind = VarKind.FIELD;
		else                                              e.kind = VarKind.LOCAL;

		if (isParam)
		{
			e.varIndex = ++paramCount;
		}
		if (e.kind == VarKind.LOCAL && !isTypeName && !(t instanceof TypeForScopeBoundaries))
		{
			e.varIndex = ++localCount;
		}
		top = e;
		table[hashValue] = e;
		printMe();
		return e;
	}

	public void beginScope()
	{
		enter("SCOPE-BOUNDARY", new TypeForScopeBoundaries("NONE"));
		depth++;
	}

	public void endScope()
	{
		while (!top.name.equals("SCOPE-BOUNDARY"))
		{
			pop();
		}
		pop();
		depth--;
		printMe();
	}

	private void pop()
	{
		table[top.index] = top.next;
		topIndex = topIndex - 1;
		top = top.prevtop;
	}

	public void beginClassScope(TypeClass c)
	{
		beginScope();
		currentClass = c;
		classDepth = depth;
	}

	public void endClassScope()
	{
		endScope();
		currentClass = null;
		classDepth = -1;
	}

	public void beginFunctionScope(TypeFunction f)
	{
		beginScope();
		currentFunction = f;
		paramCount = 0;
		localCount = 0;
	}

	public int getLocalCount()
	{
		return localCount;
	}

	public void endFunctionScope()
	{
		endScope();
		currentFunction = null;
	}

	public boolean existsInCurrentScope(String name)
	{
		for (SymbolTableEntry e = table[hash(name)]; e != null; e = e.next)
		{
			if (e.name.equals(name) && e.scopeDepth == depth) return true;
		}
		return false;
	}

	public SymbolTableEntry lookup(String name)
	{
		for (SymbolTableEntry e = table[hash(name)]; e != null; e = e.next)
		{
			if (!e.name.equals(name)) continue;

			if (currentClass != null && e.scopeDepth < classDepth)
			{
				SymbolTableEntry inherited = findInherited(name);
				if (inherited != null) return inherited;
			}
			return e;
		}
		return findInherited(name);
	}

	private SymbolTableEntry findInherited(String name)
	{
		if (currentClass == null || currentClass.father == null) return null;
		Type t = currentClass.father.findMember(name);
		return (t == null) ? null : new SymbolTableEntry(name, t);
	}

	public Type findType(String name)
	{
		SymbolTableEntry e = lookup(name);
		return (e != null && e.isTypeName) ? e.type : null;
	}

	public SymbolTableEntry findVariableEntry(String name)
	{
		SymbolTableEntry e = lookup(name);
		if (e == null || e.isTypeName || e.type instanceof TypeFunction) return null;
		return e;
	}

	public Type findVariable(String name)
	{
		SymbolTableEntry e = findVariableEntry(name);
		return (e == null) ? null : e.type;
	}

	public TypeFunction findFunction(String name)
	{
		SymbolTableEntry e = lookup(name);
		if (e == null || !(e.type instanceof TypeFunction)) return null;
		return (TypeFunction) e.type;
	}

	public Type find(String name)
	{
		SymbolTableEntry e = lookup(name);
		return (e == null) ? null : e.type;
	}

	public static int n=0;

	public void printMe()
	{
		if (!DEBUG) return;

		int i=0;
		int j=0;
		String dirname="./output/";
		String filename=String.format("SYMBOL_TABLE_%d_IN_GRAPHVIZ_DOT_FORMAT.txt",n++);

		try
		{
			PrintWriter fileWriter = new PrintWriter(dirname+filename);
			fileWriter.print("digraph structs {\n");
			fileWriter.print("rankdir = LR\n");
			fileWriter.print("node [shape=record];\n");
			fileWriter.print("hashTable [label=\"");
			for (i=0;i<hashArraySize-1;i++) { fileWriter.format("<f%d>\n%d\n|",i,i); }
			fileWriter.format("<f%d>\n%d\n\"];\n",hashArraySize-1,hashArraySize-1);
			for (i=0;i<hashArraySize;i++)
			{
				if (table[i] != null)
				{
					fileWriter.format("hashTable:f%d -> node_%d_0:f0;\n",i,i);
				}
				j=0;
				for (SymbolTableEntry it = table[i]; it!=null; it=it.next)
				{
					fileWriter.format("node_%d_%d ",i,j);
					fileWriter.format("[label=\"<f0>%s|<f1>%s|<f2>prevtop=%d|<f3>next\"];\n",
						it.name,
						it.type.name,
						it.prevtopIndex);
					if (it.next != null)
					{
						fileWriter.format(
							"node_%d_%d -> node_%d_%d [style=invis,weight=10];\n",
							i,j,i,j+1);
						fileWriter.format(
							"node_%d_%d:f3 -> node_%d_%d:f0;\n",
							i,j,i,j+1);
					}
					j++;
				}
			}
			fileWriter.print("}\n");
			fileWriter.close();
		}
		catch (Exception e)
		{
			e.printStackTrace();
		}
	}

	/**************************************/
	/* USUAL SINGLETON IMPLEMENTATION ... */
	/**************************************/
	private static SymbolTable instance = null;

	protected SymbolTable() {}

	public static SymbolTable getInstance()
	{
		if (instance == null)
		{
			instance = new SymbolTable();

			instance.enterType("int",    TypeInt.getInstance());
			instance.enterType("string", TypeString.getInstance());
			instance.enterType("void",   TypeVoid.getInstance());

			instance.enter("PrintInt",
				new TypeFunction(TypeVoid.getInstance(), "PrintInt",
					new TypeList(TypeInt.getInstance(), null)));
			instance.enter("PrintString",
				new TypeFunction(TypeVoid.getInstance(), "PrintString",
					new TypeList(TypeString.getInstance(), null)));
		}
		return instance;
	}
}
