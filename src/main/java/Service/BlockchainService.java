package Service;

import java.io.IOException;
import java.math.BigInteger;
import java.security.InvalidAlgorithmParameterException;
import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;
import java.util.concurrent.ExecutionException;

import org.web3j.crypto.CipherException;
import org.web3j.crypto.Credentials;
import org.web3j.crypto.WalletUtils;
import org.web3j.protocol.Web3j;
import org.web3j.tx.gas.ContractGasProvider;
import org.web3j.tx.gas.DefaultGasProvider;

import Wrapper.DIDJwtContract;

import Util.Util;

public class BlockchainService {

	
	static Web3j web3j;
	static Credentials credentials;
	static ContractGasProvider contractGasProvider = new DefaultGasProvider();
	
	static DIDJwtContract DIDJwtContract;
	static String SCAddress = null;
	
	
	
	/**
	 * 스마트 컨트랙트 배포 ( 스마트 컨트랙트 주소는 현재 하드코딩되어 사용 중  Service.SmartcontractService.getSCAddress();)
	 */
	public static void SmartcontractDeploy() {
		
		Web3j w3j = Util.createWeb3jInstance();
		Credentials creden = Util.createCredential();
		
		Wrapper.DIDJwtContract  DIDWrapper = null;
		try {
			DIDWrapper = Wrapper.DIDJwtContract.deploy(w3j, creden, contractGasProvider).sendAsync().get();
			
			System.out.println(DIDWrapper.getContractAddress());
		} catch (InterruptedException | ExecutionException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		
	}
	
	
	/**
	 * ethereum Account 생성  (DID ID 식별자로 사용)
	 * @return
	 */
	public static String createNewEthAccount(String userID) {
		
		//String account = null;
		//String pw = "1234";  // 계정 생성을 위한 비밀번호 / 생성된 계정은 식별자로만 사용되나 사용자에 맞는 비밀번호로 변경이 필요
		
		try {
			String walletAccount = WalletUtils.generateFullNewWalletFile(userID, null);
			String utcAcc = walletAccount.toString();
			System.out.println("utc + account: " + utcAcc);
			
			String[] accArray = utcAcc.split("--");
			
			for (int i = 0; i < accArray.length; i++) {
				System.out.println("-=-=-=-=-=-=--=-=-=-=-=-=-=-=-=-=-=-");
				System.out.println(accArray[i]);
			}
			
			String ethAccount = accArray[2];
			String newAccount = "0x" + ethAccount.substring(0, ethAccount.length() - 5);
			
			System.out.println("ethAccount: " + newAccount);
			
			return newAccount;
			
		} catch (NoSuchAlgorithmException | NoSuchProviderException | InvalidAlgorithmParameterException
				| CipherException | IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		
		return null;
	}
	
	
	/**
	 * 블록체인 메인 계정(DID 발급자로 사용할 메인 계정 조회 -> 트랜잭션 전송, 블록체인 블록 생성에 사용되는 계정), DID Issuer
	 * @return
	 */
	public static String getEthAccounts() {

		web3j = Util.createWeb3jInstance();
		
		if (web3j != null) {
			
			String account0 = null;
			
			try {
				account0 = web3j.ethAccounts().send().getAccounts().get(0);
				System.out.println(account0);
				
			} catch (IOException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
			
			return account0;
		} else {
			
			return null;
		}
	}
	
	
	/**
	 * 트랜잭션 조회 ( DID 생성 페이지에서 트랜잭션의 저장 확인 용으로 사용)
	 * @param txHash
	 * @return
	 */
	public static String ethGetTransaction(String txHash) {
				
		web3j = Util.createWeb3jInstance();
		
		if (web3j != null) {
			
			String blockNum = null;
			
			try {
				blockNum = web3j.ethGetTransactionReceipt(txHash).sendAsync().get().getTransactionReceipt().get().getBlockNumber().toString();
				return blockNum;
			} catch (InterruptedException | ExecutionException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
		}
		
		return null;
		
	}
}
