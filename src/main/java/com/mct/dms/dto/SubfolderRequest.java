package com.mct.dms.dto;


public class SubfolderRequest {
    private String name;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public SubfolderRequest(String name) {
        this.name = name;
    }

    @Override
    public String toString() {
        return "SubfolderRequest{" +
                "name='" + name + '\'' +
                '}';
    }
}
