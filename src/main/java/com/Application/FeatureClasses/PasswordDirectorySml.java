package com.Application.FeatureClasses;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.Date;
import java.util.Iterator;
import java.util.List;
import java.util.regex.Pattern;

import org.springframework.stereotype.Component;

import com.Application.POJO.PasswordPOJO;
import com.Application.interfaces.PasswordSmlInterface;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.MappingIterator;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SequenceWriter;
import com.fasterxml.jackson.dataformat.smile.SmileFactory;
import com.fasterxml.jackson.dataformat.smile.SmileGenerator;
import com.fasterxml.jackson.dataformat.smile.databind.SmileMapper;


@Component
public class PasswordDirectorySml implements PasswordSmlInterface {
	
	private static final String passwordDirectoryPath = "passwordDirectory.sml";
	private static boolean APP_RUNNING_STATUS = false;
	
	//Mapper object is also accepting single password entry in the file.
	
	
	//private static final ObjectMapper SMILE_MAPPER = new ObjectMapper(new SmileFactory())
    //        .enable(DeserializationFeature.ACCEPT_SINGLE_VALUE_AS_ARRAY);
	private File passDirectoryFile;
	private static final String EMAIL_REGEX;
	private static final Pattern EMAIL_PATTERN;
	private static SmileMapper SMILE_MAPPER;
	private List<PasswordPOJO> passwordEntries;
	
	static {
		EMAIL_REGEX = 
		        "^[a-zA-Z0-9_+&*-]+(?:\\.[a-zA-Z0-9_+&*-]+)*@" + 
		        "(?:[a-zA-Z0-9-]+\\.)+[a-zA-Z]{2,7}$";
	    // Pre-compile the pattern for optimal performance
		EMAIL_PATTERN = Pattern.compile(EMAIL_REGEX);
		SmileFactory factory = SmileFactory.builder()
			    .enable(SmileGenerator.Feature.CHECK_SHARED_STRING_VALUES)
			    .build();

		SMILE_MAPPER = new SmileMapper(factory);
		
	}
	
	

	/**
	 * @return the passwordEntries
	 */
	public List<PasswordPOJO> getPasswordEntries() {
		return passwordEntries;
	}




	/**
	 * @param passwordEntries the passwordEntries to set
	 */
	public void setPasswordEntries(List<PasswordPOJO> passwordEntries) {
		this.passwordEntries = passwordEntries;
	}




	/**
	 * @return the aPP_RUNNING_STATUS
	 */
	public static boolean isAPP_RUNNING_STATUS() {
		return APP_RUNNING_STATUS;
	}




	/**
	 * @param aPP_RUNNING_STATUS the aPP_RUNNING_STATUS to set
	 */
	public static void setAPP_RUNNING_STATUS(boolean aPP_RUNNING_STATUS) {
		APP_RUNNING_STATUS = aPP_RUNNING_STATUS;
	}





	/**
	 * @return the smileMapper
	 */
	public static ObjectMapper getSmileMapper() {
		return SMILE_MAPPER;
	}




	public PasswordDirectorySml() {
		System.out.println("Calling PasswordDirectorySml constructor.");
		System.out.println(createSmlFile());
		System.out.println(passDirectoryFile.getAbsolutePath());
		initalizeListFromSml();
		System.out.println(getPasswordEntries());
	}

	
	
	
	@Override
	public String createSmlFile() {
		try {
			passDirectoryFile = new File(passwordDirectoryPath);
			if(!passDirectoryFile.exists()) {
				passDirectoryFile.createNewFile();
				return "New file created for user";
			}else {
				return "File already exists, skipping creation.";
			}
		}catch(IOException e) {
			return e.getMessage();
		}
	}




