package sto.security;
import java.util.HexFormat;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
public class PasswordService {
    public static String hash(char[] p,byte[] salt)throws Exception{
        return HexFormat.of().formatHex(SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(new PBEKeySpec(p,salt,120000,256)).getEncoded());
    }
    public static boolean verify(char[] p,String stored)throws Exception{
        String[] a=stored.split(":");
        return java.security.MessageDigest.isEqual(HexFormat.of().parseHex(a[1]),HexFormat.of().parseHex(hash(p,HexFormat.of().parseHex(a[0]))));
    }
}
