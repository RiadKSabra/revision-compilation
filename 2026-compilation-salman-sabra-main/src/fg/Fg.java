package fg;
import nasm.*;
import util.graph.*;
import java.util.*;
import java.io.*;

public class Fg implements NasmVisitor <Void> {
    public Nasm nasm;
    public Graph graph;
    Map< NasmInst, Node> inst2Node;
    Map< Node, NasmInst> node2Inst;
    Map< String, NasmInst> label2Inst;

    public Fg(Nasm nasm){
	    this.nasm = nasm;
	    this.inst2Node = new HashMap< NasmInst, Node>();
	    this.node2Inst = new HashMap< Node, NasmInst>();
	    this.label2Inst = new HashMap< String, NasmInst>();
	    this.graph = new Graph();

        createNodes();
        createEdges();

    }

    private void createNodes(){

        for(NasmInst inst : nasm.sectionText){

            Node node = graph.newNode();

            inst2Node.put(inst, node);
            node2Inst.put(node, inst);

            if(inst.label != null){

                label2Inst.put(inst.label.toString(), inst);

            }

        }

    }

    //a continuer
    private void createEdges(){

        for(int i = 0; i< nasm.sectionText.size(); i++){

            NasmInst inst = nasm.sectionText.get(i);

            if(inst instanceof NasmJmp) {

                addJmpEdge(inst);

            } else if (isConditionalJump(inst)) {

                addCondJumpEdges(inst,i);

            } else if (inst instanceof NasmRet ) {

            }else {

                addNextEdge(inst, i);

            }

        }

    }
    private boolean isConditionalJump(NasmInst inst){

        return inst instanceof NasmJe || inst instanceof NasmJne || inst instanceof NasmJl || inst instanceof NasmJle || inst instanceof NasmJg || inst instanceof NasmJge;

    }

    private void addNextEdge( NasmInst inst, int index){

        if(index +1 < nasm.sectionText.size()){

            Node currentNode = inst2Node.get(inst);

            NasmInst nextInst  = nasm.sectionText.get(index+1);

            Node nextNode = inst2Node.get(nextInst);

            graph.addEdge(currentNode, nextNode);

        }

    }

    private Node getTargetNode(NasmInst inst){

        if(inst.address == null) return null;

        NasmInst targetInst = label2Inst.get(inst.address.toString());

        if(targetInst == null) return null;

        return inst2Node.get(targetInst);

    }

    private void addJmpEdge(NasmInst inst){

        Node currentNode = inst2Node.get(inst);

        Node targetNode = getTargetNode(inst);

        if(targetNode != null){

            graph.addEdge(currentNode, targetNode);

        }

    }

    private void addCondJumpEdges(NasmInst inst, int index){

        Node currentNode = inst2Node.get(inst);

        addNextEdge(inst, index);

        Node targetNode = getTargetNode(inst);

        if(targetNode != null){

            graph.addEdge(currentNode, targetNode);

        }

    }



    public void affiche(String baseFileName){
	String fileName;
	PrintStream out = System.out;

	if (baseFileName != null){
	    try {
		baseFileName = baseFileName;
		fileName = baseFileName + ".fg";
		out = new PrintStream(fileName);
	    }
	    
	    catch (IOException e) {
		System.err.println("Error: " + e.getMessage());
	    }
	}
	
	for(NasmInst nasmInst : nasm.sectionText){
	    Node n = this.inst2Node.get(nasmInst);
	    out.print(n + " : ( ");
	    for(NodeList q=n.succ(); q!=null; q=q.tail) {
		out.print(q.head.toString());
		out.print(" ");
	    }
	    out.println(")\t" + nasmInst);
	}
	
    }
    
    public Void visit(NasmAdd inst){return null;}
    public Void visit(NasmCall inst){return null;}
    public Void visit(NasmDiv inst){return null;}
    public Void visit(NasmJe inst){return null;}
    public Void visit(NasmJle inst){return null;}
    public Void visit(NasmJne inst){return null;}
    public Void visit(NasmMul inst){return null;}
    public Void visit(NasmOr inst){return null;}
    public Void visit(NasmCmp inst){return null;}
    public Void visit(NasmInst inst){return null;}
    public Void visit(NasmJge inst){return null;}
    public Void visit(NasmJl inst){return null;}
    public Void visit(NasmNot inst){return null;}
    public Void visit(NasmPop inst){return null;}
    public Void visit(NasmRet inst){return null;}
    public Void visit(NasmXor inst){return null;}
    public Void visit(NasmAnd inst){return null;}
    public Void visit(NasmJg inst){return null;}
    public Void visit(NasmJmp inst){return null;}
    public Void visit(NasmMov inst){return null;}
    public Void visit(NasmPush inst){return null;}
    public Void visit(NasmSub inst){return null;}
    public Void visit(NasmEmpty inst){return null;}
    public Void visit(NasmInt inst){return null;}
	public Void visit(NasmAddress operand){return null;}
    public Void visit(NasmConstant operand){return null;}
    public Void visit(NasmLabel operand){return null;}
    public Void visit(NasmRegister operand){return null;}
	public Void visit(NasmResb pseudoInst){return null;}
    public Void visit(NasmResw pseudoInst){return null;}
    public Void visit(NasmResd pseudoInst){return null;}
    public Void visit(NasmResq pseudoInst){return null;}
    public Void visit(NasmRest pseudoInst){return null;}
	public Void visit(NasmExpPlus exp){return null;}
	public Void visit(NasmExpMinus exp){return null;}
	public Void visit(NasmExpTimes exp){return null;}
	public Void visit(NasmExp exp){return null;}


}
