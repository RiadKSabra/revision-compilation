package c3a;
import ts.*;
import sa.*;
import util.Type;

public class Sa2c3a extends SaDepthFirstVisitor <C3aOperand> {
    private C3a c3a;
    int indentation;
    public C3a getC3a(){return this.c3a;}
    
    public Sa2c3a(SaNode root, Ts tableGlobale){
	c3a = new C3a();
	C3aTemp result = c3a.newTemp();
	C3aFunction fct = new C3aFunction(tableGlobale.getFct("main"));
	c3a.ajouteInst(new C3aInstCall(fct, result, ""));
	c3a.ajouteInst(new C3aInstStop(result, ""));
	indentation = 0;

    }

    public void defaultIn(SaNode node)
    {
	//for(int i = 0; i < indentation; i++){System.out.print(" ");}
	//indentation++;
	//System.out.println("<" + node.getClass().getSimpleName() + ">");
    }

    public void defaultOut(SaNode node)
    {
	//indentation--;
	//	for(int i = 0; i < indentation; i++){System.out.print(" ");}
	//	System.out.println("</" + node.getClass().getSimpleName() + ">");
    }
    

    @Override
    public C3aOperand visit(SaExpAdd node) throws Exception
    {
	defaultIn(node);
	C3aOperand op1 = node.getOp1().accept(this);
	C3aOperand op2 = node.getOp2().accept(this);
	C3aOperand result = c3a.newTemp();

	c3a.ajouteInst(new C3aInstAdd(op1, op2, result, ""));
	defaultOut(node);
	return result;
    }

    @Override
    public C3aOperand visit(SaProg node) throws Exception{

        defaultIn(node);

        if(node.getVariables()!= null){

            node.getVariables().accept(this);

        }

        if(node.getFonctions()!= null){

            node.getFonctions().accept(this);

        }

        defaultOut(node);

        return null;

    }

    @Override
    public C3aOperand visit(SaExpInt node) throws Exception{

        defaultIn(node);

        C3aOperand result = new C3aConstant(node.getVal());

        defaultOut(node);

        return result;

    }

    @Override
    public C3aOperand visit(SaExpVrai node) throws Exception{

        defaultIn(node);

        defaultOut(node);

        return c3a.True;

    }

    @Override
    public C3aOperand visit(SaExpFaux node) throws Exception{

        defaultIn(node);

        defaultOut(node);

        return c3a.False;

    }

    @Override
    public C3aOperand visit(SaVarSimple node) throws Exception{

        defaultIn(node);

        C3aOperand result = new C3aVar(node.getTsItem(), null);

        defaultOut(node);

        return result;

    }

    @Override
    public C3aOperand visit(SaVarIndicee node) throws Exception{

        defaultIn(node);

        C3aOperand indice = node.getIndice().accept(this);

        C3aOperand result = new C3aVar(node.getTsItem(), indice);

        defaultOut(node);

        return result;

    }

    @Override
    public C3aOperand visit(SaExpVar node) throws Exception{

        defaultIn(node);

        C3aOperand result = node.getVar().accept(this);

        defaultOut(node);

        return result;

    }

    @Override
    public C3aOperand visit(SaExpSub node) throws Exception {

        defaultIn(node);

        C3aOperand op1 = node.getOp1().accept(this);

        C3aOperand op2 = node.getOp2().accept(this);

        C3aOperand result = c3a.newTemp();

        c3a.ajouteInst(new C3aInstSub(op1, op2, result, ""));

        defaultOut(node);

        return result;

    }

    @Override
    public C3aOperand visit(SaExpMult node) throws Exception {

        defaultIn(node);

        C3aOperand op1 = node.getOp1().accept(this);

        C3aOperand op2 = node.getOp2().accept(this);

        C3aOperand result = c3a.newTemp();

        c3a.ajouteInst(new C3aInstMult(op1, op2, result, ""));

        defaultOut(node);

        return result;

    }

    @Override
    public C3aOperand visit(SaExpDiv node) throws Exception {

        defaultIn(node);

        C3aOperand op1 = node.getOp1().accept(this);

        C3aOperand op2 = node.getOp2().accept(this);

        C3aOperand result = c3a.newTemp();

        c3a.ajouteInst(new C3aInstDiv(op1, op2, result, ""));

        defaultOut(node);

        return result;

    }

