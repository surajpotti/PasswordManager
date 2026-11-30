package com.Application.interfaces;

import java.util.List;

import com.Application.POJO.PasswordPOJO;

public interface PasswordSmlInterface {
	public String createSmlFile();
	public boolean addNewEntry(PasswordPOJO passwordEntry);
	public boolean updateAnEntry(String applicatioName, String emailAddress, String updatedPassword);
	public boolean checkForExistingEntry(PasswordPOJO passwordEntry);
	public boolean initalizeListFromSml();
	public boolean checkIfValidEmailAddress(String emailAddress);
	public boolean writeBackToFile(PasswordPOJO passwrodEntry);
	public List<PasswordPOJO> userSearchForRecords(String applicationName, String emailAddress);
	public boolean deleteAnEntry(String applicationName, String emailAddress);
	public boolean saveFile();
}

