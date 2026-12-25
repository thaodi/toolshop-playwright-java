package com.toolshop.data;

import java.util.List;

public record CompareData(String id, List<String> keywords, String selectionRule, int maxProducts){
    @Override
    public String toString(){
        return id;
    }
}