    @Override
    public C3aOperand visit(SaExpEqual node) throws Exception {

        defaultIn(node);

        C3aOperand op1 = node.getOp1().accept(this);

        C3aOperand op2 = node.getOp2().accept(this);

        C3aOperand result = c3a.newTemp();

        C3aLabel End = c3a.newAutoLabel();

        C3aLabel Vrai = c3a.newAutoLabel();

        c3a.ajouteInst(new C3aInstJumpIfEqual(op1, op2, Vrai, ""));

        c3a.ajouteInst(new C3aInstAffect(c3a.False,  result, ""));

        c3a.ajouteInst(new C3aInstJump(End, ""));

        c3a.addLabelToNextInst(Vrai);

        c3a.ajouteInst(new C3aInstAffect(c3a.True,  result, ""));

        c3a.addLabelToNextInst(End);

        defaultOut(node);

        return result;

    }

    @Override
    public C3aOperand visit(SaExpInf node) throws Exception {

        defaultIn(node);

        C3aOperand op1 = node.getOp1().accept(this);

        C3aOperand op2 = node.getOp2().accept(this);

        C3aOperand result = c3a.newTemp();

        C3aLabel End = c3a.newAutoLabel();

        C3aLabel Vrai = c3a.newAutoLabel();

        c3a.ajouteInst(new C3aInstJumpIfLess(op1, op2, Vrai, ""));

        c3a.ajouteInst(new C3aInstAffect(c3a.False,  result, ""));

        c3a.ajouteInst(new C3aInstJump(End, ""));

        c3a.addLabelToNextInst(Vrai);

        c3a.ajouteInst(new C3aInstAffect(c3a.True,  result, ""));

        c3a.addLabelToNextInst(End);

        defaultOut(node);

        return result;

    }

    @Override
    public C3aOperand visit (SaExpAnd node) throws Exception {

        defaultIn(node);

        C3aOperand op1 = node.getOp1().accept(this);

        C3aOperand op2 = node.getOp2().accept(this);

        C3aOperand result = c3a.newTemp();

        C3aLabel End = c3a.newAutoLabel();

        C3aLabel Faux = c3a.newAutoLabel();

        c3a.ajouteInst(new C3aInstJumpIfEqual(op1, c3a.False, Faux, ""));

        c3a.ajouteInst(new C3aInstJumpIfEqual(op2, c3a.False, Faux, "" ));

        c3a.ajouteInst(new C3aInstAffect(c3a.True,  result, ""));

        c3a.ajouteInst(new C3aInstJump(End, ""));

        c3a.addLabelToNextInst(Faux);

        c3a.ajouteInst(new C3aInstAffect(c3a.False,  result, ""));

        c3a.addLabelToNextInst(End);

        defaultOut(node);

        return result;

    }

    @Override
    public C3aOperand visit (SaExpOr node) throws Exception {

        defaultIn(node);

        C3aOperand op1 = node.getOp1().accept(this);

        C3aOperand op2 = node.getOp2().accept(this);

        C3aOperand result = c3a.newTemp();

        C3aLabel End = c3a.newAutoLabel();

        C3aLabel Vrai = c3a.newAutoLabel();

        c3a.ajouteInst(new C3aInstJumpIfEqual(op1, c3a.True, Vrai, ""));

        c3a.ajouteInst(new C3aInstJumpIfEqual(op2, c3a.True, Vrai, "" ));

        c3a.ajouteInst(new C3aInstAffect(c3a.False,  result, ""));

        c3a.ajouteInst(new C3aInstJump(End, ""));

        c3a.addLabelToNextInst(Vrai);

        c3a.ajouteInst(new C3aInstAffect(c3a.True,  result, ""));

        c3a.addLabelToNextInst(End);

        defaultOut(node);

        return result;

    }

    @Override
    public C3aOperand visit (SaExpNot node) throws Exception {

        defaultIn(node);

        C3aOperand op1 = node.getOp1().accept(this);

        C3aTemp result = c3a.newTemp();

        C3aLabel End = c3a.newAutoLabel();

        C3aLabel Vrai = c3a.newAutoLabel();

        c3a.ajouteInst(new C3aInstJumpIfEqual(op1, c3a.False, Vrai, ""));

        c3a.ajouteInst((new C3aInstAffect(c3a.False,  result, "")));

        c3a.ajouteInst(new C3aInstJump(End, ""));

        c3a.addLabelToNextInst(Vrai);

        c3a.ajouteInst(new C3aInstAffect(c3a.True,  result, ""));

        c3a.addLabelToNextInst(End);

        defaultOut(node);

        return result;

    }

    @Override
    public  C3aOperand visit(SaExpLire node)  throws Exception {

        defaultIn(node);

        C3aTemp result = c3a.newTemp();

        c3a.ajouteInst(new C3aInstRead(result, ""));

        defaultOut(node);

        return result;

    }

    @Override
    public C3aOperand visit(SaLExp node)   throws Exception {

        defaultIn(node);

        if(node.getTete() != null) {

            C3aOperand arg = node.getTete().accept(this);

            c3a.ajouteInst(new C3aInstParam(arg,""));

        }

        if(node.getQueue() != null) {

            node.getQueue().accept(this);

        }

        defaultOut(node);

        return null;

    }