	@Override
	public boolean addNewEntry(PasswordPOJO passwordEntry) {
		
		if(!checkForExistingEntry(passwordEntry)) {
			//byte[] smileBytes;
			try {
//				smileBytes = SMILE_MAPPER.writeValueAsBytes(passwordEntry);
//		        // 2. Deserialize Smile binary bytes back to object
//				PasswordPOJO deserializedUser = SMILE_MAPPER.readValue(smileBytes, PasswordPOJO.class);
//				SMILE_MAPPER.writeValue(passDirectoryFile, deserializedUser);
//				getPasswordEntries().add(deserializedUser);
				
				try (FileOutputStream fos = new FileOutputStream(passDirectoryFile, true);
					     SequenceWriter writer = SMILE_MAPPER.writer().writeValues(fos)) {
					    writer.write(passwordEntry);
				}
				getPasswordEntries().add(passwordEntry);
				return true;
			} catch (JsonProcessingException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			} catch (IOException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
			return false;
		}else {
			return false;
		}
	}

	@Override
	public boolean updateAnEntry(String applicationName, String emailAddress, String updatedPassword) {
		 boolean recordFound = false;

		 try {
	        if(getPasswordEntries().size()>0) {
		        // 2. Find the specific record and update its attributes
		        for (PasswordPOJO record : passwordEntries) {
		            if (record.getApplicationName().equals(applicationName) &&
		            		record.getEmailAddress().equals(emailAddress)) {

		                recordFound = true;
		            	String currentPassword = record.getPassword();
		            	
		            	record.setLastPassword(currentPassword);	
		            	record.setDateOfCreation(new Date().toString());
		     
		                if (updatedPassword != null) record.setPassword(updatedPassword);
		                SMILE_MAPPER.writeValue(passDirectoryFile, record);
		                return true; // Exit loop once the target row is updated
		            }
		            
		        }
	
		        if (!recordFound) {
		            throw new IllegalArgumentException("Record was not found in the CSV.");
		        }
		        
	        }
		 }catch(IOException e) {
			 System.err.print(e.getMessage());
		 }
	     return false;
	}
	

	@Override
	public boolean checkForExistingEntry(PasswordPOJO passwordEntry) {
		if(!getPasswordEntries().isEmpty()) {
			try {
			     Iterator<PasswordPOJO> itr = getPasswordEntries().iterator();
			     
			     while(itr.hasNext()) {
			    	 PasswordPOJO current = itr.next();   	 
					 if(escapeSpecialCharacters(current.getApplicationName()).equals(passwordEntry.getApplicationName()) &&
						escapeSpecialCharacters(current.getEmailAddress()).equals(passwordEntry.getEmailAddress())) {
						 System.out.println("The entry is a duplicate");
						 return true;
					 }
				 }
			 }catch(Exception e) {e.printStackTrace();}
		}
		
		return false;
	}

	@Override
	public boolean initalizeListFromSml() {
		passwordEntries = new ArrayList<PasswordPOJO>();
		if(passDirectoryFile.exists() && passDirectoryFile.length()>0) {
			try {
				try (MappingIterator<PasswordPOJO> it = SMILE_MAPPER.readerFor(PasswordPOJO.class).readValues(passDirectoryFile)) {
			        setPasswordEntries(it.readAll());
			    }
			} catch (JsonProcessingException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			} catch (IOException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
			return false;
		}
		return false;
	}

	@Override
	public boolean checkIfValidEmailAddress(String emailAddress) {
		if(!emailAddress.isEmpty()) {
			 return EMAIL_PATTERN.matcher(emailAddress).matches();
			 }
		return false;
	}

	@Override
	public boolean writeBackToFile(PasswordPOJO passwrodEntry) {
		try {
			SMILE_MAPPER.writeValue(passDirectoryFile, passwrodEntry);
			return true;
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		return false;
	}

	@Override
	public List<PasswordPOJO> userSearchForRecords(String applicationName, String emailAddress) {
		List<PasswordPOJO> searchResults = new ArrayList<PasswordPOJO>();
		int queryPassed = 0;
		if(applicationName.isBlank() && emailAddress.isBlank()){
			queryPassed = 0;
		}else if(!applicationName.isBlank() && emailAddress.isBlank()) {
			queryPassed = 1;
		}else if(applicationName.isBlank() && !emailAddress.isBlank()) {
			queryPassed = 2;
		}else {
			queryPassed = 3;
		}
		
		
		System.out.println("Query selected: " + queryPassed);
		switch(queryPassed) {
			case 0: 
				break;
			case 1:
				for(PasswordPOJO entries : getPasswordEntries()) {
					if(entries.getApplicationName().toLowerCase().equals(applicationName.toLowerCase())) {
						searchResults.add(entries);
					}else {continue;}
				}break;
			case 2:
				for(PasswordPOJO entries : getPasswordEntries()) {
					if(entries.getEmailAddress().toLowerCase().equals(emailAddress.toLowerCase())) {
						searchResults.add(entries);
					}else {continue;}
				}break;
			case 3:
				for(PasswordPOJO entries : getPasswordEntries()) {
					if(entries.getApplicationName().toLowerCase().equals(applicationName.toLowerCase()) || entries.getEmailAddress().toLowerCase().equals(emailAddress.toLowerCase())) {
						searchResults.add(entries);
					}else {continue;}
				}break;
		} 
		
		return searchResults;
	}

	@Override
	public boolean deleteAnEntry(String applicationName, String emailAddress) {

		boolean recordFound = false;
		PasswordPOJO deleteEntry = new PasswordPOJO();
        if(getPasswordEntries().size()>0) {
	        // 2. Find the specific record and update its attributes
	        for (PasswordPOJO record : getPasswordEntries()) {
	            if (record.getApplicationName().equals(applicationName) &&
	            		record.getEmailAddress().equals(emailAddress)) {
	            	deleteEntry = record;
	                recordFound = true;
	                break; // Exit loop once the target row is updated
	            }
	        }
	        
	        getPasswordEntries().remove(deleteEntry);
	        
	        saveFile();
	        if (!recordFound) {
	            System.err.print("Record was not found in the CSV.");
	            return false;
	        }
        }
        return true;
	}
	



	@Override
	public boolean saveFile() {
		System.out.println(getPasswordEntries());
        try {
        	byte[] smileBytes = SMILE_MAPPER.writeValueAsBytes(getPasswordEntries());
			Files.write(passDirectoryFile.toPath(), smileBytes, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
			return true;
        } catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
			return false;
		}
	}

	
	
	private String escapeSpecialCharacters(String data) {
        String escapedData = data.replaceAll("\"", "\"\"");
        if (data.contains(",") || data.contains("\"") || data.contains("\n")) {
            escapedData = "\"" + escapedData + "\"";
        }
        return escapedData;
    }



}
