package com.example.plantmarket.Utils;
import javax.crypto.Cipher;
import java.security.*;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;

public class RsaUtil {
    private static final String RSA_KEY_ALGORITHM = "RSA";

    //标准签名算法名称
    private static final String RSA_SIGNATURE_ALGORITHM = "SHA1withRSA";
    private static final String RSA2_SIGNATURE_ALGORITHM = "SHA256withRSA";

    //RSA密钥长度,默认密钥长度是1024,密钥长度必须是64的倍数，在512到65536位之间,不管是RSA还是RSA2长度推荐使用2048
    private static final int KEY_SIZE = 2048;

    public static final String PUBLIC_KEY = "MIIBIjANBgkqhkiG9w0BAQEFAAOCAQ8AMIIBCgKCAQEA3dA2+lZR0i6qRkZk9j4C6oPS0YopIn16U7R3a3ftYSft0X4I8GbGeh68R6McR7rw63HQzEDleBPjbP6l0N5xfFrwzNNMGYth6wcku7CNSN6GRU/gyKxSFHrDzuuxvPxkqxbIay0Jlfys6+rTol0zOBgeI5Di9qXTcGae40K5K7VuxVpCE/N91YO9zPEOiDKSiX1oHWN0C97FaMQbvFbooGMm4mFGCIBRoaJzuYAXlLuFj6GqTTIvQPPx6oyzbgTbCqM5gKJIYN8ubJSi9aFYteOC9ba2D9xqeyvEero6tW8xjXgnSi6v1p59Ryvezg97R3MeOlFDIO7RjxLsasrdFwIDAQAB";
    public static final String PRIVATE_KEY = "MIIEvQIBADANBgkqhkiG9w0BAQEFAASCBKcwggSjAgEAAoIBAQDd0Db6VlHSLqpGRmT2PgLqg9LRiikifXpTtHdrd+1hJ+3RfgjwZsZ6HrxHoxxHuvDrcdDMQOV4E+Ns/qXQ3nF8WvDM00wZi2HrByS7sI1I3oZFT+DIrFIUesPO67G8/GSrFshrLQmV/Kzr6tOiXTM4GB4jkOL2pdNwZp7jQrkrtW7FWkIT833Vg73M8Q6IMpKJfWgdY3QL3sVoxBu8VuigYybiYUYIgFGhonO5gBeUu4WPoapNMi9A8/HqjLNuBNsKozmAokhg3y5slKL1oVi144L1trYP3Gp7K8R6ujq1bzGNeCdKLq/Wnn1HK97OD3tHcx46UUMg7tGPEuxqyt0XAgMBAAECggEAXLn/UbWmLMxvSEODT2FrDKihCBHO0mlMKxPlXFrdNGFhzNL4X69HR6Pzp6rrVp0yu+pvlAOJKiJ+T4FAxklHfenygl3OkVswSvVIiOHsnkrQLMeQu7M1+PO9SZJEUjHcz50NmahROo9PpqwbXuPBVrDWYJ3gE6YM9w8fWvf4uuktWal9uMPMeTTZnBcOlaAz1ca1hFHxR81yH7tg6QRsTQg4nR6xhUGyuAAaUpKmDBs2HX1SR/X3TbF4XdCeOBKKONaPDWWGSBiXlZtGmLfMRj2RWNH4+TcqGXzLhvAs5gdu1gHooKJOCsU5SRSQ6PJFAMohYi9qdkdm3UDgQZXu0QKBgQDgqelLQKJWctFw1dJluygBwKfA/56M14hAo6hL6JY7rysATjW6N9KumpjloEcMF21wl0D+l1wfwfoqkVQ18E0Uhta9KxyuZSIijOqRSBwBH7O5tlkkZU2irQBsPZIOcAjvi7jzc0urO1c9ApSaSR8P7ATb7t9AOHVmxMhE4vynDwKBgQD8wIZXAHQUb4hBA8i78y+SvNTpcLskbeZteTYU1sIhWL85Ch4fPyRc8LdJZPwnK0CMsuZ2KBywpbfpYukfBnYmL3htYko0Qf9yzmqch/HRVvwW0YqcBIo+48FRMilmBmYEIq/rQkBBn2yzniyO6YIE+THukZfi4SGQDF24j3mpeQKBgC0k11Ugwr4eSkmjHakFh496l/rnIoPol19tw1algPKzSy+/h3pI11PwisKxhzU9y+bw7cV6wq86+jrtgv9nrwVt5t6SOCwu9EH/EO9qjv4G0cWCh70Rgh0rKEeXw66VAqan6903kL/yp6AB0byC7vPzGDLdeAzei3DAIAH/nocvAoGBAJYZn647TrR0J+60WJmFqlLyYV7g28KeoaGRwlRN1awIEEfHgmv8C5RGQBMOLdD1Frh35fV1jNQ7FiU74EXUiIXU2yfan0a5iwKbIyUidrFjfwHuHurYp2EB0ORvbbZxRlReZSrJhW9zRhLFdKDKe7SIaObM/+501IG/Vkksq4vBAoGAKDfUHKFxwfWS53pbjT7sUPj1dqTJaA8AaArmmZIpeJBjsSHv9CqK5ZhRtG3MBeRmzmaTUFrGf7ulXYxTOjsl+xb4XhyLwpwR+zDNlafpEK1Vw0bMAzbNDp1wP/ylFuZk2c4ZSotWXW7ZdU7E4hXPrxfk1zkH2kZZJfDh1DWPqKM=";
    /**
     * 生成密钥对
     *
     * @return 返回包含公私钥的map
     */
    public static Map<String, String> generateKey() {
        KeyPairGenerator keygen;
        try {
            keygen = KeyPairGenerator.getInstance(RSA_KEY_ALGORITHM);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("RSA初始化密钥出现错误,算法异常");
        }
        SecureRandom secrand = new SecureRandom();
        //初始化随机产生器
        secrand.setSeed("Alian".getBytes());
        //初始化密钥生成器
        keygen.initialize(KEY_SIZE, secrand);
        KeyPair keyPair = keygen.genKeyPair();
        //获取公钥并转成base64编码
        byte[] pub_key = keyPair.getPublic().getEncoded();
        String publicKeyStr = Base64.getEncoder().encodeToString(pub_key);
        //获取私钥并转成base64编码
        byte[] pri_key = keyPair.getPrivate().getEncoded();
        String privateKeyStr = Base64.getEncoder().encodeToString(pri_key);
        //创建一个Map返回结果
        Map<String, String> keyPairMap = new HashMap<>();
        keyPairMap.put("publicKeyStr", publicKeyStr);
        keyPairMap.put("privateKeyStr", privateKeyStr);
        return keyPairMap;
    }

