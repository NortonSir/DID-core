package Controller;

import java.security.KeyFactory;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.Security;
import java.security.spec.X509EncodedKeySpec;

import java.util.HashMap;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;

import org.bouncycastle.jce.provider.BouncyCastleProvider;
import org.bouncycastle.util.encoders.Base64;
import org.bouncycastle.util.encoders.DecoderException;

import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import org.web3j.tuples.generated.Tuple3;
import com.google.gson.JsonObject;

import Service.BlockchainService;
import Service.CreateDocument;
import Service.GenerateKeyService;
import Service.SmartcontractService;

import Util.DIDVerify;
import Util.FileUtil;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;

@RestController 
public class DIDController {
	
	/**
	 * DID 생성을 위한 API
	 *  @param id 사용자 식별 ID
	 *  @param siteCode 기업(?)코
	 *  @param publicKey 퍼블릭 키.
	 *  @return
	 */
	@PostMapping(path="/addon")
	@ResponseBody
	//public Object DIDResult(HttpServletRequest request) throws Exception {
	public JSONObject addon(HttpServletRequest request) throws Exception {
		
		JSONObject didMap = new JSONObject();
		ModelMap modelMap = new ModelMap();
 
		String userID = request.getParameter("userID");
		String strPublicKey = request.getParameter("publicKey");
		 
		String ID = BlockchainService.createNewEthAccount(userID);	// 이더리움 계정 생성 DID 식별자로 사용	
		String issuer = BlockchainService.getEthAccounts();			// 블록체인 메인 계정 호출 - DID 발급자로 사용
		
		
		String jwt = null;

		Map<String, Object> headers = CreateDocument.jwtHeader();
		Map<String, Object> payloads = CreateDocument.jwtPayload(ID, issuer, strPublicKey);
		
		jwt = CreateDocument.jwtSign(headers, payloads);
		String strJwt = jwt.toString();

		FileUtil.fileWriter(headers, ID, "headers");
		FileUtil.fileWriter(payloads, ID, "payloads");
					
		// ============================================
		
		String headerTyp = headers.get("typ").toString();
		String headerAlg = headers.get("alg").toString();
		
		Object doc = payloads.get("didDocument");
		JSONObject jsonObject = new JSONObject((Map) payloads.get("didDocument"));

		String documentData = jsonObject.toString();
		
		String txHash = SmartcontractService.setDidJwt(ID, ID, issuer, documentData);	// 트랜잭션 전송 - 전송 완료 시 트랜잭션 해시 값 리턴
		String blockNumber = BlockchainService.ethGetTransaction(txHash);		// 트랜잭션이 저장된 블록번호 조회
		
		String vpInfo = "VP INFO";
		

		//  ID, ISSUER, DOC, JWT - 화면 출력 
//		modelMap.addAttribute("ID", ID);
//		modelMap.addAttribute("issuer", issuer);
//		modelMap.addAttribute("result", "code");
//		modelMap.addAttribute("headerTyp", headerTyp);
//		modelMap.addAttribute("headerAlg", headerAlg);	
//		modelMap.addAttribute("DIDDocument", doc);
//		modelMap.addAttribute("txhash", txHash);
//		modelMap.addAttribute("blocknum", blockNumber);
//		modelMap.addAttribute("vp", vpInfo);
//		modelMap.addAttribute("strJwt", strJwt);
		
		didMap.put("ID", ID);
		didMap.put("issuer", issuer);
		didMap.put("result", "code");
		
		didMap.put("headerTyp", headerTyp);
		didMap.put("headerAlg", headerAlg);	
		didMap.put("DIDDocument", doc);

		didMap.put("txhash", txHash);
		didMap.put("blocknum", blockNumber);

		didMap.put("vp", vpInfo);
		didMap.put("strJwt", strJwt);
		

		return didMap;
		
	}
	
