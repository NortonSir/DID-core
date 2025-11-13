package Util;

import java.io.IOException;

import org.web3j.crypto.CipherException;
import org.web3j.crypto.Credentials;
import org.web3j.crypto.Wallet;
import org.web3j.crypto.WalletFile;
import org.web3j.protocol.Web3j;
import org.web3j.protocol.http.HttpService;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

public class Util {
	
	static Web3j web3j;
	static Credentials credentials;
	
	
	/**
	 * 블록체인 접속 - 주소
	 * @return
	 */
	public static Web3j createWeb3j() {
		
		//String blockchain_address = "http://localhost:8552";	// C:\poa_210531
		String blockchain_address = "http://20.194.47.100:8552";	// did_bc  20.194.47.100:2286
		
		web3j = Web3j.build(new HttpService(blockchain_address));
		
		if (web3j != null) { 
			return web3j;
			
		} else {
			System.out.println("블록체인 연결 실패");
			return null;
			
		}
	}
	
	
	/**
	 * ethereum Account 정보 가져오기 ( 트랜잭션 전송에 필요한 메인 계정(0번 계정) 정보
	 * @return
	 */
	public static Credentials loadCredential() {
		
		String password = "30bc88acc4c815be44bc88";
		String source = "{\"address\":\"e8c595c4eb877103b6c8fc60aa802bfd9ed8a422\",\"crypto\":{\"cipher\":\"aes-128-ctr\",\"ciphertext\":\"01bb17c7a42ed54a583512d8f5815f1c9393ef1ad9cc68aa5dab2e4450e7783b\",\"cipherparams\":{\"iv\":\"9852d730f29aba3f8cdcb69e9fd0e0c4\"},\"kdf\":\"scrypt\",\"kdfparams\":{\"dklen\":32,\"n\":262144,\"p\":1,\"r\":8,\"salt\":\"23ba385aef8ac6ba4e008dd9397c1b6cdfed0c4ace896fb1ffd0e30f00812b6d\"},\"mac\":\"9e5dbe5750cc6ac0df4d4aa7dcf5cecf7cada82b1a33e0b1a19fe3f72e1c1a9b\"},\"id\":\"55a54bbc-531e-4515-9e7f-06b478b05d82\",\"version\":3}";
	
		ObjectMapper objectMapper = new ObjectMapper();
		
		try {
			WalletFile walletFile = objectMapper.readValue(source, WalletFile.class);
			
			if (walletFile != null) {
					return Credentials.create(Wallet.decrypt(password, walletFile));
					
				} else {
					System.out.println("ethAccount[0] 없음");
				}
			} catch (IOException | CipherException e) {
				e.printStackTrace();
				System.out.println(e.getLocalizedMessage());
			}		
			return null;
		
		}
	
	
	
	// hex string to byte[]
	/*
	 public static byte[] hexToByteArray(String hex) {
	     if (hex == null || hex.length() == 0) {
	         return null;
	     }
	     byte[] ba = new byte[hex.length() / 2];
	     for (int i = 0; i < ba.length; i++) {
	         ba[i] = (byte) Integer.parseInt(hex.substring(2 * i, 2 * i + 2), 16);
	     }
	     return ba;
	 }
	 */
	
	 
	 
	 // = = = = = = = = = = = = = = = = = = = = = = = = = = = = = =
	 // 연결 확인
	 
	 public static Web3j createWeb3jInstance() {

		 if (web3j != null) {
			 return web3j;
		 } else {
			 web3j = createWeb3j();
			 
			return web3j;
		 }
		 
	 }
	
	 
	 public static Credentials createCredential() {
		 
		 if (credentials != null) {
			 return credentials;
		 } else {
			 credentials = loadCredential();
			 return credentials;
		 }
		
	 }
		 
		 

}


