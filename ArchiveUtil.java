package com.tcs.fileMonitorSystem;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class ArchiveUtil {
	
	public static final Logger log = LogManager.getLogger(ArchiveUtil.class);
	public static void archiveFile(Path sourceFile, Path BaseDir) {
		Path ARCHIVE = BaseDir.resolve("claims_archive");
		try {
            String timeStamp = LocalDateTime.now()
                    .format(DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss"));
            
            Path archiveDir = BaseDir.resolve(ARCHIVE);

            Files.createDirectories(archiveDir);
            Path timeStampDir = BaseDir.resolve(timeStamp);

            Files.createDirectories(timeStampDir);
            Path timeStampDirFile = timeStampDir.resolve(sourceFile.getFileName());
            
            
            Files.move(sourceFile, timeStampDirFile,
                    StandardCopyOption.ATOMIC_MOVE);
            
            log.info("Moved File {} from {} to {}", sourceFile.getFileName(), sourceFile, timeStampDirFile);
            
		}catch (Exception e) {
			log.error("Archive Failed : "+e.getMessage());
		}
	}
}
