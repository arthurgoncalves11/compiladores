package compilador;

import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.Stack;

public class Semantico implements Constants {

   // registros semanticos
   private StringBuilder        codigoObjeto       = new StringBuilder();
   private Stack<String>        pilhaTipos         = new Stack<>();
   private Stack<String>        pilhaRotulos       = new Stack<>();
   private Stack<String>        pilhaVetores       = new Stack<>();
   private Map<String, Integer> tabelaSimbolos     = new LinkedHashMap<>(); // mantem a ordem de declaracao
   private Set<String>          identificadoresUsados = new HashSet<>();
   private String               operadorRelacional = "";
   private String               identificador      = "";
   private int                  contadorRotulos    = 0;

   public void executeAction(int action, Token token) throws SemanticError {
      System.out.println("Acao #"+action+", Token: "+token);

      switch (action) {
         case 101: acao101(); break;
         case 102: acao102(token); break;
         case 103: acao103(token); break;
         case 104: acao104(); break;
         case 105: acao105(token); break;
         case 106: acao106(); break;
         case 107: acao107(); break;
         case 108: acao108(); break;
         case 109: acao109(); break;
         case 110: acao110(token); break;
         case 111: acao111(); break;
         case 112: acao112(); break;
         case 113: acao113(); break;
         case 114: acao114(token); break;
         case 115: acao115(); break;
         case 116: acao116(token); break;
         case 117: acao117(); break;
         case 118: acao118(); break;
         case 119: acao119(); break;
         case 120: acao120(); break;
         case 121: acao121(token); break;
         case 122: acao122(); break;
         case 123: acao123(); break;
         case 124: acao124(); break;
         case 125: acao125(); break;
         case 126: acao126(); break;
         case 127: acao127(token); break;
         case 128: acao128(token); break;
         case 129: acao129(token); break;
         case 130: acao130(token); break;
         case 131: acao131(); break;
         case 132: acao132(); break;
         case 133: acao133(); break;
         case 134: acao134(); break;
         default:  throw new SemanticError("Acao semantica nao implementada: " + action);
      }
   }

   // ---------------------------------------------------------------- programa

   private void acao101() {
      codigoObjeto.append(".assembly extern mscorlib {}\n");
      codigoObjeto.append(".assembly _codigo_objeto{}\n");
      codigoObjeto.append(".module _codigo_objeto.exe\n");
      codigoObjeto.append("\n");
      codigoObjeto.append(".class public _codigo_objeto{\n");
      codigoObjeto.append(".method static public void _principal(){\n");
      codigoObjeto.append(".entrypoint\n");
   }

   private void acao102(Token token) throws SemanticError {
      // verificacao semantica 01: todo identificador declarado deve ser usado
      // no lado esquerdo de uma atribuicao ou em um comando de entrada
      for (String id : tabelaSimbolos.keySet()) {
         if (!identificadoresUsados.contains(id)) {
            throw new SemanticError(id + " identificador declarado, não utilizado", token.getPosition());
         }
      }

      codigoObjeto.append("ret\n");
      codigoObjeto.append("}\n");
      codigoObjeto.append("}");
   }

   // ---------------------------------------------------------------- declaracao

   private void acao103(Token token) {
      identificador = token.getLexeme();
   }

   private void acao104() {
      tabelaSimbolos.put(identificador, 0);
      codigoObjeto.append(".locals (" + tipoDe(identificador) + " " + identificador + ")\n");
   }

   private void acao105(Token token) {
      int tamanho = Integer.parseInt(token.getLexeme());
      tabelaSimbolos.put(identificador, tamanho);
      codigoObjeto.append(".locals (" + tipoDe(identificador) + "[] " + identificador + ")\n");
      codigoObjeto.append("ldc.i4 " + tamanho + "\n");
      codigoObjeto.append("newarr [mscorlib]" + classeDe(identificador) + "\n");
      codigoObjeto.append("stloc " + identificador + "\n");
   }

   // ---------------------------------------------------------------- atribuicao / entrada

   private void acao106() {
      identificadoresUsados.add(identificador);
      pilhaTipos.pop();
      if ("int64".equals(tipoDe(identificador))) {
         codigoObjeto.append("conv.i8\n");
      }
      armazenar(identificador);
   }

   private void acao107() {
      codigoObjeto.append("ldloc " + identificador + "\n");
   }

   private void acao134() {
      pilhaTipos.pop();
      codigoObjeto.append("conv.i4\n");
   }

