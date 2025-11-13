package Service;

import java.io.IOException;
import java.math.BigInteger;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;

import org.web3j.abi.EventValues;
import org.web3j.crypto.Credentials;
import org.web3j.protocol.Web3j;
import org.web3j.protocol.core.methods.response.EthSendTransaction;
import org.web3j.protocol.core.methods.response.TransactionReceipt;
import org.web3j.tuples.generated.Tuple3;
import org.web3j.tuples.generated.Tuple4;
import org.web3j.tx.RawTransactionManager;
import org.web3j.tx.TransactionManager;
import org.web3j.tx.gas.ContractGasProvider;
import org.web3j.tx.gas.DefaultGasProvider;
import org.web3j.tx.response.NoOpProcessor;
import org.web3j.tx.response.QueuingTransactionReceiptProcessor;
import org.web3j.tx.response.TransactionReceiptProcessor;

import Util.Util;
import Wrapper.DIDJwtContract;

public class SmartcontractService {
	
	
	static Web3j web3j;
	static Credentials credentials;
	static ContractGasProvider contractGasProvider = new DefaultGasProvider();
	
	static String contractAddress = null;
	static DIDJwtContract DIDJwtContractLoad = null;
	
	
	

	/**
	 * 스마트 컨트랙트를 이용하여 데이터 저장
	 * @param ethAccount
	 * @param id
	 * @param iss
	 * @param documentData
	 * @return
	 */
	public static String setDidJwt(
			String ethAccount, String id, String iss, String documentData) {
		
		
		String txHash = null;
		TransactionReceipt transactionReceipt = null;
		
		createDidJwtContract();
		
		try {
			
			transactionReceipt = DIDJwtContractLoad.setJwt(ethAccount, id, iss, documentData).sendAsync().get();
		
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
				
		txHash = transactionReceipt.getTransactionHash();
		
		if (txHash != null) {
			return txHash;
		} else {
			return null;
		}
		
	}

	
	/**
	 * DID ID (ethaccount)로 데이터 조회
	 * @param ethAccount
	 * @return
	 */
	public static Tuple3<String, String, String> getDidJwt(String ethAccount) {
		
		createDidJwtContract();
		
		Tuple3<String, String, String> jwtInfo = null;
		
		String check = null;
		System.out.println(check);
		try {
			check = DIDJwtContractLoad.getJwt(ethAccount).sendAsync().get().getValue3();
			System.out.println(check);
		} catch (InterruptedException | ExecutionException | StringIndexOutOfBoundsException e1) {
			// TODO Auto-generated catch block
			e1.printStackTrace();
			System.out.println(e1);
			
		} 
		
		if (check != null) {
		
		try {
			
			jwtInfo = DIDJwtContractLoad.getJwt(ethAccount).sendAsync().get();

			String jwtId = jwtInfo.getValue1();
			String jwtIss = jwtInfo.getValue2();
			String jwtDocumentData = jwtInfo.getValue3();
						
			System.out.println("----------------------------");
			System.out.println("DID_Doc - id: " + jwtId + "\n"
							+ "DID_Doc - jwtIss: " + jwtIss + "\n"
							+ "DID_Doc - jwtDocumentData: " + jwtDocumentData);

		} catch (InterruptedException | ExecutionException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		
		} else {
			
			return null;
		}
		
		return jwtInfo;
		
	}
	
	
	// =====================================================
	
	/**
	 * Wrapper 파일 불러오기 (스마트 컨트랙트 사용을 위한)
	 * @return
	 */
	private static DIDJwtContract createDidJwtContract() {
				

//		web3j = Util.createWeb3jInstance();
//		credentials = Util.createCredential();
//		
//		if (web3j != null && credentials != null) {
//				
//				getSCAddress();
//				
//				DIDJwtContractLoad = DIDJwtContract.load(contractAddress, web3j, credentials, contractGasProvider);
//				
//				System.out.println("contractAddress: " + DIDJwtContractLoad.getContractAddress());
//				
//				return DIDJwtContractLoad;
//			
//		} else {
//			return null;
//		}

		web3j = Util.createWeb3jInstance();
		credentials = Util.createCredential();
		
		if (web3j != null && credentials != null) {
		
			getSCAddress();
			
			TransactionManager txManager = new RawTransactionManager(web3j, credentials, 40, 500);		// TrnsactionManager 추가 220222
			
			DIDJwtContractLoad = DIDJwtContract.load(contractAddress, web3j, txManager, contractGasProvider);
	
			return DIDJwtContractLoad;
		
		} else {
			return null;
		}
			
	}
	
	/**
	 * 배포된 스마트 컨트랙트 주소 ( DB 저장 후 사용, 관리 예정이며 현재는 하드코딩하여 사용 중 )
	 * @return
	 */
	private static String getSCAddress() {
		
		//contractAddress = "0x46bffbe6403d4c9bb6cda458a4d6251a9f4d9d22";	// 0526 contract
		//contractAddress = "0x0342c1b3e6fedc8a561536079076f6cc967dfb81";		//0617 contract
		//contractAddress = "0xefd7e8122f572f1bc37fe67ae9af7fc784174e96";		//0702 contract
		//contractAddress = "0x46bffbe6403d4c9bb6cda458a4d6251a9f4d9d22";			// did_bc
		//contractAddress = "0x46bffbe6403d4c9bb6cda458a4d6251a9f4d9d22";			// poa_220125
		//contractAddress = 0xd2fdb2ef4bbba8eeff422211ffde607b123946a7   0x5932bde538256beaab45f23abd1f47983d8f98bb
		//contractAddress = "0x5932bde538256beaab45f23abd1f47983d8f98bb";
		contractAddress = "0x019287a968076c1b7e52ae35cd48bcafe0d61ea6";
		
		return contractAddress;
	}

}
