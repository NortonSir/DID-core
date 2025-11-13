package Util;

import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.json.simple.JSONObject;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.stream.JsonReader;

public class FileUtil {
	
	public static String[] strSplit(String string) {
		
		String[] stringArray = new String[3];
		
		stringArray = string.split("[.]");
		
		for (int i = 0; i < stringArray.length; i++) {
			System.out.println("<<<<<<<<<<<");
			System.out.println(stringArray[i]);
			
		}
		
		return stringArray;
	}
	
	
	public static void fileWriter(Map<String, Object> object, String ID, String file) {
		
		
		String filePath = "C:\\_DID_Document\\"; 	//상대경로 변경 해야 함.
		String fileName = filePath + ID + "_" + file + ".json";
		
		Gson gson = new GsonBuilder().setPrettyPrinting().create();
		String json = gson.toJson(object);
		
		FileWriter writer = null;
		
		try {
			writer = new FileWriter(fileName);
			writer.write(json);
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} finally {
			try {
				writer.close();
			} catch (IOException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
		}
		
		
	}
	
	
	public static List<String> fileReader(String ID) {
		
		String filePath = "C:\\_DID_Document\\";
		Path fileName = Paths.get(filePath + ID + ".json");
		
		Charset cs = StandardCharsets.UTF_8;
		
		List<String> list = new ArrayList<String>();
		
		try {
			list = Files.readAllLines(fileName, cs);
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		
		for(String readLine : list) {
			System.out.println("readLine: " + readLine);
		}
		

		return list;

		
	}

	/*
	public static Map<String, Long> listToMap(List<String> list) {
		
		
		int index = 0;
		
		Map<String, Long> hashMap = new HashMap<String, Long>();
		
        hashMap = list.stream()
            	.collect(Collectors.groupingBy( arg -> arg, HashMap::new, Collectors.counting()));
            System.out.println("hashMap: " + hashMap);
		
		
		return hashMap;
		
	}
	*/
	
	
	public static JsonObject readJsonObjectFile(String ID, String file) {
				
		String fileName = "C:\\_DID_Document\\" + ID + "_" + file +  ".json";
		
		Gson gson = new Gson();
		
		JsonObject obj = null;
		
		try {
			
			JsonReader rd = new JsonReader(new FileReader(fileName));
			obj = gson.fromJson(rd, JsonObject.class);
			
			System.out.println("\"typ\" : " + obj.get("typ"));
			
			Set<Map.Entry<String, JsonElement>> element = obj.entrySet();
			for (Map.Entry<String, JsonElement> entry : element) {
				System.out.println("key: " + entry.getKey());
				System.out.println("value: " + entry.getValue() + "\n");
			}
			
			for (Map.Entry<String, JsonElement> entry : obj.entrySet()) {
				System.out.println("key: " + entry.getKey());
				System.out.println("value: " + entry.getValue() + "\n");
				
			}
		} catch (FileNotFoundException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		
		return obj;
	}
	


}
