package edu.ntg.backend.backend.dto;

import edu.ntg.backend.backend.framwork.database.NTGColumn;
import edu.ntg.backend.backend.framwork.database.NTGTable;

@NTGTable(name = "departments")
public class Department {

    @NTGColumn
    private long id;
    @NTGColumn
    private String name;
    @NTGColumn
    private String Loc;

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getLoc() {
        return Loc;
    }

    public void setLoc(String loc) {
        Loc = loc;
    }
}
