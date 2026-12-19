package sto.service;
import java.util.*;
public class CartService {
    public final Map<Integer,Integer> items=new LinkedHashMap<>();
    public static int quantity(String s){
        int n=Integer.parseInt(s);
        if(n<1||n>100)throw new IllegalArgumentException("Количество: от 1 до 100");
        return n;
    }
}