    /**
     * 公钥加密(用于数据加密)
     *
     * @param data         加密前的字符串
     * @param publicKeyStr base64编码后的公钥
     * @return base64编码后的字符串
     * @throws Exception
     */
    public static String encryptByPublicKey(String data, String publicKeyStr) throws Exception {
        //Java原生base64解码
        byte[] pubKey = Base64.getDecoder().decode(publicKeyStr);
        //创建X509编码密钥规范
        X509EncodedKeySpec x509KeySpec = new X509EncodedKeySpec(pubKey);
        //返回转换指定算法的KeyFactory对象
        KeyFactory keyFactory = KeyFactory.getInstance(RSA_KEY_ALGORITHM);
        //根据X509编码密钥规范产生公钥对象
        PublicKey publicKey = keyFactory.generatePublic(x509KeySpec);
        //根据转换的名称获取密码对象Cipher（转换的名称：算法/工作模式/填充模式）
        Cipher cipher = Cipher.getInstance(keyFactory.getAlgorithm());
        //用公钥初始化此Cipher对象（加密模式）
        cipher.init(Cipher.ENCRYPT_MODE, publicKey);
        //对数据加密
        byte[] encrypt = cipher.doFinal(data.getBytes());
        //返回base64编码后的字符串
        return Base64.getEncoder().encodeToString(encrypt);
    }

    /**
     * 私钥解密(用于数据解密)
     *
     * @param data          解密前的字符串
     * @param privateKeyStr 私钥
     * @return 解密后的字符串
     * @throws Exception
     */
    public static String decryptByPrivateKey(String data, String privateKeyStr) throws Exception {
        //Java原生base64解码
        byte[] priKey = Base64.getDecoder().decode(privateKeyStr);
        //创建PKCS8编码密钥规范
        PKCS8EncodedKeySpec pkcs8KeySpec = new PKCS8EncodedKeySpec(priKey);
        //返回转换指定算法的KeyFactory对象
        KeyFactory keyFactory = KeyFactory.getInstance(RSA_KEY_ALGORITHM);
        //根据PKCS8编码密钥规范产生私钥对象
        PrivateKey privateKey = keyFactory.generatePrivate(pkcs8KeySpec);
        //根据转换的名称获取密码对象Cipher（转换的名称：算法/工作模式/填充模式）
        Cipher cipher = Cipher.getInstance(keyFactory.getAlgorithm());
        //用私钥初始化此Cipher对象（解密模式）
        cipher.init(Cipher.DECRYPT_MODE, privateKey);
        //对数据解密
        byte[] decrypt = cipher.doFinal(Base64.getDecoder().decode(data));
        //返回字符串
        return new String(decrypt);
    }