   private void acao108() {
      identificadoresUsados.add(identificador);
      String tipo = tipoDe(identificador);
      codigoObjeto.append("call string [mscorlib]System.Console::ReadLine()\n");
      if (!"string".equals(tipo)) {
         codigoObjeto.append("call " + tipo + " [mscorlib]" + classeDe(identificador) + "::Parse(string)\n");
      }
      armazenar(identificador);
   }

   // ---------------------------------------------------------------- saida

   private void acao109() {
      String tipo = pilhaTipos.pop();
      if ("int64".equals(tipo)) {
         codigoObjeto.append("conv.i8\n");
      }
      codigoObjeto.append("call void [mscorlib]System.Console::Write(" + tipo + ")\n");
   }

   // ---------------------------------------------------------------- selecao

   private void acao110(Token token) {
      pilhaTipos.pop();
      String rotulo = novoRotulo();
      codigoObjeto.append(desvioCondicional(token) + " " + rotulo + "\n");
      pilhaRotulos.push(rotulo);
   }

   private void acao111() {
      codigoObjeto.append(pilhaRotulos.pop() + ":\n");
   }

   private void acao112() {
      String rotuloFim = novoRotulo();
      codigoObjeto.append("br " + rotuloFim + "\n");
      codigoObjeto.append(pilhaRotulos.pop() + ":\n");
      pilhaRotulos.push(rotuloFim);
   }

   // ---------------------------------------------------------------- repeticao

   private void acao113() {
      String rotuloInicio = novoRotulo();
      codigoObjeto.append(rotuloInicio + ":\n");
      pilhaRotulos.push(rotuloInicio);
   }

   private void acao114(Token token) {
      pilhaTipos.pop();
      String rotuloFim = novoRotulo();
      codigoObjeto.append(desvioCondicional(token) + " " + rotuloFim + "\n");
      pilhaRotulos.push(rotuloFim);
   }

   private void acao115() {
      String rotuloFim = pilhaRotulos.pop();
      String rotuloInicio = pilhaRotulos.pop();
      codigoObjeto.append("br " + rotuloInicio + "\n");
      codigoObjeto.append(rotuloFim + ":\n");
   }

   // ---------------------------------------------------------------- expressoes logicas

   private void acao116(Token token) throws SemanticError {
      String tipo1 = pilhaTipos.pop();
      String tipo2 = pilhaTipos.pop();
      if (!"bool".equals(tipo1) || !"bool".equals(tipo2)) {
         throw new SemanticError("tipos incompatíveis em operador lógico and", token.getPosition());
      }
      pilhaTipos.push("bool");
      codigoObjeto.append("and\n");
   }

   private void acao117() {
      pilhaTipos.pop();
      pilhaTipos.pop();
      pilhaTipos.push("bool");
      codigoObjeto.append("or\n");
   }

   private void acao118() {
      pilhaTipos.push("bool");
      codigoObjeto.append("ldc.i4.1\n");
   }

   private void acao119() {
      pilhaTipos.push("bool");
      codigoObjeto.append("ldc.i4.0\n");
   }

   private void acao120() {
      pilhaTipos.pop();
      pilhaTipos.push("bool");
      codigoObjeto.append("ldc.i4.1\n");
      codigoObjeto.append("xor\n");
   }

   // ---------------------------------------------------------------- expressoes relacionais

   private void acao121(Token token) {
      operadorRelacional = token.getLexeme();
   }

   private void acao122() {
      String tipo1 = pilhaTipos.pop();
      pilhaTipos.pop();
      pilhaTipos.push("bool");

      if ("string".equals(tipo1)) {
         switch (operadorRelacional) {
            case "=":
               codigoObjeto.append("call bool [mscorlib]System.String::op_Equality(string, string)\n");
               break;
            case "<>":
               codigoObjeto.append("call bool [mscorlib]System.String::op_Inequality(string, string)\n");
               break;
            case "<":
               codigoObjeto.append("call int32 [mscorlib]System.String::Compare(string, string)\n");
               codigoObjeto.append("ldc.i4.0\n");
               codigoObjeto.append("clt\n");
               break;
            case ">":
               codigoObjeto.append("call int32 [mscorlib]System.String::Compare(string, string)\n");
               codigoObjeto.append("ldc.i4.0\n");
               codigoObjeto.append("cgt\n");
               break;
         }
      } else {
         switch (operadorRelacional) {
            case "=":
               codigoObjeto.append("ceq\n");
               break;
            case "<>":
               codigoObjeto.append("ceq\n");
               codigoObjeto.append("ldc.i4.0\n");
               codigoObjeto.append("ceq\n");
               break;
            case "<":
               codigoObjeto.append("clt\n");
               break;
            case ">":
               codigoObjeto.append("cgt\n");
               break;
         }
      }
   }

