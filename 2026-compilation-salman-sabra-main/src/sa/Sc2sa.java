package sa;
import lParser.analysis.*;
import lParser.node.*;
import util.Type;

//demande demain en tp si et sinon et si les attribut doivent etre instancier null ou non
public class Sc2sa extends DepthFirstAdapter
{
    private SaNode returnValue;
    private Type returnType;
    private SaProg saRoot = null;

    public void defaultIn(@SuppressWarnings("unused") Node node)
    {
	//System.out.println("<" + node.getClass().getSimpleName() + ">");
    }

    public void defaultOut(@SuppressWarnings("unused") Node node)
    {
	//System.out.println("</" + node.getClass().getSimpleName() + ">");
    }
    
    public SaProg getRoot()
    {
	return this.saRoot;
    }


    @Override
    public void caseAOuE(AOuE node){

        SaExp op1;
        SaExp op2;

        node.getE().apply(this);
        op1 = (SaExp) this.returnValue;


        node.getE1().apply(this);
        op2 = (SaExp) this.returnValue;

        this.returnValue = new SaExpOr(op1, op2);

    }

    @Override
    public void caseANextE (ANextE node){

        node.getE1().apply(this);

    }

    @Override
    public void caseAEtE1 (AEtE1 node){
        SaExp op1;
        SaExp op2;
        node.getE1().apply(this);
        op1 = (SaExp) this.returnValue;

        node.getE2().apply(this);
        op2 = (SaExp) this.returnValue;

        this.returnValue = new SaExpAnd(op1, op2);

    }

    @Override
    public void caseANextE1 (ANextE1 node){

        node.getE2().apply(this);

    }

    @Override
    public void caseAEgalE2 (AEgalE2 node){

        SaExp op1;
        SaExp op2;

        node.getE2().apply(this);
        op1 = (SaExp) this.returnValue;

        node.getE3().apply(this);
        op2 = (SaExp) this.returnValue;

        this.returnValue = new SaExpEqual(op1, op2);

    }

    @Override
    public void caseANextE2 (ANextE2 node){

        node.getE3().apply(this);

    }

    @Override
    public void caseAPluspetitE2(APluspetitE2 node){
        SaExp op1;
        SaExp op2;

        node.getE2().apply(this);
        op1 = (SaExp) this.returnValue;

        node.getE3().apply(this);
        op2 = (SaExp) this.returnValue;

        this.returnValue = new SaExpInf(op1, op2);

    }

    @Override
    public void caseAPlusE3(APlusE3 node){

        SaExp op1;
        SaExp op2;

        node.getE3().apply(this);
        op1 = (SaExp) this.returnValue;

        node.getE4().apply(this);
        op2 = (SaExp) this.returnValue;

        this.returnValue = new SaExpAdd(op1, op2);

    }

    @Override
    public void caseAMinusE3(AMinusE3 node){

        SaExp op1;
        SaExp op2;

        node.getE3().apply(this);
        op1 = (SaExp) this.returnValue;

        node.getE4().apply(this);
        op2 = (SaExp) this.returnValue;

        this.returnValue = new SaExpSub(op1, op2);

    }

    @Override
    public void caseANextE3(ANextE3 node){

        node.getE4().apply(this);

    }

    @Override
    public void caseAMultE4(AMultE4 node){

        SaExp op1;
        SaExp op2;

        node.getE4().apply(this);
        op1 = (SaExp) this.returnValue;

        node.getE5().apply(this);
        op2 = (SaExp) this.returnValue;

        this.returnValue = new SaExpMult(op1, op2);

    }

    @Override
    public void caseADivE4(ADivE4 node){

        SaExp op1;
        SaExp op2;

        node.getE4().apply(this);
        op1 = (SaExp) this.returnValue;

        node.getE5().apply(this);
        op2 = (SaExp) this.returnValue;

        this.returnValue = new SaExpDiv(op1, op2);

    }

    @Override
    public void caseANextE4(ANextE4 node){

        node.getE5().apply(this);

    }

    @Override
    public void caseANonE5(ANonE5 node){

        SaExp op1;

        node.getE5().apply(this);
        op1 = (SaExp) this.returnValue;

        this.returnValue = new SaExpNot(op1);

    }

    @Override
    public void caseANextE5(ANextE5 node){

        node.getE6().apply(this);

    }

    @Override
    public void caseAParentheseE6(AParentheseE6 node){

        node.getE().apply(this);

    }