	@PostMapping(path="/verifyresult")
	@ResponseBody
	public JSONObject verifyResult(HttpServletRequest request) throws Exception {
		
		JSONObject verifyResult = new JSONObject();
		
		String DID = request.getParameter("did");	// 스마트컨트랙트 데이터 조회를 위한 ID(이더리움 계정) 입력
		
    	//bouncycastle
		Security.addProvider(new BouncyCastleProvider());
		
		Tuple3<String, String, String> contractResult = SmartcontractService.getDidJwt(DID);	// 스마트 컨트랙트 데이터 조회
		String SCDocumentData = contractResult.getValue3();
		
		JSONParser parser = new JSONParser();
		Object obj = null;
		obj = parser.parse(SCDocumentData);
		JSONObject jsonObj = (JSONObject) obj;
		String SCPublicKey = jsonObj.get("publicKey").toString();
		
		System.out.println("####### SCPublicKey #######");
		System.out.println("SCPublicKey: " + SCPublicKey);
		
		
		byte[] decoded = null;
		try{
			decoded = Base64.decode(SCPublicKey);
			
		}catch(DecoderException e) {

			System.out.println("e: " + e);
			verifyResult.put("error", "public_key 오류");
		}
		
		PublicKey publicKey = null;
		
		if( decoded != null ) {
			
			X509EncodedKeySpec spec = new X509EncodedKeySpec(decoded);
			KeyFactory factory = KeyFactory.getInstance("ECDSA");
			publicKey = factory.generatePublic(spec);
			
		}
				

		
		//  = = = = = = = = = = = = = = = = = = = = = 암호화
		//개인키 불러오기
		String privateKeyName = "private.pem";
		PrivateKey privateKey = GenerateKeyService.readPrivateKeyFromPemFile(privateKeyName);
	
		
		// = = = = = = headers , payloads 불러오기
		JsonObject headersObject = FileUtil.readJsonObjectFile(DID, "headers");
		JsonObject payloadsObject = FileUtil.readJsonObjectFile(DID, "payloads");
		
		JsonObject docObject = payloadsObject.get("didDocument").getAsJsonObject();
		
//		Set<Map.Entry<String, JsonElement>> element = docObject.entrySet();
//		for (Map.Entry<String, JsonElement> entry : element) {
//			System.out.println("key: " + entry.getKey());
//			System.out.println("value: " + entry.getValue());
//		}
//		
//		for (Map.Entry<String, JsonElement> entry : docObject.entrySet()) {
//			System.out.println("key: " + entry.getKey());
//			System.out.println("value: " + entry.getValue());
//			
//		}

		
		Map<String, Object> headers = new HashMap<>();
		headers.put("typ", headersObject.get("typ").toString());
		headers.put("alg", headersObject.get("alg").toString());
		
		Map<String, String> didDoc = new HashMap<>();
		didDoc.put("@context", docObject.get("@context").toString());
		didDoc.put("id", docObject.get("id").toString());
		didDoc.put("publicKey", docObject.get("publicKey").toString());
		didDoc.put("authentication", docObject.get("authentication").toString());

		
		HashMap<String, Object> payloads = new HashMap<>();
		payloads.put("iat", payloadsObject.get("iat").toString());		// 발급 시간
		payloads.put("aud", payloadsObject.get("aud").toString()); // 대상자
		payloads.put("name", payloadsObject.get("name").toString());
		payloads.put("iss", payloadsObject.get("iss").toString());	// 발급자
		payloads.put("didDocument", didDoc);

		// 암호화
		String signJwt = Jwts.builder()
				.setHeader(headers)
				.setClaims(payloads)
				.setSubject("did")
				.signWith(SignatureAlgorithm.ES256, privateKey)
				.compact();
		
		
		// #################################################################
		System.out.println("####################################");
		System.out.println("signJwt: " + signJwt);			
		
		// #################################################################
		
		
		//  = = = = = = = = = = = = = = = = = = = = = 복호화
		Map<String, Object> claimMap = null;
	
		Claims claims = Jwts.parser()
				.setSigningKey(publicKey)	// 스마트 컨트랙트 조회를 통해 받은 공개 키 사용
				.parseClaimsJws(signJwt)	
				.getBody();
		
		claimMap = claims;
		
		System.out.println("<><><><><><><><><><><><><><>>");
		System.out.println(claimMap.toString());
		
		//
		
		Map<String, Object> a = (Map<String, Object>) claimMap.get("didDocument");
		System.out.println("++++++++++++++++++++++++++++++++");
		System.out.println(a);
		System.out.println(a.get("@context"));
		System.out.println(a.get("id"));
		System.out.println(a.get("publicKey"));
		System.out.println(a.get("authentication"));

		System.out.println("####################################");
		System.out.println("signJwt: " + signJwt);
		System.out.println("contractResult: " + contractResult);

		//  = = = = = = = = = = = = = = = = = = = = = 데이터 비교 ( 복호화 데이터, 스마트 컨트랙트 조회 데이터 )
		if ( DIDVerify.verify2(contractResult, claimMap) == true ) {
			verifyResult.put("result", "일치");
			verifyResult.put("error", "");
		} else {
			verifyResult.put("result", "불일치");
			verifyResult.put("error", "데이타 불일치");
		}
		
		
		return verifyResult;
	}
}