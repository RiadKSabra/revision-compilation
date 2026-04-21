package ts;
import sa.*;
import util.Error;

public class Sa2ts extends SaDepthFirstVisitor <Void> {
    enum Context {
	LOCAL,
	GLOBAL,
	PARAM
    }

    private Ts tableGlobale;
    private Ts tableLocaleCourante;
    private Context context;
    
    public Ts getTableGlobale(){return this.tableGlobale;}

    public Sa2ts()
    {
	tableGlobale = new Ts();
	tableLocaleCourante = null;
	context = Context.GLOBAL;
    }



    public void defaultIn(SaNode node)
    {
	//	System.out.println("<" + node.getClass().getSimpleName() + ">");
    }

    public void defaultOut(SaNode node)
    {
	//	System.out.println("</" + node.getClass().getSimpleName() + ">");
    }

    @Override
    public Void visit(SaDecVar node) throws ErrorException {

        TsItemVar symbole = null;

        switch (this.context) {

            case LOCAL:

                if(tableLocaleCourante.getVar(node.getNom()) == null){

                    symbole = tableLocaleCourante.addVar(node.getNom(), node.getType());

                }else{

                    throw new ErrorException(Error.TS,"variable locale deja declaré " + node.getNom());

                }break;

            case PARAM:

                if(tableLocaleCourante.getVar(node.getNom()) == null){

                    symbole = tableLocaleCourante.addParam(node.getNom(), node.getType());

                }else{

                    throw new ErrorException(Error.TS, "paramètre deja declaré " + node.getNom());

                }break;

            case GLOBAL:

                if(tableGlobale.getVar(node.getNom()) == null){

                    symbole = tableGlobale.addVar(node.getNom(), node.getType());

                }else {

                    throw new ErrorException(Error.TS, "variable globale deja declaré "+ node.getNom());

                }break;

        }

        node.setTsItem(symbole);

        return null;

    }

    @Override
    public Void visit(SaDecTab node) throws ErrorException {

        TsItemVar tab = null;

        if (tableGlobale.getVar(node.getNom()) == null) {

            tab = this.tableGlobale.addTab(node.getNom(), node.getType(), node.getTaille());

            node.tsItem = tab;

        }else {

            throw new ErrorException(Error.TS, "tableau deja declare: " + node.getNom());

        }

        return null;

    }

    @Override
    public Void visit(SaDecFonc node) throws Exception {

        TsItemFct fonction = tableGlobale.getFct(node.getNom());

        if ( fonction != null ) {

            throw new ErrorException(Error.TS, "fonction deja declare: " + node.getNom());

        }

        tableLocaleCourante = new Ts();

        context = Context.PARAM;

        int nombreParametres;

        if(node.getParametres() != null){

            nombreParametres = node.getParametres().length();

            node.getParametres().accept(this);

        }else{

            nombreParametres = 0;

        }

        node.tsItem = tableGlobale.addFct(node.getNom(),node.getTypeRetour(),nombreParametres,tableLocaleCourante,node);

        context = Context.LOCAL;

        if(node.getVariable() != null) node.getVariable().accept(this);

        if (node.getCorps() != null) {node.getCorps().accept(this);}

        context = Context.GLOBAL;

        tableLocaleCourante = null;

        return null;

    }

    @Override
    public Void visit(SaVarSimple node) throws Exception {

        TsItemVar symbole = null;

        if(this.context == Context.LOCAL){

            if(tableLocaleCourante.getVar(node.getNom()) == null){

                if(tableGlobale.getVar(node.getNom()) == null){

                    throw new ErrorException(Error.TS, "variable introuvable " + node.getNom());

                }else {

                    if(tableGlobale.getVar(node.getNom()) instanceof TsItemVarTab){

                        throw new ErrorException(Error.TS, "utilisation variable simple indicé " + node.getNom());

                    }

                    symbole = tableGlobale.getVar(node.getNom());

                }

            }else{

                if(tableLocaleCourante.getVar(node.getNom()) instanceof TsItemVarTab){

                    throw new ErrorException(Error.TS, "utilisation variable simple indicé " + node.getNom());

                }

                symbole = tableLocaleCourante.getVar(node.getNom());

            }

        } else if (this.context== Context.GLOBAL) {

            if(tableGlobale.getVar(node.getNom()) == null){

                throw new ErrorException(Error.TS, "variable introuvable " + node.getNom());

            }else{

                if(tableGlobale.getVar(node.getNom()) instanceof TsItemVarTab){

                    throw new ErrorException(Error.TS, "utilisation variable simple indicé " + node.getNom());

                }

                symbole = tableGlobale.getVar(node.getNom());

            }

        }

        node.tsItem = (TsItemVarSimple) symbole;

        return null;

    }
    @Override
    public Void visit(SaVarIndicee node) throws Exception {

        TsItemVar symbole = tableGlobale.getVar(node.getNom());

        if (symbole == null) {

            throw new ErrorException(Error.TS, "tableau introuvable " + node.getNom());

        }else{

            if(symbole instanceof TsItemVarSimple){

                throw new ErrorException(Error.TS, "utilisation de variable simple comme tableau " + node.getNom());

            }else{

                node.getIndice().accept(this);
                node.tsItem = symbole;

            }

        }

        return null;

    }
    @Override
    public Void visit(SaAppel node) throws Exception {

        TsItemFct fonction = tableGlobale.getFct(node.getNom());

        int nombreArgs = 0;

        if(node.getArguments() != null){

            nombreArgs = node.getArguments().length();

        }

        int cas;

        if(fonction == null){

            cas = 0;

        }else if (nombreArgs != fonction.getNbArgs()){

            cas = 1;

        }else{

            cas = 2;

        }

        switch (cas){

            case 0:
                throw new ErrorException(Error.TS, "fontion n'existe pas " + node.getNom());

            case 1:
                throw new ErrorException(Error.TS, "nombre d'args incorrect " + node.getNom());

            case 2:

                if (node.getArguments() != null) {

                    node.getArguments().accept(this);

                }
                node.tsItem = fonction;
                break;

        }

        return null;

    }

}
