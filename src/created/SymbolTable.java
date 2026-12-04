
package created;

import java.util.*;


public class SymbolTable {
    public static Integer pass;
    public static String filePath;
    private static final ArrayList<HashMap<String, String>> scopes = new ArrayList<>();

    public static class FunctionInfo {
        public final ArrayList<String> paramTypes;
        public final String returnType;

        public FunctionInfo(ArrayList<String> paramTypes, String returnType) {
            this.paramTypes = paramTypes;
            this.returnType = returnType;
        }
    }
    public static ArrayList<String> varsForDelete = new ArrayList<>();
    public static ArrayList<String> funcsForDelete = new ArrayList<>();
    public static ArrayList<String> constsForDelete = new ArrayList<>();
    public static final HashMap<String,String> sharedVars = new HashMap<>();
    public static final HashMap<String,String> sharedFuncs = new HashMap<>();
    public static final HashMap<String,String> sharedConsts = new HashMap<>();


    private static String currReturn;
    private static String currClass;
    private static String currParent = "Object";

    private static final HashMap<String, FunctionInfo> functions = new HashMap<>();
    public static final HashMap<String,String> parsedClasses = new HashMap<>();
    private static final HashSet<String> includedClasses = new HashSet<>();
    private static final LinkedHashMap<String,ArrayList<String>> constructors = new LinkedHashMap<>();

    public static void reset() {
        scopes.clear();
        currReturn = null;
        currClass = null;
        functions.clear();
        constructors.clear();
        includedClasses.clear();
    }

    public static void pushScope() {
        scopes.add(new HashMap<>());
    }

    public static void popScope() {
        scopes.remove(scopes.size() - 1);
    }

    public static void declare(String name, String type) {
        if (scopes.isEmpty()) {
            throw new IllegalStateException("No scope has been declared");
        }
        if (scopes.get(scopes.size() - 1).containsKey(name)) {
            throw new IllegalStateException("Variable has already been declared: " + name);
        }
        scopes.get(scopes.size() - 1).put(name, type);
    }

    public static String typeOf(String name) {
        for (int i = scopes.size() - 1; i >= 0; i--) {
            if (scopes.get(i).containsKey(name)) {
                return scopes.get(i).get(name);
            }
        }
        throw new IllegalStateException("Variable has not been declared: " + name);
    }
    public static void removeVar(String name) {
        for (int i = scopes.size() - 1; i >= 0; i--) {
            if (scopes.get(i).containsKey(name)) {
                 scopes.remove(i).get(name);
            }
        }
        throw new IllegalStateException("Variable has not been declared: " + name);
    }

    public static void addFunction(String name, FunctionInfo info) {
        functions.put(name, info);
    }
    public static void removeFunction(String name) {
        functions.remove(name);
    }

    public static FunctionInfo getFunctionName(String name) {
        return functions.get(name);
    }

    public static void setCurrReturn(String type) {
        currReturn = type;
    }

    public static String getCurrReturn() {
        return currReturn;
    }

    public static void setCurrClass(String c) {
        currClass = c;
        // if(pass == 1) {
        //     addPath(c,filePath);
        // }
    }


    public static void setCurrParent(String p) {
        if(!p.equals("Object")) {
            currParent = p;
        }
    }

    public static String getParent() {
        return currParent;
    }

    public static String getFilePath(String n) {
        return parsedClasses.get(n);
    }

    public static String getCurrClass() {
        return currClass;
    }

    public static void addInclude(String c) {
        includedClasses.add(c);
    }
    public static void addPath(String c, String p) {
        parsedClasses.put(c,p);
    }

    public static boolean isIncludedClass(String type) {
        return type != null && includedClasses.contains(type);
    }

    public static boolean canDeferTypeMismatch(String type1, String type2) {
        return isIncludedClass(type1) || isIncludedClass(type2);
    }

    public static boolean isKnownClass(String type) {
        if (type == null) return false;
        switch (type) {
            case "Integer":
            case "Double":
            case "String":
            case "Bool":
            case "Boolean":
            case "List":
                return true;
            default:
                return type.equals(currClass) || includedClasses.contains(type);
        }
    }

    public static void addConstructor(String name,ArrayList<String> types) {
        constructors.put(name,types);
    }
    public static void removeConstructor(String name) {
        constructors.remove(name);
    }

    public static ArrayList<ArrayList<String>> getConstructors() {
        ArrayList<ArrayList<String>> types = new ArrayList<>();
        for(String cnst :constructors.sequencedKeySet()) {
            types.add(constructors.get(cnst));
        }
        return types;
    }
}