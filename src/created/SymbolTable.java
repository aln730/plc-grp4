
package created;

import java.util.*;


public class SymbolTable {
    public static Integer pass;
    public static String filePath;
    public static final HashMap<String, ClassInfo> classes = new HashMap<>();
    public static final HashMap<String,String> parsedClasses = new HashMap<>();

    public static class FunctionInfo {
        public final ArrayList<String> paramTypes;
        public final String returnType;
        public final String access;

        public FunctionInfo(ArrayList<String> paramTypes, String returnType, String access) {
            this.paramTypes = paramTypes;
            this.returnType = returnType;
            this.access = access;
        }
    }

    public static class ClassInfo {
        private ArrayList<String> sharedVars = new ArrayList<>();
        public ArrayList<String> varsForDelete = new ArrayList<>();


        private String className;
        public final HashMap<String, FunctionInfo> functions;
        private final ArrayList<String> includedClasses;
        public final HashMap<ArrayList<String>,String> constructors;
        private final ArrayList<HashMap<String, String>> scopes;


        public ClassInfo(String className) {
            this.className = className;
            functions = new HashMap<>();
            includedClasses = new ArrayList<>();
            includedClasses.add(className);
            constructors = new HashMap<>();
            scopes = new ArrayList<>();
        }
        public void clearClass() {
            functions.clear();
            constructors.clear();
            sharedVars.clear();
            varsForDelete.clear();
            includedClasses.clear();
            includedClasses.add(className);
            scopes.clear();
        }
        public void delPrivs() {
            for(String func:functions.keySet()) {
                if(functions.get(func).access != null && functions.get(func).access.equals("Closed")) {functions.remove(func);}
            }
            for(ArrayList<String> params:constructors.keySet()) {
                if(constructors.get(params).equals("Closed")) {
                    constructors.remove(params);
                }
            }
            for(String var:varsForDelete) {
                removeVar(var);
            }
            varsForDelete.clear();
        }
        public void delShared() {
            for(String func:functions.keySet()) {
                if(functions.get(func).access != null && functions.get(func).access.equals("Shared")) {functions.remove(func);}
            }
            for(ArrayList<String> params:constructors.keySet()) {
                if(constructors.get(params).equals("Shared")) {
                    constructors.remove(params);
                }
            }
            for(String var:sharedVars) {
                removeVar(var);
            }
            sharedVars.clear();
        }

        public void pushScope() {
            scopes.add(new HashMap<>());
        }

        public void popScope() {
            scopes.remove(scopes.size() - 1);
        }

        public void declare(String name, String type) {
            if (scopes.isEmpty()) {
                throw new IllegalStateException("No scope has been declared");
            }
            if (scopes.get(scopes.size() - 1).containsKey(name)) {
                throw new IllegalStateException("Variable has already been declared: " + name);
            }
            scopes.get(scopes.size() - 1).put(name, type);
        }

        public String typeOf(String name) {
            String type = null;
            for (int i = this.scopes.size() - 1; i >= 0; i--) {
                if (this.scopes.get(i).containsKey(name)) {
                    type = this.scopes.get(i).get(name);
                }
            }
            if(type != null) {return type;}
            throw new IllegalStateException("Type not found, variable has not been declared: " + name + "" + scopes);
        }


        public String getParentsType(String name) {
            if(classes.get(currParent) != null) {
                for (int i = classes.get(currParent).scopes.size() - 1; i >= 0; i--) {
                    if (classes.get(currParent).scopes.get(i).containsKey(name)) {
                        return classes.get(currParent).scopes.get(i).get(name);
                    }
                }
            }
            return null;
        }


        public String getIncludedType(String name) {
            for(String c:includedClasses) {
                if(classes.get(c) != null) {
                    for (int i = classes.get(c).scopes.size() - 1; i >= 0; i--) {
                        if (classes.get(c).scopes.get(i).containsKey(name)) {
                            return classes.get(c).scopes.get(i).get(name);
                        }
                    }
                }
            }
            return null;
        }

        public void removeVar(String name) {
            boolean removed = false;
            for (int i = scopes.size() - 1; i >= 0; i--) {
                if (scopes.get(i).containsKey(name)) {
                    scopes.remove(i).get(name);
                    removed = true;
                }
            }
            if(!removed) {
                throw new IllegalStateException("Variable has not been declared: " + name);
            }
        }
        public void addSharedVar(String var) {
            sharedVars.add(var);
        }
        public void addPrivateVar(String var) {
            varsForDelete.add(var);
        }

