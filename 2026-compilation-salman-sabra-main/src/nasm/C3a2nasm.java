package nasm;
import java.util.*;
import ts.*;
import c3a.*;

public class C3a2nasm implements C3aVisitor <NasmOperand> {
    private C3a c3a;
    private Nasm nasm;
    private Ts tableGlobale;
    private TsItemFct currentFct;
    private NasmRegister esp;
    private NasmRegister ebp;


    public C3a2nasm(C3a c3a, Ts tableGlobale){
        this.c3a = c3a;
        nasm = new Nasm(tableGlobale);
        nasm.setTempCounter(c3a.getTempCounter());

        this.tableGlobale = tableGlobale;
        this.currentFct = null;
        esp = new NasmRegister(-1);
        esp.colorRegister(Nasm.REG_ESP);

        ebp = new NasmRegister(-1);
        ebp.colorRegister(Nasm.REG_EBP);
    }

    public Nasm getNasm(){return nasm;}

    public NasmOperand getLabelFromC3aInst(C3aInst inst){
        return (inst.label != null) ? inst.label.accept(this) : null;
    }

    public NasmOperand visit(C3a c3a){

        for(C3aInst inst: c3a.listeInst){

            inst.accept(this);

        }

        return null;

    }

    public NasmOperand visit(C3aInstAdd inst){

        NasmOperand label = getLabelFromC3aInst(inst);

        NasmOperand op1 = inst.op1.accept(this);

        NasmOperand op2 = inst.op2.accept(this);

        NasmOperand dest = inst.result.accept(this);

        nasm.ajouteInst(new NasmMov(label, dest,op1,""));

        nasm.ajouteInst(new NasmAdd(null, dest, op2,""));

        return null;

    }

    public NasmOperand visit(C3aInstCall inst){

        NasmOperand label = getLabelFromC3aInst(inst);

        NasmOperand fonction = inst.op1.accept(this);

        nasm.ajouteInst(new NasmSub(label, esp, new NasmConstant(4),""));

        nasm.ajouteInst(new NasmCall(null, fonction, ""));

//        if(nbArgs != 0){
//
//            nasm.ajouteInst(new NasmAdd(null, esp, new NasmConstant(nbArgs *4),""));
//
//        }
//
//        if(inst.result != null){
//
//            NasmRegister eax = nasm.newEaxRegister();
//            nasm.ajouteInst(new NasmMov(null, inst.result.accept(this), eax, ""));
//
//        }

        if(inst.result != null){

            NasmOperand result = inst.result.accept(this);

            nasm.ajouteInst(new NasmPop(null, result,""));

        }else{

            nasm.ajouteInst(new NasmAdd(null, esp, new NasmConstant(4),""));

        }

        int nbArgs = inst.op1.val.getNbArgs();

        if(nbArgs>0){

            nasm.ajouteInst(new NasmAdd(null, esp, new NasmConstant(nbArgs *4),""));

        }

        return null;

    }

    public NasmOperand visit(C3aInstFBegin inst){

        currentFct = inst.val;

        NasmOperand label = new NasmLabel(currentFct.identif);


        int taillevarloc = currentFct.getTable().getAdrVarCourante()*4;

        nasm.ajouteInst(new NasmPush(label, ebp, ""));

        nasm.ajouteInst(new NasmMov(null,ebp, esp,""));

        if(taillevarloc > 0){

            nasm.ajouteInst(new NasmSub(null, esp, new NasmConstant(taillevarloc), ""));

        }

        return null;

    }

    public NasmOperand visit(C3aInst inst){return null;}

    public NasmOperand visit(C3aInstJumpIfLess inst){

        NasmOperand label = getLabelFromC3aInst(inst);

        NasmOperand op1 = inst.op1.accept(this);

        NasmOperand op2 = inst.op2.accept(this);

        NasmOperand dest = inst.result.accept(this);

        nasm.ajouteInst(new NasmCmp(label, op1, op2,""));

        nasm.ajouteInst(new NasmJl(null, dest,""));

        return null;

    }

    public NasmOperand visit(C3aInstMult inst){

        NasmOperand label = getLabelFromC3aInst(inst);

        NasmOperand op1 = inst.op1.accept(this);

        NasmOperand op2 = inst.op2.accept(this);

        NasmOperand dest = inst.result.accept(this);

        NasmRegister eax = nasm.newRegister();

        eax.colorRegister(Nasm.REG_EAX);

        nasm.ajouteInst(new NasmMov(label, eax,op1,""));

        nasm.ajouteInst(new NasmMul(null, eax, op2,""));

        nasm.ajouteInst(new NasmMov(null, dest, eax,""));

        return null;

    }

