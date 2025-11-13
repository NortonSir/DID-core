package Controller;

import java.io.IOException;
import java.security.KeyFactory;
import java.security.NoSuchAlgorithmException;
import java.security.PrivateKey;
import java.security.Provider.Service;
import java.security.PublicKey;
import java.security.Security;
import java.security.spec.InvalidKeySpecException;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64.Decoder;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import javax.servlet.Servlet;
import javax.servlet.ServletConfig;
import javax.servlet.ServletContext;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import javax.servlet.jsp.JspFactory;
import javax.servlet.jsp.JspWriter;
import javax.servlet.jsp.PageContext;
import javax.servlet.jsp.SkipPageException;

import org.bouncycastle.jce.provider.BouncyCastleProvider;
import org.bouncycastle.util.encoders.Base64;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.servlet.ModelAndView;
import org.web3j.protocol.Web3j;
import org.web3j.tuples.generated.Tuple3;
import org.web3j.tuples.generated.Tuple4;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import Service.BlockchainService;
import Service.CreateDocument;
import Service.GenerateKeyService;
import Service.SmartcontractService;
import Util.DIDVerify;
import Util.FileUtil;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Header;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;


/*
 * 테스트 용 controller
 */
@Controller
public class BlockchainController {
	
	
	/*
	 * JSP 화면 출력 확인용 - 삭제 예정
	 */
	@RequestMapping(value = "/block", method = RequestMethod.GET)
	public ModelAndView create() {
		return new ModelAndView("block");
	}
	
	//  = = = = = = = = = = = = = = = = = = = = =  스마트 컨트랙트
	
	/**
	 * 스마트 컨트랙트 배포
	 */
	@RequestMapping("/deploy")
	public void ContractDeploy() {
		
		BlockchainService.SmartcontractDeploy();
	}
	
	/**
	 * 스마트 컨트랙트 데이터 입력 (테스트용도)
	 */
	@RequestMapping("/setdid")
	public void contractSetDID(
			String ethAccount, String id, String iss,
			String documentData) {
		
		SmartcontractService.setDidJwt(ethAccount, id, iss, documentData);
	}
	
	/**
	 * 스마트 컨트랙트 데이터 조회 (테스트용도)
	 */
	@RequestMapping("/getdid")
	public void contractGetDID(String ethAccount) {
		
		SmartcontractService.getDidJwt(ethAccount);
	}
	
	//  = = = = = = = = = = = = = = = = = = = = =  스마트 컨트랙트
	
	
	//  = = = = = = = = = = = = = = = = = = = = =  공개 키 개인 키 생성, 불러오기 
	/*
	 * 키 생성 (테스트)
	 */
	@RequestMapping("/createkey")
	public void createKey() throws Exception {
		
		Security.addProvider(new BouncyCastleProvider());
		
		GenerateKeyService createECKey = new GenerateKeyService();
		createECKey.generate("private.pem", "public.pem");
		
	}
	
	/*
	 * 키 파일 불러오기 (테스트)
	 */
	@RequestMapping("/loadkey")
	public void loadKey() throws Exception {
		
		Security.addProvider(new BouncyCastleProvider());
		
		PrivateKey privateKey = GenerateKeyService.readPrivateKeyFromPemFile("private.pem");
		PublicKey publicKey = GenerateKeyService.readPublicKeyFromPemFile("public.pem");
		
	}
	
	//  = = = = = = = = = = = = = = = = = = = = =  공개 키 개인 키 생성, 불러오
	

	//  = = = = = = = = = = = = = = = = = = = = =  DID, JWT (테스트 용도)
	
	/*
	 * jwt 생성 (테스트)
	 * DID Document 생성 
	 */
	@RequestMapping("/didjwt")
	public void jwtDID(String ID) throws Exception {

		JsonObject a = FileUtil.readJsonObjectFile(ID, "payloads");
		
		JsonObject doc = a.get("didDocument").getAsJsonObject();
		
		
		Set<Map.Entry<String, JsonElement>> element = doc.entrySet();
		for (Map.Entry<String, JsonElement> entry : element) {
			System.out.println("key: " + entry.getKey());
			System.out.println("value: " + entry.getValue());
		}
		
		for (Map.Entry<String, JsonElement> entry : doc.entrySet()) {
			System.out.println("key: " + entry.getKey());
			System.out.println("value: " + entry.getValue());
			
		}
		
	}

