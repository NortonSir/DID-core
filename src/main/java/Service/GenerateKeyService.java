package Service;

import java.io.BufferedReader;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.security.InvalidAlgorithmParameterException;
import java.security.Key;
import java.security.KeyFactory;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.SecureRandom;
import java.security.spec.ECGenParameterSpec;
import java.security.spec.InvalidKeySpecException;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;

import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;

import org.bouncycastle.util.encoders.Base64;

import Util.Pem;

/**
 * 타원 곡선 서명 알고리즘을 사용한 키 생성
 * @author 서우에스앤씨
 *
 */
public class GenerateKeyService {
	
	private final static String ALGORITHM = "sect163k1";
	
	/**
	 * 개인키 공개키 생성
	 * pem 파일 생성, 저장
	 * @param privateKeyName
	 * @param publicKeyName
	 */
	public static void generate(String privateKeyName, String publicKeyName) throws Exception {
		
		KeyPairGenerator keyPairGenerator = null;
		
		try {
			keyPairGenerator = KeyPairGenerator.getInstance("ECDSA", "BC");

		} catch (NoSuchAlgorithmException | NoSuchProviderException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		
	
		ECGenParameterSpec ecsp;
		ecsp = new ECGenParameterSpec(ALGORITHM);
		
		System.out.println("알고리즘 " + ecsp);
		
		try {
			keyPairGenerator.initialize(ecsp, new SecureRandom());
		} catch (InvalidAlgorithmParameterException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		
		
		KeyPair keyPair = keyPairGenerator.generateKeyPair();
		
		PrivateKey privateKey = keyPair.getPrivate();
		PublicKey publicKey = keyPair.getPublic();
		
		System.out.println("===============================================");
		System.out.println("PrivateKey: " + privateKey);
		System.out.println("PublicKey: " + publicKey);
		System.out.println("===============================================");
		
//		writePemFile(privateKey, "EC PRIVATE KEY", privateKeyName);
//		writePemFile(publicKey, "EC PUBLIC KEY", publicKeyName);
		
		System.out.println("키 생성 완료");
		
		//AES256 
		System.out.println("===============================================");
		System.out.println("===============================================");
		
		//strPemFile(privateKey, "EC PRIVATE KEY", privateKeyName);
		
		String stringPrivateKey = java.util.Base64.getEncoder().encodeToString(privateKey.getEncoded());
		
		System.out.println("개인키: " + stringPrivateKey);
		
		String encrypted = encrypt(stringPrivateKey);
		
		System.out.println("=================AES256=================");
		System.out.println("ENCRYPED: " + encrypted);
		System.out.println("DECRYTED: " + decrypt(encrypted));

	}
	
	/**
	 * 파일 생성, 저장 
	 * @param key
	 * @param description
	 * @param filename
	 */
	private static void writePemFile(Key key, String description, String filename) {
		
		Pem pemFile = new Pem(key, description);
		pemFile.write(filename);
		
		System.out.println("===============================================");
		System.out.println(String.format("%s 를 %s파일에 저장", description, filename));
		
	}
	
	
	/**
	 * pem 파일에서 개인 키 읽어오기
	 * @param privateKeyName
	 * @return
	 * @throws IOException
	 * @throws FileNotFoundException
	 * @throws NoSuchAlgorithmException
	 * @throws InvalidKeySpecException
	 */
	public static PrivateKey readPrivateKeyFromPemFile(String privateKeyName) throws IOException, FileNotFoundException, NoSuchAlgorithmException, InvalidKeySpecException {
		
		String data = readString(privateKeyName);
		System.out.println(privateKeyName + "에서 개인키 불러오기 ->>>>>>");
		System.out.println(data);
		
		data = data.replaceAll("-----BEGIN EC PRIVATE KEY-----", "");
		data = data.replaceAll("-----END EC PRIVATE KEY-----", "");
		
		byte[] decoded = Base64.decode(data);
		PKCS8EncodedKeySpec spec = new PKCS8EncodedKeySpec(decoded);
		KeyFactory factory = KeyFactory.getInstance("ECDSA");
		PrivateKey privateKey = factory.generatePrivate(spec);
		
		return privateKey;
	}
	
	
	/**
	 * pem 파일에서 공개 키 읽어오기
	 * @param publicKeyName
	 * @return
	 * @throws IOException
	 * @throws FileNotFoundException
	 * @throws NoSuchAlgorithmException
	 * @throws InvalidKeySpecException
	 */
	public static PublicKey readPublicKeyFromPemFile(String publicKeyName) throws IOException, FileNotFoundException, NoSuchAlgorithmException, InvalidKeySpecException {
		
		String data = readString(publicKeyName);
		System.out.println("EC 공개키를 " + publicKeyName + "로부터 불러옴.");
		System.out.println(data);
		
		data = data.replaceAll("-----BEGIN EC PUBLIC KEY-----", "");
		data = data.replaceAll("-----END EC PUBLIC KEY-----", "");
		
		byte[] decoded = Base64.decode(data);
		X509EncodedKeySpec spec = new X509EncodedKeySpec(decoded);
		KeyFactory factory = KeyFactory.getInstance("ECDSA");
		PublicKey publicKey = factory.generatePublic(spec);
		
		return publicKey;
		
	}
	
	
	/**
	 * DID_Document에 공개 키를 포함하기 위해서 string으로 반환
	 * @param publicKeyName
	 * @return
	 * @throws IOException
	 */
	public static String strPublicKey(String publicKeyName) throws IOException {
		
		String data = readString(publicKeyName);
		
		data = data.replaceAll("-----BEGIN EC PUBLIC KEY-----", "");
		data = data.replaceAll("-----END EC PUBLIC KEY-----", "");
		
		System.out.println(data);
		
		return data;
		
	}
	
	/**
	 * 
	 * @param filename
	 * @return
	 * @throws FileNotFoundException
	 * @throws IOException
	 */
	private static String readString(String filename) throws FileNotFoundException, IOException {
		
		String pem = "";
		BufferedReader br = new BufferedReader(new FileReader(filename));
		String line;
		
		while ((line = br.readLine()) != null)
			pem += line + "\n";
		br.close();
		
		return pem;
		
	}
	
	
	// ======================
	// DID 서명에 서용되는 개인 키 암호화 저장을 위한 AES256 
	
	
	static String Alg = "AES/CBC/PKCS5Padding";
	static String PK = "01234567890123456789012345678901";  // 키  32byte ->  ( hash로 AES 키 생성?? )
	static String IV = PK.substring(0, 16); 	//16byte
	
	
	public static String encrypt(String strKey) throws Exception {
		
		Cipher cipher = Cipher.getInstance(Alg);
		SecretKeySpec keySpec = new SecretKeySpec(IV.getBytes(), "AES");
		IvParameterSpec ivParameterSpec = new IvParameterSpec(IV.getBytes());
		cipher.init(Cipher.ENCRYPT_MODE, keySpec, ivParameterSpec);
		
		byte[] encrypted = cipher.doFinal(strKey.getBytes("UTF-8"));
				
		return java.util.Base64.getEncoder().encodeToString(encrypted);
		
	}
	
    public static String decrypt(String cipherKey) throws Exception {
    	
        Cipher cipher = Cipher.getInstance(Alg);
        SecretKeySpec keySpec = new SecretKeySpec(IV.getBytes(), "AES");
        IvParameterSpec ivParamSpec = new IvParameterSpec(IV.getBytes());
        cipher.init(Cipher.DECRYPT_MODE, keySpec, ivParamSpec);
        
        byte[] decodedBytes =  java.util.Base64.getDecoder().decode(cipherKey);
        byte[] decrypted = cipher.doFinal(decodedBytes);
        
        return new String(decrypted, "UTF-8");
    }	
	

}