    //CM
    public NasmOperand visit(C3aInstRead inst){

        NasmRegister eax = nasm.newRegister();

        eax.colorRegister(Nasm.REG_EAX);

        nasm.ajouteInst(new NasmMov (getLabelFromC3aInst(inst),
                eax,
                new NasmLabel("sinput"), ""));

        nasm.ajouteInst(new NasmCall(null,
                new NasmLabel("readline"), ""));

        nasm.ajouteInst(new NasmCall(null,
                new NasmLabel("atoi"), ""));

        nasm.ajouteInst(new NasmMov (null,
                inst.result.accept(this),
                eax , ""));

        return null;

    }

    public NasmOperand visit(C3aInstSub inst){

        NasmOperand label = getLabelFromC3aInst(inst);

        NasmOperand op1 = inst.op1.accept(this);

        NasmOperand op2 = inst.op2.accept(this);

        NasmOperand dest = inst.result.accept(this);

        nasm.ajouteInst(new NasmMov(label, dest,op1,""));

        nasm.ajouteInst(new NasmSub(null, dest, op2,""));

        return null;

    }

    public NasmOperand visit(C3aInstAffect inst){

        NasmOperand op1 = inst.op1.accept(this);

        NasmOperand destination = inst.result.accept(this);

        nasm.ajouteInst(new NasmMov(getLabelFromC3aInst(inst),destination,op1,""));

        return null;

    }

    public NasmOperand visit(C3aInstDiv inst){

        NasmOperand label = getLabelFromC3aInst(inst);

        NasmOperand op1 = inst.op1.accept(this);

        NasmOperand op2 = inst.op2.accept(this);

        NasmOperand dest = inst.result.accept(this);

        NasmRegister eax = nasm.newEaxRegister();

        NasmRegister edx =  nasm.newEdxRegister();

        NasmRegister regDiv = nasm.newRegister();

        nasm.ajouteInst(new NasmMov(label, eax,op1,""));

        nasm.ajouteInst(new NasmMov(null, edx, new NasmConstant(0),""));

        nasm.ajouteInst(new NasmMov(null, regDiv, op2,""));

        nasm.ajouteInst(new NasmDiv(null, regDiv,""));

        nasm.ajouteInst(new NasmMov(null, dest, eax,""));

        return null;

    }


    public NasmOperand visit(C3aInstFEnd inst){

        NasmOperand label = getLabelFromC3aInst(inst);

        nasm.ajouteInst(new NasmMov(label, esp, ebp, ""));

        nasm.ajouteInst(new NasmPop(null, ebp,""));

        nasm.ajouteInst(new NasmRet(null,""));

        return null;

    }

    public NasmOperand visit(C3aInstJumpIfEqual inst){

        NasmOperand label = getLabelFromC3aInst(inst);

        NasmOperand op1 = inst.op1.accept(this);

        NasmOperand op2 = inst.op2.accept(this);

        NasmOperand destination = inst.result.accept(this);

        nasm.ajouteInst(new NasmCmp(label,op1,op2,""));

        nasm.ajouteInst(new NasmJe(null, destination,""));

        return null;

    }

    public NasmOperand visit(C3aInstJumpIfNotEqual inst){

        NasmOperand label = getLabelFromC3aInst(inst);

        NasmOperand op1 = inst.op1.accept(this);

        NasmOperand op2 = inst.op2.accept(this);

        NasmOperand destination = inst.result.accept(this);

        nasm.ajouteInst(new NasmCmp(label,op1,op2,""));

        nasm.ajouteInst(new NasmJne(null, destination,""));

        return null;

    }

    public NasmOperand visit(C3aInstJump inst){

        NasmOperand label = getLabelFromC3aInst(inst);

        NasmOperand destination = inst.result.accept(this);

        nasm.ajouteInst(new NasmJmp(label, destination,""));

        return null;

    }

    public NasmOperand visit(C3aInstParam inst){

        NasmOperand label = getLabelFromC3aInst(inst);

        NasmOperand op = inst.op1.accept(this);

        nasm.ajouteInst(new NasmPush(label, op,""));

        return null;

    }

    public NasmOperand visit(C3aInstReturn inst){

        NasmOperand label = getLabelFromC3aInst(inst);

        if(inst.op1 != null) {

            NasmOperand op = inst.op1.accept(this);

            NasmAddress adrRetour = new NasmAddress(new NasmExpPlus(ebp, new NasmConstant(8)), NasmSize.DWORD);

            nasm.ajouteInst(new NasmMov(label, adrRetour, op ,""));

        }

        return null;

    }