   // ---------------------------------------------------------------- expressoes aritmeticas

   private void acao123() {
      pilhaTipos.push(tipoAritmetico(pilhaTipos.pop(), pilhaTipos.pop()));
      codigoObjeto.append("add\n");
   }

   private void acao124() {
      pilhaTipos.push(tipoAritmetico(pilhaTipos.pop(), pilhaTipos.pop()));
      codigoObjeto.append("sub\n");
   }

   private void acao125() {
      pilhaTipos.push(tipoAritmetico(pilhaTipos.pop(), pilhaTipos.pop()));
      codigoObjeto.append("mul\n");
   }

   private void acao126() {
      pilhaTipos.pop();
      pilhaTipos.pop();
      pilhaTipos.push("float64");
      codigoObjeto.append("div\n");
   }

   private void acao131() {
      // + unario: tipo nao muda, nao gera codigo
      pilhaTipos.push(pilhaTipos.pop());
   }

   private void acao132() {
      pilhaTipos.push(pilhaTipos.pop());
      codigoObjeto.append("ldc.i8 -1\n");
      codigoObjeto.append("conv.r8\n");
      codigoObjeto.append("mul\n");
   }

   // ---------------------------------------------------------------- fatores

   private void acao127(Token token) {
      String id = token.getLexeme();
      codigoObjeto.append("ldloc " + id + "\n");

      if (ehVetor(id)) {
         // o elemento sera carregado na acao #133, depois do indice
         pilhaVetores.push(id);
      } else {
         String tipo = tipoDe(id);
         pilhaTipos.push(tipo);
         if ("int64".equals(tipo)) {
            codigoObjeto.append("conv.r8\n");
         }
      }
   }

   private void acao133() {
      pilhaTipos.pop();
      codigoObjeto.append("conv.i4\n");

      String id = pilhaVetores.pop();
      String tipo = tipoDe(id);
      codigoObjeto.append(ldelem(tipo) + "\n");
      pilhaTipos.push(tipo);
      if ("int64".equals(tipo)) {
         codigoObjeto.append("conv.r8\n");
      }
   }

   private void acao128(Token token) {
      pilhaTipos.push("int64");
      codigoObjeto.append("ldc.i8 " + token.getLexeme() + "\n");
      codigoObjeto.append("conv.r8\n");
   }

   private void acao129(Token token) {
      pilhaTipos.push("float64");
      codigoObjeto.append("ldc.r8 " + token.getLexeme().replace(',', '.') + "\n");
   }

   private void acao130(Token token) {
      pilhaTipos.push("string");
      codigoObjeto.append("ldstr " + token.getLexeme() + "\n");
   }

   // ---------------------------------------------------------------- auxiliares

   private String novoRotulo() {
      contadorRotulos++;
      return "L" + contadorRotulos;
   }

   /** isTrueDo: desvia quando a expressao for falsa; isFalseDo: desvia quando for verdadeira. */
   private String desvioCondicional(Token token) {
      return token.getId() == t_istruedo ? "brfalse" : "brtrue";
   }

   private boolean ehVetor(String id) {
      Integer tamanho = tabelaSimbolos.get(id);
      return tamanho != null && tamanho > 0;
   }

   private void armazenar(String id) {
      if (ehVetor(id)) {
         codigoObjeto.append(stelem(tipoDe(id)) + "\n");
      } else {
         codigoObjeto.append("stloc " + id + "\n");
      }
   }

   private String tipoAritmetico(String tipo1, String tipo2) {
      return "int64".equals(tipo1) && "int64".equals(tipo2) ? "int64" : "float64";
   }

   private String tipoDe(String id) {
      if (id.startsWith("i_")) return "int64";
      if (id.startsWith("f_")) return "float64";
      if (id.startsWith("s_")) return "string";
      return "bool";
   }

   private String classeDe(String id) {
      switch (tipoDe(id)) {
         case "int64":   return "System.Int64";
         case "float64": return "System.Double";
         case "string":  return "System.String";
         default:        return "System.Boolean";
      }
   }

   private String ldelem(String tipo) {
      switch (tipo) {
         case "int64":   return "ldelem.i8";
         case "float64": return "ldelem.r8";
         case "string":  return "ldelem.ref";
         default:        return "ldelem.u1";
      }
   }

   private String stelem(String tipo) {
      switch (tipo) {
         case "int64":   return "stelem.i8";
         case "float64": return "stelem.r8";
         case "string":  return "stelem.ref";
         default:        return "stelem.i1";
      }
   }

   public String getCodigoObjeto() {
      return codigoObjeto.toString();
   }
}
