package ast;

import types.*;

public class AstExpBinop extends AstExp
{
	int op;
	public AstExp left;
	public AstExp right;
	
	/******************/
	/* CONSTRUCTOR(S) */
	/******************/
	public AstExpBinop(AstExp left, AstExp right, int op)
	{
		/******************************/
		/* SET A UNIQUE SERIAL NUMBER */
		/******************************/
		serialNumber = AstNodeSerialNumber.getFresh();

		/***************************************/
		/* PRINT CORRESPONDING DERIVATION RULE */
		/***************************************/
		System.out.print("====================== exp -> exp BINOP exp\n");

		/*******************************/
		/* COPY INPUT DATA MEMBERS ... */
		/*******************************/
		this.left = left;
		this.right = right;
		this.op = op;
	}
	
	/*************************************************/
	/* The printing message for a binop exp AST node */
	/*************************************************/
	public void printMe()
	{
		String sop="";
		
		/*********************************/
		/* CONVERT op to a printable sop */
		/*********************************/
		switch (op) {
			case 0: sop = "+"; break;
			case 1: sop = "-"; break;
			case 2: sop = "*"; break;
			case 3: sop = "/"; break;
			case 4: sop = "<"; break;
			case 5: sop = ">"; break;
			case 6: sop = "="; break;
			case 7: sop = "and"; break;
			case 8: sop = "or"; break;
		}

		
		/*************************************/
		/* AST NODE TYPE = AST BINOP EXP */
		/*************************************/
		System.out.print("AST NODE BINOP EXP\n");

		/**************************************/
		/* RECURSIVELY PRINT left + right ... */
		/**************************************/
		if (left != null) left.printMe();
		if (right != null) right.printMe();
		
		/***************************************/
		/* PRINT Node to AST GRAPHVIZ DOT file */
		/***************************************/
		AstGraphviz.getInstance().logNode(
				serialNumber,
			String.format("BINOP(%s)",sop));
		
		/****************************************/
		/* PRINT Edges to AST GRAPHVIZ DOT file */
		/****************************************/
		if (left  != null) AstGraphviz.getInstance().logEdge(serialNumber,left.serialNumber);
		if (right != null) AstGraphviz.getInstance().logEdge(serialNumber,right.serialNumber);
	}


	public Type semantMe()
	{
		Type t1 = left.semantMe();
		Type t2 = right.semantMe();
		Type INT = TypeInt.getInstance();
		Type STR = TypeString.getInstance();

		if (op == 6)
		{
			if (!Type.canCompare(t1, t2)) throw error();
			return this.type = INT;
		}

		if (op == 0 && t1 == STR && t2 == STR) return this.type = STR;

		if (t1 != INT || t2 != INT) throw error();

		if (op == 3 && right instanceof AstExpInt && ((AstExpInt) right).value == 0) throw error();

		return this.type = INT;
	}
}