    @Override
    public void caseANbE6(ANbE6 node){

        int val = Integer.parseInt(node.getNb().getText());

        this.returnValue = new SaExpInt(val);

    }

    @Override
    public void caseAVE6(AVE6 node){

        SaVar var;

        node.getV().apply(this);
        var = (SaVar) this.returnValue;

        this.returnValue = new SaExpVar(var);

    }

    @Override
    public void caseAAfE6(AAfE6 node){

        SaAppel appel;

        node.getAf().apply(this);
        appel = (SaAppel) this.returnValue;

        this.returnValue = new SaExpAppel(appel);

    }

    @Override
    public void caseAVraiE6(AVraiE6 node){

        this.returnValue = new SaExpVrai();

    }

    @Override
    public void caseAFauxE6(AFauxE6 node){

        this.returnValue = new SaExpFaux();

    }

    @Override
    public void caseAAffI(AAffI node){
        SaExp op ;
        SaVar var;

        node.getV().apply(this);
        var = (SaVar) this.returnValue;

        node.getE().apply(this);
        op = (SaExp) this.returnValue;

        this.returnValue = new SaInstAffect(var,op);

    }

    @Override
    public void caseATqI(ATqI node){

        SaExp test;
        SaInst tq;

        node.getE().apply(this);
        test = (SaExp) this.returnValue;

        node.getBi().apply(this);
        tq = (SaInst) this.returnValue;

        this.returnValue = new SaInstTantQue(test,tq);

    }

    @Override
    public void caseASiI(ASiI node){
        SaExp test;
        SaInst Bi;

        node.getE().apply(this);
        test = (SaExp) this.returnValue;

        node.getBi().apply(this);
        Bi = (SaInst) this.returnValue;

        this.returnValue = new SaInstSi(test,Bi, null);

    }

    @Override
    public void caseASinonI(ASinonI node){

        SaExp test;
        SaInst oui;
        SaInst non;

        node.getE().apply(this);
        test = (SaExp) this.returnValue;

        node.getOui().apply(this);
        oui = (SaInst) this.returnValue;

        node.getNon().apply(this);
        non = (SaInst) this.returnValue;

        this.returnValue = new SaInstSi(test,oui,non);

    }


    @Override
    public void caseARetourI(ARetourI node){

        SaExp op;

        node.getE().apply(this);
        op = (SaExp) this.returnValue;

        this.returnValue = new SaInstRetour(op);

    }

    @Override
    public void caseAAppI(AAppI node){

        SaAppel appel;

        node.getAf().apply(this);
        appel = (SaAppel) this.returnValue;

        this.returnValue = appel;

    }

    @Override
    public void caseAEcrireI(AEcrireI node){

        SaExp op;

        node.getE().apply(this);
        op = (SaExp) this.returnValue;

        this.returnValue = new SaInstEcriture(op);

    }



    public void caseAEps(AEps node){

        this.returnValue= null;

    }

    public void caseAVideLi(AVideLi node){

        this.returnValue= null;

    }

    public void caseARecLi(ARecLi node){
        //demande demain en tp a propos du probleme de liste
        SaLInst lInst;
        SaInst inst;

        node.getLi().apply(this);
        lInst = (SaLInst) this.returnValue;

        node.getI().apply(this);
        inst = (SaInst) this.returnValue;


        this.returnValue = new SaLInst(inst,lInst);

    }

    public void caseABi(ABi node){

        SaLInst lInst;

        node.getLi().apply(this);
        lInst = (SaLInst) this.returnValue;

        this.returnValue = new SaInstBloc(lInst);

    }

    @Override
    public void caseASimpleDv(ASimpleDv node){

        String id;
        Type type;


        id = node.getId().getText();

        node.getType().apply(this);
        type = this.returnType;

        this.returnValue = new SaDecVarSimple(id, type);

    }

    @Override

    public void caseATabDv(ATabDv node){

        String id;
        Type type;
        int nb;

        id = node.getId().getText();

        node.getType().apply(this);
        type = this.returnType;

        nb = Integer.parseInt(node.getNb().getText());
        this.returnValue = new SaDecTab(id, type, nb);

    }


