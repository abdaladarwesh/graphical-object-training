package edu.ntg.backend.backend.framwork.database;


import java.lang.reflect.Method;

public class NTGField {
    private String name;
    private String dbName;
    // 1 is long 2 is string
    private int type;
    private Method setter;
    private Method getter;

    public Method getGetter() {
        return getter;
    }

    public void setGetter(Method getter) {
        this.getter = getter;
    }

    public Method getSetter() {
        return setter;
    }

    public void setSetter(Method setter) {
        this.setter = setter;
    }

    public NTGField(){}
    public NTGField(String name, String dbName, int type) {
        this.name = name;
        this.dbName = dbName;
        this.type = type;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDbName() {
        return dbName;
    }

    public void setDbName(String dbName) {
        this.dbName = dbName;
    }

    public int getType() {
        return type;
    }

    public void setType(int type) {
        this.type = type;
    }
}