    //CM
    public NasmOperand visit(C3aInstWrite inst){

        NasmRegister eax = nasm.newRegister();

        eax.colorRegister(Nasm.REG_EAX);

        nasm.ajouteInst(new NasmMov (getLabelFromC3aInst(inst),
                eax,
                inst.op1.accept(this), ""));

        nasm.ajouteInst(new NasmCall(null,
                new NasmLabel("iprintLF"), ""));

        return null;

    }

    public NasmOperand visit(C3aInstStop inst){

        NasmOperand label = getLabelFromC3aInst(inst);

        NasmRegister eax = nasm.newRegister();

        eax.colorRegister(Nasm.REG_EAX);

        NasmRegister ebx = nasm.newRegister();

        ebx.colorRegister(Nasm.REG_EBX);

        nasm.ajouteInst(new NasmMov(label, eax, new NasmConstant(1),""));

        nasm.ajouteInst(new NasmMov(null, ebx, new NasmConstant(0),""));

        nasm.ajouteInst(new NasmInt(null, ""));

        return null;

    }

    public NasmOperand visit(C3aConstant oper){

        return new NasmConstant(oper.val);

    }

    public NasmOperand visit(C3aBooleanConstant oper){

        if(oper.val){

            return new NasmConstant(1);

        }else {

            return new NasmConstant(0);

        }

    }

    public NasmOperand visit(C3aLabel oper){

        return new NasmLabel("l"+ oper.number);

    }

    public NasmOperand visit(C3aTemp oper){

        return new NasmRegister(oper.num);

    }

    /*public NasmOperand visit(C3aVar oper){

        TsItemVar item = oper.item;

        if(oper.index ==null){

            if(item.portee == tableGlobale){

                return new NasmAddress(new NasmLabel(item.identif), NasmSize.DWORD);

            }

            if(item.isParam) {

                int tailleArgs = currentFct.getTable().getAdrArgCourante();
                int offset = 8 + tailleArgs - item.adresse;

                return new NasmAddress(new NasmExpPlus(ebp, new NasmConstant(offset)), NasmSize.DWORD);

            }else{

                int offset = 4+ item.adresse;

                return new NasmAddress(new NasmExpMinus(ebp, new NasmConstant(offset)), NasmSize.DWORD);


            }

        }else{

            NasmRegister register = nasm.newRegister();

            NasmOperand index = oper.index.accept(this);

            nasm.ajouteInst(new NasmMov(null, register, index, ""));

            nasm.ajouteInst(new NasmMul(null,register, new NasmConstant(4),""));

            if(item.portee == tableGlobale){

                return new NasmAddress(new NasmExpPlus(new NasmLabel(item.identif),register), NasmSize.DWORD);

            } else if (item.isParam) {

                int tailleArgs = currentFct.getTable().getAdrArgCourante();

                int offset = 8 + tailleArgs - item.adresse;

                return new NasmAddress(new NasmExpPlus(new NasmExpPlus(ebp, new NasmConstant(offset)),register), NasmSize.DWORD);

            }else {

                int offset = 4+ item.adresse;

                return new NasmAddress(new NasmExpPlus(new NasmExpMinus(ebp, new NasmConstant(offset)),register), NasmSize.DWORD);

            }

        }

    }*/

    public NasmOperand visit(C3aVar oper){

        TsItemVar item = oper.item;

        if(oper.index != null){

            NasmOperand index = oper.index.accept(this);

            NasmRegister register = nasm.newRegister();

            nasm.ajouteInst(new NasmMov(null, register, index, ""));

            nasm.ajouteInst(new NasmMul(null, register, new NasmConstant(4),""));

            NasmLabel var = new NasmLabel(item.identif);

            return new NasmAddress(new NasmExpPlus(var,register), NasmSize.DWORD);

        }
        if(item.portee == tableGlobale){

            return new NasmAddress(new NasmLabel(item.identif), NasmSize.DWORD);

        } else if (item.isParam) {

            int args = currentFct.getTable().getAdrArgCourante();

            int offset = 8 + args- item.adresse;

            return new NasmAddress(new NasmExpPlus(ebp, new NasmConstant(offset)),NasmSize.DWORD);

        }else{

            int local = 4+ item.adresse;

            return new NasmAddress(new NasmExpMinus(ebp, new NasmConstant(local)),NasmSize.DWORD);

        }

    }

    public NasmOperand visit(C3aFunction oper){

        return new NasmLabel(oper.val.identif);

    }

}