package fg;
import util.graph.*;
import nasm.*;
import util.intset.*;
import java.io.*;
import java.util.*;

public class FgSolution{
    int iterNum = 0;
    public Nasm nasm;
    Fg fg;
    public Map< NasmInst, IntSet> use;
    public Map< NasmInst, IntSet> def;
    public Map< NasmInst, IntSet> in;
    public Map< NasmInst, IntSet> out;
    
    public FgSolution(Nasm nasm, Fg fg){
	    this.nasm = nasm;
	    this.fg = fg;
	    this.use = new HashMap< NasmInst, IntSet>();
	    this.def = new HashMap< NasmInst, IntSet>();
	    this.in =  new HashMap< NasmInst, IntSet>();
	    this.out = new HashMap< NasmInst, IntSet>();

        initSets();
        initUseDef();

        calculInOut();
    }

    private void initSets(){


        int size = nasm.getTempCounter();

        for(NasmInst inst: nasm.sectionText){

            use.put(inst , new IntSet(size));

            def.put(inst, new IntSet(size));

            in.put(inst, new IntSet(size));

            out.put(inst, new IntSet(size));

        }

    }

    private void initUseDef(){

        for(NasmInst inst: nasm.sectionText){

            if(inst.destination != null) {

                if (inst.destUse || inst.destination instanceof NasmAddress) {

                    addopReg(inst.destination, use.get(inst));

                }

                if (inst.destDef && !(inst.destination instanceof NasmAddress)) {

                    addopReg(inst.destination, def.get(inst));

                }

            }

            if(inst.source != null) {

                if (inst.srcUse || inst.source instanceof NasmAddress) {

                    addopReg(inst.source, use.get(inst));

                }

                if (inst.srcDef && !(inst.source instanceof NasmAddress)) {

                    addopReg(inst.source, def.get(inst));

                }
            }

        }

    }

    private void addopReg (NasmOperand operand,IntSet set){

        if(operand instanceof NasmRegister){

            NasmRegister reg= (NasmRegister)operand;

            if (reg.isGeneralRegister()) set.add(reg.val);

        } else if (operand instanceof NasmAddress) {

            NasmAddress addr = (NasmAddress)operand;

            for (NasmRegister reg: addr.val.getRegisters()){

                if(reg.isGeneralRegister()) set.add(reg.val);

            }

        }

    }

    private IntSet calculeOut(NasmInst inst){

        IntSet resultat = new IntSet(nasm.getTempCounter());

        Node node = fg.inst2Node.get(inst);

        NodeList succ = node.succ();

        while (succ != null){

            NasmInst instSucc= fg.node2Inst.get(succ.head);

            resultat.union(in.get(instSucc));

            succ = succ.tail;

        }
        return resultat;

    }


    public void calculInOut(){

        boolean changement = true;

        while(changement){

            changement= false;

            iterNum++;

            for(NasmInst inst: nasm.sectionText){

                IntSet ancienIn = in.get(inst).copy();

                IntSet ancienOut = out.get(inst).copy();


                IntSet newOut = calculeOut(inst);
                out.put(inst, newOut);

                IntSet newIn = newOut.copy();
                newIn.minus(def.get(inst));

                newIn.union(use.get(inst));

                in.put(inst, newIn);

                if(!ancienIn.equal(newIn) ||  !ancienOut.equal(newOut)){

                    changement = true;

                }

            }

        }

    }
    
    public void affiche(String baseFileName){
	String fileName;
	PrintStream out = System.out;

	if (baseFileName != null){
	    try {
		baseFileName = baseFileName;
		fileName = baseFileName + ".fgs";
		out = new PrintStream(fileName);
	    }
	    
	    catch (IOException e) {
		System.err.println("Error: " + e.getMessage());
	    }
	}
	
	out.println("iter num = " + iterNum);
	for(NasmInst nasmInst : this.nasm.sectionText){
	    out.println("use = "+ this.use.get(nasmInst) + " def = "+ this.def.get(nasmInst) + "\tin = " + this.in.get(nasmInst) + "\t \tout = " + this.out.get(nasmInst) + "\t \t" + nasmInst);
	}
	
    }

}