        public void addConstructor(ArrayList<String> types, String access) {
            constructors.put(types, access);
        }
        public ArrayList<ArrayList<String>> getConstructors() {
            ArrayList<ArrayList<String>> types = new ArrayList<>();
            for(ArrayList<String> params:this.constructors.keySet()) {
                types.add(params);
            }
            return types;
        }

        public void addFunction(String name, FunctionInfo info) {
            functions.put(name, info);
        }

        public FunctionInfo getFunctionName(String name) {
            FunctionInfo info = functions.get(name);
            return info;
        }


        public FunctionInfo getParentsFunc(String name) {
            FunctionInfo info = classes.get(currParent) != null? classes.get(currParent).functions.get(name):null;
            if(info != null && info.access != null && !info.access.equals("Closed")) {return info;}
            return null;
        }
        public FunctionInfo getIncludedFunc(String name) {
            for(String c:includedClasses) {
                FunctionInfo info = classes.get(c).functions.get(name);
                if(info != null && info.access.equals("Open")){
                    return info;
                }
            }
            return null;
        }


        public void addInclude(String c) {
            includedClasses.add(c);
        }
        public boolean isIncludedClass(String type) {
            return type != null && includedClasses.contains(type);
        }
    }

    private static String currReturn;
    private static String currClass;
    private static String currParent = "Object";


    public static void reset() {
        if(classes.get(currClass) != null){classes.get(currClass).clearClass();};
        currReturn = null;
        currClass = null;

    }

    public static void pushScope() {
        classes.get(currClass).pushScope();    
    }

    public static void popScope() {
        classes.get(currClass).popScope();
    }

    public static void declare(String name, String type, String access) {
        classes.get(currClass).declare(name, type);
        if(access != null && access.equals("Shared")) {
            classes.get(currClass).addSharedVar(name);
        }
        else if(access != null && access.equals("Closed")) {
            classes.get(currClass).addPrivateVar(name);
        }
    }

    public static String typeOf(String name) {
        return classes.get(currClass).typeOf(name);
    }


    public static void addFunction(String name, FunctionInfo info) {
        classes.get(currClass).addFunction(name,info);
    }

    public static FunctionInfo getFunctionName(String name) {
        return classes.get(currClass).getFunctionName(name);
    }

    public static void setCurrReturn(String type) {
        currReturn = type;
    }

    public static String getCurrReturn() {
        return currReturn;
    }

    public static void setCurrClass(String c) {
        currClass = c;
        classes.putIfAbsent(currClass,new ClassInfo(currClass));
    }


    public static void setCurrParent(String p) {
        currParent = p;
    }

    public static String getParent() {
        return currParent;
    }

    public static String getFilePath(String n) {
        return parsedClasses.get(n);
    }

    public static void addPath(String c, String p) {
        parsedClasses.put(c,p);
    }

    public static String getCurrClass() {
        return currClass;
    }

    public static void addInclude(String c) {
        classes.get(currClass).addInclude(c);
    }

    public static boolean isIncludedClass(String type) {
        return type != null && classes.get(currClass).isIncludedClass(type);
    }

    public static boolean canDeferTypeMismatch(String type1, String type2) {
    if (isBuiltin(type1) || isBuiltin(type2)) {
        return false;
    }
    return isIncludedClass(type1) || isIncludedClass(type2);
    }

    private static boolean isBuiltin(String type) {
    return "Integer".equals(type) || "Double".equals(type) || "String".equals(type)
            || "Bool".equals(type) || "Boolean".equals(type) || "List".equals(type);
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
                return type.equals(currClass) || isIncludedClass(type);
        }
    }

    public static void addConstructor(String access,ArrayList<String> types) {
        classes.get(currClass).addConstructor(types,access);

    }

    public static ArrayList<ArrayList<String>> getConstructors(String c) {
        return classes.get(c).getConstructors();
    }

    public static void removePrivate() {
        classes.get(currClass).delPrivs();
    }
    public static void removeShared() {
            classes.get(currClass).delShared();
    }
}
