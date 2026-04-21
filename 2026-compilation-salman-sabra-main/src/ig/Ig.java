package ig;

import fg.*;
import nasm.*;
import util.graph.*;
import util.intset.*;
import java.util.*;
import java.io.*;

public class Ig {
    public Graph graph;
    public FgSolution fgs;
    public int regNb;
    public Nasm nasm;
    public Node int2Node[];


    public Ig(FgSolution fgs){
	this.fgs = fgs;
 	this.graph = new Graph();
	this.nasm = fgs.nasm;
	this.regNb = this.nasm.getTempCounter();
	this.int2Node = new Node[regNb];
	this.build();
    }

    public void build(){

        //creer les sommets
        for(int i = 0; i < regNb; i++){

            int2Node[i] = graph.newNode();

        }

        //parcous
        for(NasmInst inst : nasm.sectionText){

            IntSet inSet = fgs.in.get(inst);
            IntSet outSet = fgs.out.get(inst);

            for (int r1= 0; r1 < inSet.getSize(); r1++) {

                if (!inSet.isMember(r1)) continue;


                for (int r2 = 0; r2 < inSet.getSize(); r2++) {

                    if (!inSet.isMember(r2)) continue;

                    if (r1 != r2) graph.addNOEdge(int2Node[r1], int2Node[r2]);
                }

            }

            for(int r1 = 0; r1 < outSet.getSize(); r1++){

                if(!outSet.isMember(r1)) continue;

                for (int r2 = 0; r2 < outSet.getSize(); r2++) {

                    if (!outSet.isMember(r2)) continue;

                    if (r1 != r2){

                        graph.addNOEdge(int2Node[r1], int2Node[r2]);

                    }

                }
            }

        }

    }

    public int[]getPrecoloredTemporaries(){

        int[] precolored = new int[regNb];

        for(int i = 0; i < regNb; i++){

            precolored[i]= -1;

        }

        for(NasmInst inst : nasm.sectionText){

            if(inst.destination instanceof NasmRegister){

                NasmRegister register = (NasmRegister)inst.destination;

                if(register.color != Nasm.REG_UNK && register.val >= 0 && register.val < regNb){

                    precolored[register.val] = register.color;

                }

            }

            if(inst.source instanceof NasmRegister){

                NasmRegister register = (NasmRegister)inst.source;

                if(register.color != Nasm.REG_UNK&& register.val >= 0 && register.val < regNb){

                    precolored[register.val] = register.color;

                }

            }

            if(inst.destination instanceof NasmAddress){

                NasmAddress address = (NasmAddress)inst.destination;

                for(NasmRegister register: address.val.getRegisters()){

                    if(register.color != Nasm.REG_UNK && register.val >= 0 && register.val < regNb){

                        precolored[register.val] = register.color;

                    }

                }

            }

            if(inst.source instanceof NasmAddress){

                NasmAddress address = (NasmAddress)inst.source;

                for(NasmRegister register: address.val.getRegisters()){

                    if(register.color != Nasm.REG_UNK && register.val >= 0 && register.val < regNb){

                        precolored[register.val] = register.color;

                    }

                }

            }

        }

        return precolored;

    }

    private void replaceOperand( NasmOperand op , int[] color){

        if(op == null) return;

        if(op instanceof NasmRegister){

            NasmRegister register = (NasmRegister)op;

            if(register.color == Nasm.REG_UNK){

                int c = color[register.val];

                if(c>= 0){

                    register.colorRegister(c);

                }

            }

        }
        if(op instanceof NasmAddress){

            NasmAddress addr = (NasmAddress)op;

            for(NasmRegister register: addr.val.getRegisters()){

                if(register.color == Nasm.REG_UNK){

                    int c = color[register.val];

                    if(c >= 0){

                        register.colorRegister(c);

                    }

                }

            }

        }

    }

    public void allocateRegisters(){

        int[] precolored = getPrecoloredTemporaries();

        int k = 4;

        ColorGraph colorgraph = new ColorGraph(graph,k, precolored);

        colorgraph.color();

        int [] color= colorgraph.color;

        for(NasmInst inst : nasm.sectionText){

            replaceOperand(inst.destination, color);
            replaceOperand(inst.source, color);

        }

    }


    public void affiche(String baseFileName){
	String fileName;
	PrintStream out = System.out;

	if (baseFileName != null){
	    try {
		baseFileName = baseFileName;
		fileName = baseFileName + ".ig";
		out = new PrintStream(fileName);
	    }

	    catch (IOException e) {
		System.err.println("Error: " + e.getMessage());
	    }
	}

	for(int i = 0; i < regNb; i++){
	    Node n = this.int2Node[i];
	    out.print(n + " : ( ");
	    for(NodeList q=n.succ(); q!=null; q=q.tail) {
		out.print(q.head.toString());
		out.print(" ");
	    }
	    out.println(")");
	}
    }
}
	    
    

    
    
