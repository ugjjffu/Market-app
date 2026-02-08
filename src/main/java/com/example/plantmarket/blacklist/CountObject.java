package com.example.plantmarket.blacklist;

import lombok.Data;
import org.nlpcn.commons.lang.occurrence.Count;

@Data
public class CountObject {
    String method;
    String ip;
    Integer second;
    Integer count;
    String key;
    String value;
    public CountObject(){

    }
    public CountObject(String method,String ip,Integer second, Integer count){
        this.method=method;
        this.ip=ip;
        this.second=second;
        this.count=count;
        setKey(method,ip);
        setValue(second,count);
    }
    public String setKey(String method,String ip){
        this.method=method;
        this.ip=ip;
        this.key=method+"-"+ip;
        return this.key;
    }
    public String getKey(String method,String ip){
        return method+"-"+ip;
    }
    public String setValue(Integer second,Integer count){
        this.second=second;
        this.count=count;
        this.value=second+"-"+count;
        return this.value;
    }
    public String getValue(String method,String ip){
        return method+"-"+ip;
    }
    public Integer incr(){
        return ++this.count;
    }
}
