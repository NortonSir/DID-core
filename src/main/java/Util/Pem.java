package Util;

import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.security.Key;

import org.bouncycastle.util.io.pem.PemObject;
import org.bouncycastle.util.io.pem.PemWriter;

/**
 *  KeyPair 생성을 위한
 * @author 
 *
 */
public class Pem {
	
	private PemObject pemObject;
	
	
	public Pem(Key key, String description) {
		
		this.pemObject = new PemObject(description, key.getEncoded());
	}
	
	public void write(String filename) {
		
		PemWriter pemWriter = null;
		
		try {
			pemWriter = new PemWriter(new OutputStreamWriter(new FileOutputStream(filename)));
		} catch (FileNotFoundException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		
		
		try {
			try {
				pemWriter.writeObject(this.pemObject);
			} catch (IOException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
		} finally {
			try {
				pemWriter.close();
			} catch (IOException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
		}
		
		
		
	}

}
