package com.tcs.fileMonitorSystem;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;



public class FileMover {
	
	private static final Logger log = LogManager.getLogger(FileMover.class);
	/*
	 * create directory if not present -> Get the destination file location 
	 * -> Move the file from source to destination.
	 */
	public static void moveFile(Path source, Path targetDir) {
		
		try {
			Files.createDirectories(targetDir);
			Path target = targetDir.resolve(source.getFileName());
			Files.move(source, target,
	                StandardCopyOption.ATOMIC_MOVE);
			log.info("Moved file from {} to {}", source.toAbsolutePath(), target.toAbsolutePath());
		} catch(Exception e) {
			log.error("Error moving file from {} to {}. Reason {}", source.toAbsolutePath(), targetDir.toAbsolutePath(), e.getMessage());
		}
	}

}