    /**
     * 私钥加密(用于数据签名)
     *
     * @param data          加密前的字符串
     * @param privateKeyStr base64编码后的私钥
     * @return base64编码后后的字符串
     * @throws Exception
     */
    public static String encryptByPrivateKey(String data, String privateKeyStr) throws Exception {
        //Java原生base64解码
        byte[] priKey = Base64.getDecoder().decode(privateKeyStr);
        //创建PKCS8编码密钥规范
        PKCS8EncodedKeySpec pkcs8KeySpec = new PKCS8EncodedKeySpec(priKey);
        //返回转换指定算法的KeyFactory对象
        KeyFactory keyFactory = KeyFactory.getInstance(RSA_KEY_ALGORITHM);
        //根据PKCS8编码密钥规范产生私钥对象
        PrivateKey privateKey = keyFactory.generatePrivate(pkcs8KeySpec);
        //根据转换的名称获取密码对象Cipher（转换的名称：算法/工作模式/填充模式）
        Cipher cipher = Cipher.getInstance(keyFactory.getAlgorithm());
        //用私钥初始化此Cipher对象（加密模式）
        cipher.init(Cipher.ENCRYPT_MODE, privateKey);
        //对数据加密
        byte[] encrypt = cipher.doFinal(data.getBytes());
        //返回base64编码后的字符串
        return Base64.getEncoder().encodeToString(encrypt);
    }

    /**
     * 公钥解密(用于数据验签)
     *
     * @param data         解密前的字符串
     * @param publicKeyStr base64编码后的公钥
     * @return 解密后的字符串
     * @throws Exception
     */
    public static String decryptByPublicKey(String data, String publicKeyStr) throws Exception {
        //Java原生base64解码
        byte[] pubKey = Base64.getDecoder().decode(publicKeyStr);
        //创建X509编码密钥规范
        X509EncodedKeySpec x509KeySpec = new X509EncodedKeySpec(pubKey);
        //返回转换指定算法的KeyFactory对象
        KeyFactory keyFactory = KeyFactory.getInstance(RSA_KEY_ALGORITHM);
        //根据X509编码密钥规范产生公钥对象
        PublicKey publicKey = keyFactory.generatePublic(x509KeySpec);
        //根据转换的名称获取密码对象Cipher（转换的名称：算法/工作模式/填充模式）
        Cipher cipher = Cipher.getInstance(keyFactory.getAlgorithm());
        //用公钥初始化此Cipher对象（解密模式）
        cipher.init(Cipher.DECRYPT_MODE, publicKey);
        //对数据解密
        byte[] decrypt = cipher.doFinal(Base64.getDecoder().decode(data));
        //返回字符串
        return new String(decrypt);
    }

    /**
     * RSA签名
     *
     * @param data     待签名数据
     * @param priKey   私钥
     * @param signType RSA或RSA2
     * @return 签名
     * @throws Exception
     */
    public static String sign(byte[] data, byte[] priKey, String signType) throws Exception {
        //创建PKCS8编码密钥规范
        PKCS8EncodedKeySpec pkcs8KeySpec = new PKCS8EncodedKeySpec(priKey);
        //返回转换指定算法的KeyFactory对象
        KeyFactory keyFactory = KeyFactory.getInstance(RSA_KEY_ALGORITHM);
        //根据PKCS8编码密钥规范产生私钥对象
        PrivateKey privateKey = keyFactory.generatePrivate(pkcs8KeySpec);
        //标准签名算法名称(RSA还是RSA2)
        String algorithm = RSA_KEY_ALGORITHM.equals(signType) ? RSA_SIGNATURE_ALGORITHM : RSA2_SIGNATURE_ALGORITHM;
        //用指定算法产生签名对象Signature
        Signature signature = Signature.getInstance(algorithm);
        //用私钥初始化签名对象Signature
        signature.initSign(privateKey);
        //将待签名的数据传送给签名对象(须在初始化之后)
        signature.update(data);
        //返回签名结果字节数组
        byte[] sign = signature.sign();
        //返回Base64编码后的字符串
        return Base64.getEncoder().encodeToString(sign);
    }

    /**
     * RSA校验数字签名
     *
     * @param data     待校验数据
     * @param sign     数字签名
     * @param pubKey   公钥
     * @param signType RSA或RSA2
     * @return boolean 校验成功返回true，失败返回false
     */
    public static boolean verify(byte[] data, byte[] sign, byte[] pubKey, String signType) throws Exception {
        //返回转换指定算法的KeyFactory对象
        KeyFactory keyFactory = KeyFactory.getInstance(RSA_KEY_ALGORITHM);
        //创建X509编码密钥规范
        X509EncodedKeySpec x509KeySpec = new X509EncodedKeySpec(pubKey);
        //根据X509编码密钥规范产生公钥对象
        PublicKey publicKey = keyFactory.generatePublic(x509KeySpec);
        //标准签名算法名称(RSA还是RSA2)
        String algorithm = RSA_KEY_ALGORITHM.equals(signType) ? RSA_SIGNATURE_ALGORITHM : RSA2_SIGNATURE_ALGORITHM;
        //用指定算法产生签名对象Signature
        Signature signature = Signature.getInstance(algorithm);
        //用公钥初始化签名对象,用于验证签名
        signature.initVerify(publicKey);
        //更新签名内容
        signature.update(data);
        //得到验证结果
        return signature.verify(sign);
    }
}
