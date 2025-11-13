package Service;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.security.Key;
import java.security.NoSuchAlgorithmException;
import java.security.PrivateKey;
import java.security.Security;
import java.security.spec.InvalidKeySpecException;
import java.util.Base64.Decoder;
import java.util.HashMap;
import java.util.Map;

import org.bouncycastle.jce.provider.BouncyCastleProvider;

import Util.Pem;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
//import org.ethereum.crypto.cryptohash.Keccak256;

public class CreateDocument {
		
	// ======================================================================== jwtDID()
	
	// headers
	public static Map<String, Object> jwtHeader() {
		
		Map<String, Object> headers = new HashMap<>();
		headers.put("typ", "RsaVerificationKey2018");
		headers.put("alg", "RSA");
		
		return headers;
	}
	
//	/** @see org.ethereum.crypto.cryptohash.Digest */
//	public Digest copy()
//	{
//	  return copyState(new Keccak256());
//	}
	
	// payload
	public static Map<String, Object> jwtPayload(String ID, String issuer, String strPublicKey) throws IOException {
		
		String context = "https://w3id.org/did/v1";
		
		//bouncycastle
		Security.addProvider(new BouncyCastleProvider());
		
		// timestamp
		long timestamp = System.currentTimeMillis();
		String strTimeStamp = Long.toString(timestamp);
		
		/*  - 샘플 document - 
		{
		  "@context": "<https://www.w3.org/ns/did/v1>;;",
		  "id": "did:example:123456789abcdefghi",
		  "publicKey": [{
		    "id": "did:example:123456789abcdefghi#keys-1",
		    "type": "Ed25519VerificationKey2018",
		    "controller": "did:example:pqrstuvwxyz0987654321",
		    "publicKeyBase58": "H3C2AVvLMv6gmMNam3uVAjZpfkcJCwDwnZn6z3wXmqPV"
		  }, {
		    "id": "did:example:123456789abcdefghi#keys-2",
		    "type": "Secp256k1VerificationKey2018",
		    "controller": "did:example:123456789abcdefghi",
		    "publicKeyHex": ""
		  }],
		  "authentication": [
		    "did:example:123456789abcdefghi#keys-1", // 이 메서드는 did 로 인증시 사용할수 있음.
		    "did:example:123456789abcdefghi#biometric-1", // 이 메서드는 did 로 인증시 사용할수 있음. - 생체인증등.
		  ],
		  "service": [{
		    // used to retrieve Verifiable Credentials associated with the DID
		  }]
		}

	 */
		
		
		Map<String, String> didDoc = new HashMap<>();
		didDoc.put("@context", context);
		didDoc.put("id", "did:msv:" + ID);
		didDoc.put("publicKeyPem", strPublicKey);
		didDoc.put("authentication", ID);
		
		//===========================
		
		HashMap<String, Object> payloads = new HashMap<>();
		payloads.put("iat", strTimeStamp);		// 발급 시간
		payloads.put("aud", "did:msv:0x00000000000000"); // 대상자
		payloads.put("name", "Developer");
		payloads.put("iss", "did:msv:" + issuer);	// 발급자
		payloads.put("didDocument", didDoc);
		
		
		return payloads;
		
	}
	
	
	// 개인 키로 서명
	public static String jwtSign(Map<String, Object> headers, Map<String, Object> payloads) throws NoSuchAlgorithmException, InvalidKeySpecException, IOException {
		
		//bouncycastle
		Security.addProvider(new BouncyCastleProvider());

		//개인키 불러오기
		String privateKeyName = "private.pem";
		PrivateKey privateKey = Service.GenerateKeyService.readPrivateKeyFromPemFile(privateKeyName);

		//sign
		String jwt = Jwts.builder()
				.setHeader(headers)
				.setClaims(payloads)
				.setSubject("did")
				.signWith(SignatureAlgorithm.ES256, privateKey)
				.compact();
		 
		return jwt;
		
	}
		
}