    @Override
    public void caseADf(ADf node){

        String id;
        SaLDecVar var;
        SaLDecVar parametre;
        SaInst Bi;
        Type typeOpt;

        id = node.getId().getText();

        node.getParam().apply(this);
        parametre = (SaLDecVar) this.returnValue;

        node.getVarloc().apply(this);
        var = (SaLDecVar) this.returnValue;

        node.getTypeopt().apply(this);
        typeOpt = this.returnType;

        node.getBi().apply(this);
        Bi = (SaInst) this.returnValue;

        this.returnValue = new SaDecFonc(id, typeOpt, parametre,var, Bi);


    }

    @Override
    public void caseAVideLdv(AVideLdv node){

        this.returnValue= null;

    }

    @Override
    public void caseAPremLdv(APremLdv node){

        SaDecVar decVar;
        SaLDecVar lDecVar;

        node.getDv().apply(this);
        decVar = (SaDecVar) this.returnValue;

        node.getLdvb().apply(this);
        lDecVar = (SaLDecVar) this.returnValue;

        this.returnValue = new SaLDecVar(decVar,lDecVar);

    }

    @Override
    public void caseAVideLdvb(AVideLdvb node){

        this.returnValue= null;

    }

    @Override
    public void caseASuiteLdvb(ASuiteLdvb node){

        SaDecVar decVar;
        SaLDecVar lDecVar;

        node.getDv().apply(this);
        decVar = (SaDecVar) this.returnValue;

        node.getLdvb().apply(this);
        lDecVar = (SaLDecVar) this.returnValue;

        this.returnValue = new SaLDecVar(decVar,lDecVar);

    }

    @Override
    public void caseAIntType(AIntType node){

        this.returnType = Type.ENTIER;

    }

    @Override
    public void caseABoolType(ABoolType node){
        this.returnType = Type.BOOL;
    }

    @Override
    public void caseARienTypeopt(ARienTypeopt node){
        this.returnType = Type.NUL;
    }

    @Override
    //on transmet le type (bool ou int) cette methode ne creer rien
    public  void caseATypeTypeopt(ATypeTypeopt node){
        node.getType().apply(this);
    }

    @Override
    public void caseASimpleV(ASimpleV node){

        String id;

        id = node.getId().getText();

        this.returnValue = new SaVarSimple(id);

    }

    @Override
    public void caseATabV(ATabV node){

        SaExp op;
        String id;

        id = node.getId().getText();

        node.getE().apply(this);
        op = (SaExp) this.returnValue;

        this.returnValue = new SaVarIndicee(id, op);

    }

    @Override
    public void caseAAf(AAf node){

        String id;
        SaLExp lExp;

        id = node.getId().getText();

        node.getLe().apply(this);
        lExp = (SaLExp) this.returnValue;

        this.returnValue = new SaAppel(id, lExp);

    }

    @Override
    public void caseAVideLe(AVideLe node){

        this.returnValue= null;

    }

    @Override
    public void caseAPremLe(APremLe node){

        SaExp op;
        SaLExp lExp;

        node.getE().apply(this);
        op = (SaExp) this.returnValue;

        node.getLeb().apply(this);
        lExp = (SaLExp) this.returnValue;

        this.returnValue = new SaLExp(op,lExp);

    }

    @Override
    public void caseAVideLeb(AVideLeb node){

        this.returnValue= null;

    }

    @Override
    public void caseASuiteLeb(ASuiteLeb node){

        SaExp op;
        SaLExp lExp;

        node.getE().apply(this);
        op = (SaExp) this.returnValue;

        node.getLeb().apply(this);
        lExp = (SaLExp) this.returnValue;

        this.returnValue = new SaLExp(op,lExp);

    }

    @Override
    public void caseAVideLdf(AVideLdf node){

        this.returnValue= null;

    }

    @Override
    public void caseARecLdf(ARecLdf node){

        SaDecFonc decVar;
        SaLDecFonc  lDecVar;

        node.getDf().apply(this);
        decVar = (SaDecFonc) this.returnValue;

        node.getLdf().apply(this);
        lDecVar = (SaLDecFonc) this.returnValue;

        this.returnValue = new SaLDecFonc(decVar,lDecVar);

    }



    public void caseAProgramme(AProgramme node){

        SaLDecVar var;
        SaLDecFonc fonc;

        node.getLdv().apply(this);
        var = (SaLDecVar) this.returnValue;

        node.getLdf().apply(this);
        fonc = (SaLDecFonc) this.returnValue;

        this.saRoot =new SaProg(var,fonc);
        this.returnValue = new SaProg(var,fonc);

    }
}