    @Override
    public C3aOperand visit(SaAppel node)  throws Exception {

        defaultIn(node);

        if(node.getArguments() != null) {

            node.getArguments().accept(this);

        }

        C3aFunction fonction = new C3aFunction(node.tsItem);

        C3aOperand result = c3a.newTemp();

        c3a.ajouteInst(new C3aInstCall(fonction, result, ""));

        defaultOut(node);

        return result;

    }

    @Override
    public C3aOperand visit(SaExpAppel node)  throws Exception {

        defaultIn(node);

        C3aOperand result = node.getVal().accept(this);

        defaultOut(node);

        return result;

    }

    @Override
    public C3aOperand visit(SaInstAffect node)  throws Exception {

        defaultIn(node);

        C3aOperand lhs = node.getLhs().accept(this);

        C3aOperand rhs = node.getRhs().accept(this);

        c3a.ajouteInst(new C3aInstAffect(rhs, lhs, ""));

        defaultOut(node);

        return null;

    }

    @Override
    public C3aOperand visit(SaInstEcriture node)  throws Exception {

        defaultIn(node);

        C3aOperand arg = node.getArg().accept(this);

        c3a.ajouteInst(new C3aInstWrite(arg, ""));

        defaultOut(node);

        return null;

    }

    @Override
    public  C3aOperand visit(SaInstRetour node)  throws Exception {

        defaultIn(node);

        C3aOperand val = node.getVal().accept(this);

        c3a.ajouteInst(new C3aInstReturn(val,""));

        defaultOut(node);

        return null;

    }

    @Override
    public C3aOperand visit(SaLInst node)  throws Exception {

        defaultIn(node);

        if(node.getTete() != null) {

            node.getTete().accept(this);

        }

        if(node.getQueue() != null) {

            node.getQueue().accept(this);

        }

        defaultOut(node);

        return null;

    }

    @Override
    public C3aOperand visit(SaInstBloc node) throws   Exception {

        defaultIn(node);

        if(node.getVal() != null) {

            node.getVal().accept(this);

        }

        defaultOut(node);

        return null;

    }

    @Override
    public C3aOperand visit (SaInstSi node)  throws Exception {

        defaultIn(node);

        C3aOperand test = node.getTest().accept(this);

        C3aLabel sinon = c3a.newAutoLabel();

        C3aLabel end = c3a.newAutoLabel();

        c3a.ajouteInst(new C3aInstJumpIfEqual(test, c3a.False, sinon, ""));

        if(node.getAlors() != null) {

            node.getAlors().accept(this);

        }

        c3a.ajouteInst(new C3aInstJump(end,""));

        c3a.addLabelToNextInst(sinon);

        if (node.getSinon() != null) {

            node.getSinon().accept(this);

        }

        c3a.addLabelToNextInst(end);

        defaultOut(node);

        return null;

    }

    @Override
    public C3aOperand visit(SaInstTantQue node)  throws Exception {

        defaultIn(node);

        C3aLabel wtest = c3a.newAutoLabel();

        C3aLabel end = c3a.newAutoLabel();

        c3a.addLabelToNextInst(wtest);

        C3aOperand test = node.getTest().accept(this);

        c3a.ajouteInst(new C3aInstJumpIfEqual(test, c3a.False, end, ""));

        if(node.getFaire() != null) {

            node.getFaire().accept(this);

        }

        c3a.ajouteInst(new C3aInstJump(wtest,""));

        c3a.addLabelToNextInst(end);

        defaultOut(node);

        return null;

    }

    @Override
    public C3aOperand visit (SaLDecFonc node)  throws Exception {

        defaultIn(node);

        if(node.getTete() != null) node.getTete().accept(this);

        if(node.getQueue() != null) node.getQueue().accept(this);

        defaultOut(node);

        return null;

    }

    @Override
    public C3aOperand visit(SaDecFonc node)  throws Exception {

        defaultIn(node);

        c3a.ajouteInst(new C3aInstFBegin(node.tsItem,""));

        if(node.getVariable() != null) node.getVariable().accept(this);

        if(node.getCorps() != null) node.getCorps().accept(this);

        c3a.ajouteInst(new C3aInstFEnd(""));

        defaultOut(node);

        return null;

    }

    @Override
    public C3aOperand visit (SaLDecVar node)  throws Exception {

        defaultIn(node);

        if (node.getTete() != null) node.getTete().accept(this);

        if(node.getQueue() != null) node.getQueue().accept(this);

        defaultOut(node);

        return null;

    }

}