	/*
	 * 암호화 (테스트)
	 * 개인키로 DID Document 암호화
	 */
	private String verifyDIDSign(Map<String, Object> headers, Map<String, Object> payloads) throws Exception {
		
		//bouncycastle
		Security.addProvider(new BouncyCastleProvider());
		
		//개인키 불러오기
		String privateKeyName = "private.pem";
		PrivateKey privateKey = GenerateKeyService.readPrivateKeyFromPemFile(privateKeyName);
		
		//sign
		String jwt = Jwts.builder()
				.setHeader(headers)
				.setClaims(payloads)
				.setSubject("did")
				.signWith(SignatureAlgorithm.ES256, privateKey)
				.compact();
		
		
		return jwt;
		
	}
	
	
	//  = = = = = = = = = = = = = = = = = = = = =  JSP 페이지 부분

	/**
	 * DID 생성 페이지
	 * @return
	 */
	@GetMapping(path="/joindid")
	public String joinDID() {
		return "joinDID";
	}
	
	/**
	 * DID 생성 페이지
	 * @return
	 */
	@GetMapping(path="/createdid")
	public String createDID() {
		return "createDID";
	}
	
	/**
	 * DID 생성 후 결과 페이지
	 * @param modelMap
	 * @return
	 * @throws Exception
	 */
	@PostMapping(path="/createDIDResult")
	public String DIDResult(ModelMap modelMap) throws Exception {
		
		String userID = "1234"; // 테스트 용
		 
		String ID = BlockchainService.createNewEthAccount(userID);	// 이더리움 계정 생성 DID 식별자로 사용	
		String issuer = BlockchainService.getEthAccounts();			// 블록체인 메인 계정 호출 - DID 발급자로 사용
		
		
		String jwt = null;

		
		Map<String, Object> headers = CreateDocument.jwtHeader();
		//Map<String, Object> payloads = CreateDocument.jwtPayload(ID, issuer);
		//String strPublicKey = "123";
		
		//공개키 불러오기
		String publicKeyName = "public.pem";
		String strPublicKey = GenerateKeyService.strPublicKey(publicKeyName);
		
		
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
				
		String payloadContext = jsonObject.get("@context").toString();
		String payloadId = jsonObject.get("id").toString();
		String payloadPublicKey = jsonObject.get("publicKey").toString();
		String payloadAuth = jsonObject.get("authentication").toString();
		
		String payloadIat = payloads.get("iat").toString();
		String payloadName = payloads.get("name").toString();
		String payloadIss = payloads.get("iss").toString();

		String documentData = jsonObject.toString();
		 
		 System.out.println("?!@#!#?!@?#@!#?@!#?!@#?@!?#@!#");
		 System.out.println("?!@#!#?!@?#@!#?@!#?!@#?@!?#@!#");
		 System.out.println("?!@#!#?!@?#@!#?@!#?!@#?@!?#@!#");
		 System.out.println(documentData);
		 
		
		String txHash = SmartcontractService.setDidJwt(ID, ID, issuer, documentData);	// 트랜잭션 전송 - 전송 완료 시 트랜잭션 해시 값 리턴
		String blockNumber = BlockchainService.ethGetTransaction(txHash);		// 트랜잭션이 저장된 블록번호 조회


		
		//  ID, ISSUER, DOC, JWT - 화면 출력 
		
		modelMap.addAttribute("ID", ID);
		modelMap.addAttribute("issuer", issuer);
		
		modelMap.addAttribute("headerTyp", headerTyp);
		modelMap.addAttribute("headerAlg", headerAlg);
		
		modelMap.addAttribute("payloadContext", payloadContext);
		modelMap.addAttribute("payloadId", payloadId);
		modelMap.addAttribute("payloadPublicKey", payloadPublicKey);
		modelMap.addAttribute("payloadAuth", payloadAuth);
		
		modelMap.addAttribute("payloadIat", payloadIat);
		modelMap.addAttribute("payloadName", payloadName);
		modelMap.addAttribute("payloadIss", payloadIss);
		
		modelMap.addAttribute("txhash", txHash);
		modelMap.addAttribute("blocknum", blockNumber);
		
		modelMap.addAttribute("strJwt", strJwt);
		

		return "createDIDResult";
		
	}
	
