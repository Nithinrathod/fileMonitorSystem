package com.tcs.fileMonitorSystem;

public class FileNameValidator {

	public static boolean isValid(String name) {
		if(name.contains("claim_")) {
			return true;
		}
		return false;
	}
	public static boolean supportedFormat(String fileName) {
		return fileName.endsWith(".txt") ||
				fileName.endsWith(".pdf") || 
				fileName.endsWith(".docx") || 
				fileName.endsWith(".csv") || 
				fileName.endsWith(".xlsx") ||
				fileName.endsWith(".json");
	}
}
