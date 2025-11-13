package Util;

import java.io.IOException;
import java.security.KeyFactory;
import java.security.NoSuchAlgorithmException;
import java.security.PublicKey;
import java.security.Security;
import java.security.spec.InvalidKeySpecException;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;
import java.util.Map;

import org.bouncycastle.jce.provider.BouncyCastleProvider;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import org.json.simple.parser.ParseException;
import org.web3j.tuples.generated.Tuple3;
import org.web3j.tuples.generated.Tuple4;

import com.google.gson.JsonObject;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;

public class DIDVerify {

	
	/**
	 * didDoument와 스마트 컨트랙트에 저장된 데이터 비교
	 * 입력 데이터 변경으로 사용하지 않음 삭제 예정
	 * @param contractResult
	 * @param docObject
	 * @return
	 */
	public static boolean verify(Tuple3<String, String, String> contractResult, JsonObject docObject) {
		
		String[] docValue1 = strSplitVeri(docObject.get("@context").toString());
		String[] docValue2 = strSplitVeri(docObject.get("id").toString());
		String[] docValue3 = strSplitVeri(docObject.get("publicKey").toString());
		String[] docValue4 = strSplitVeri(docObject.get("authentication").toString());

		String docKey = contractResult.getValue3().trim().replaceAll("\n", "");
		
		String SCDocumentData = contractResult.getValue3();
		
		JSONParser parser = new JSONParser();
		Object obj = null;
		try {
			obj = parser.parse(SCDocumentData);
		} catch (ParseException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		JSONObject jsonObj = (JSONObject) obj;
		
		String SCValue1 = jsonObj.get("@context").toString();
		String SCValue2 = jsonObj.get("id").toString();
		String SCValue3 = jsonObj.get("publicKey").toString().replaceAll("(\r\n|\r|\n|\n\r|\\p{Z}|\\t)", "\\\\" + "n");
		String SCValue4 = jsonObj.get("authentication").toString();
		

		if (
				SCValue1.equals(docValue1[1])
				&& SCValue2.equals(docValue2[1])
				&& SCValue3.equals(docValue3[1])
				&& SCValue4.equals(docValue4[1])
								) {
			return true;
		} else {

			return false;
		}
		
	}
	
	/**
	 * 복호화된 데이터와 스마트 컨트랙트 데이터 비교
	 * @param contractData
	 * @param claimMap
	 * @return
	 */
	public static boolean verify2(Tuple3<String, String, String> contractData, Map<String, Object> claimMap) {

		
		Map<String, Object> claimData = (Map<String, Object>) claimMap.get("didDocument");
		
		String[] docValue1 = strSplitVeri(claimData.get("@context").toString());
		String[] docValue2 = strSplitVeri(claimData.get("id").toString());
		String[] docValue3 = strSplitVeri(claimData.get("publicKey").toString());
		String[] docValue4 = strSplitVeri(claimData.get("authentication").toString());
		

		String docKey = contractData.getValue3().trim().replaceAll("\n", "");
		
		String SCDocumentData = contractData.getValue3();
		
		JSONParser parser = new JSONParser();
		Object obj = null;
		try {
			obj = parser.parse(SCDocumentData);
		} catch (ParseException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		JSONObject jsonObj = (JSONObject) obj;
		
		String SCValue1 = jsonObj.get("@context").toString();
		String SCValue2 = jsonObj.get("id").toString();
		String SCValue3 = jsonObj.get("publicKey").toString().replaceAll("(\r\n|\r|\n|\n\r|\\p{Z}|\\t)", "\\\\" + "n");
		String SCValue4 = jsonObj.get("authentication").toString();
		

		
		if (
				SCValue1.equals(docValue1[1])
				&& SCValue2.equals(docValue2[1])
				&& SCValue3.equals(docValue3[1])
				&& SCValue4.equals(docValue4[1])
								) {
			return true;
		} else {

			return false;
		}
		
	}
	
	
	
	
	public static PublicKey contractDataPublicKey(String contractValue) {
		
		JSONParser parser = new JSONParser();
		
		Object obj = null;
		try {
			obj = parser.parse(contractValue);
		} catch (ParseException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		
		JSONObject jsonObj = (JSONObject) obj;
		String SCPublicKey = jsonObj.get("publicKey").toString();
		
		
		byte[] decoded = org.bouncycastle.util.encoders.Base64.decode(SCPublicKey);
		X509EncodedKeySpec spec = new X509EncodedKeySpec(decoded);
		
		KeyFactory factory = null;
		try {
			factory = KeyFactory.getInstance("ECDSA");
		} catch (NoSuchAlgorithmException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		
		PublicKey publicKey = null;
		try {
			publicKey = factory.generatePublic(spec);
		} catch (InvalidKeySpecException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		
		
		return publicKey;
	}
	
	
	public static Map<String, Object> decrypted(String signJwt, PublicKey publicKey) { 
		
		Map<String, Object> claimMap = null;
		
		Claims claims = Jwts.parser()
				.setSigningKey(publicKey)
				.parseClaimsJws(signJwt)
				.getBody();
		
		claimMap = claims;
		
		if ( claimMap != null ) {
			return claims;
		} else {
			return null;
		}
		
	}
	
	
		
	public static String[] strSplitVeri(String string) {

		String[] stringArray = string.split("\"");
			
		for (int i = 0; i < stringArray.length; i++) {
			System.out.println("<<<<<<<<<<<");
			System.out.println(stringArray[i]);

		}
			
		return stringArray;
	}
	
	
}