	/**
	 * 검증 요청 페이지
	 * @return
	 */
	@GetMapping(path="/verifydid")
	public String verifyDID() {
		return "verifyDID";
}
		
		/**
		 * 검증 결과 페이지
		 * @param httpServletRequest
		 * @param modelMap
		 * @return
		 * @throws Exception
		 */
	    @RequestMapping(value = "/verifydidresult")
	    public String verifyDID(HttpServletRequest httpServletRequest, ModelMap modelMap) throws Exception {
	    	   
	    	//  = = = = = = = = = = = = = = = = = = = = = SmartContract 데이터 조회 , 공개 키 조회
	    	String ID = httpServletRequest.getParameter("ID");	// 스마트컨트랙트 데이터 조회를 위한 ID(이더리움 계정) 입력
    	
	    	//bouncycastle
			Security.addProvider(new BouncyCastleProvider());
			
			Tuple3<String, String, String> contractResult = SmartcontractService.getDidJwt(ID);	// 스마트 컨트랙트 데이터 조회
			
			String SCId = contractResult.getValue1();
			String SCIss = contractResult.getValue2();
			String SCDocumentData = contractResult.getValue3();
			
			JSONParser parser = new JSONParser();
			Object obj = null;
			obj = parser.parse(SCDocumentData);
			JSONObject jsonObj = (JSONObject) obj;
			String SCPublicKey = jsonObj.get("publicKey").toString();
			
			byte[] decoded = Base64.decode(SCPublicKey);
			X509EncodedKeySpec spec = new X509EncodedKeySpec(decoded);
			KeyFactory factory = KeyFactory.getInstance("ECDSA");
			PublicKey publicKey = factory.generatePublic(spec);
			
			
			//  = = = = = = = = = = = = = = = = = = = = = 암호화
			//개인키 불러오기
			String privateKeyName = "private.pem";
			PrivateKey privateKey = GenerateKeyService.readPrivateKeyFromPemFile(privateKeyName);
		
			
			// = = = = = = headers , payloads 불러오기
			JsonObject headersObject = FileUtil.readJsonObjectFile(ID, "headers");
			JsonObject payloadsObject = FileUtil.readJsonObjectFile(ID, "payloads");
			
			JsonObject docObject = payloadsObject.get("didDocument").getAsJsonObject();
			
			Set<Map.Entry<String, JsonElement>> element = docObject.entrySet();
			for (Map.Entry<String, JsonElement> entry : element) {
				System.out.println("key: " + entry.getKey());
				System.out.println("value: " + entry.getValue());
			}
			
			for (Map.Entry<String, JsonElement> entry : docObject.entrySet()) {
				System.out.println("key: " + entry.getKey());
				System.out.println("value: " + entry.getValue());
				
			}

			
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
			System.out.println("####################################");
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
			System.out.println("####################################");
			System.out.println("####################################");
			System.out.println("signJwt: " + signJwt);
			System.out.println("contractResult: " + contractResult);
			
	
			modelMap.addAttribute("ID", ID);
			modelMap.addAttribute("signJwt", signJwt);
			modelMap.addAttribute("contractResult", contractResult);
			modelMap.addAttribute("claims", claims);
			
			modelMap.addAttribute("check", jsonObj.get("publicKey"));
			

			//  = = = = = = = = = = = = = = = = = = = = = 데이터 비교 ( 복호화 데이터, 스마트 컨트랙트 조회 데이터 )
			if ( DIDVerify.verify2(contractResult, claimMap) == true ) {
				modelMap.addAttribute("veri", "일치");
			} else {
				modelMap.addAttribute("veri", "불일치");
			}
			
	        return "verifyDIDResult";
   
	    }
	    
}
