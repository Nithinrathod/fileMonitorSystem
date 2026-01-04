package com.tcs.fileMonitorSystem;

import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.WatchEvent;
import java.nio.file.WatchKey;
import java.nio.file.WatchService;
import static java.nio.file.StandardWatchEventKinds.ENTRY_CREATE;


import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;



public class DirectorWatcher {
	
	private static final Path BaseDir = Paths.get("claims_processing");
	private static final Path INCOMING = BaseDir.resolve("incoming_claims");
	private static final Path PROCESSING = BaseDir.resolve("processing_claims");
	private static final Path PROCESSED = BaseDir.resolve("processed_claims");
	private static final Path ERROR = BaseDir.resolve("error_claims");
	private static final Path ARCHIVE = BaseDir.resolve("claims_archive");
	public static final Logger log = LogManager.getLogger(DirectorWatcher.class);
	
	public static void main(String[] args) throws Exception {
		log.info("Logging is working.");
		
		createDirectories();
		
		WatchService watchService = FileSystems.getDefault().newWatchService();
        INCOMING.register(watchService, ENTRY_CREATE);
        
        
		log.info("Monitoring on {} for incoming files", INCOMING.toAbsolutePath());
		
		while(true) {
			
			WatchKey key = watchService.take();
			
			for(WatchEvent<?> event : key.pollEvents()) {
				
				Path fileName = (Path) event.context();
				String name = fileName.toString();
				
				log.info("New file arrived {} ",name);
				
				if(FileNameValidator.supportedFormat(name) && FileNameValidator.isValid(name)) {
					log.info("File is valid");
					Thread.sleep(500);
					Path incomingFile = INCOMING.resolve(fileName);
					FileStabilizer.waitForCompleteWrite(incomingFile);
					log.info("File is stabilized");
					PipelineService.validProcessPipeline(fileName, INCOMING, PROCESSING, PROCESSED, ERROR);
					Path processedFile = PROCESSED.resolve(fileName);
					log.info("File before archived");
					//Path processedFile = PROCESSED.resolve(incomingFile.getFileName());
		            if (Files.exists(processedFile)) {
		                Archiver.archive(processedFile, ARCHIVE);
		                log.info("Archived file: " + processedFile.getFileName());
		            }
				}else {
					log.info("File is not Valid");
					PipelineService.InvalidProcessPipeline(fileName, INCOMING, ERROR);
				}
			}
			
			key.reset();
		}
		
	}

	private static void createDirectories() {
		
		try
		{
			if (Files.exists(BaseDir) && Files.isDirectory(INCOMING) && Files.isDirectory(PROCESSING) && Files.isDirectory(PROCESSED) && Files.isDirectory(ERROR)) {
				log.info("claims_processing Directory & sub - directories is already present at {}", BaseDir.toAbsolutePath());
			} else {
				log.info("Directory is not found, creating - {} ", BaseDir.toAbsolutePath());
				Files.createDirectories(BaseDir);
				Files.createDirectories(INCOMING);
				Files.createDirectories(PROCESSING);
				Files.createDirectories(PROCESSED);
				Files.createDirectories(ERROR);
				log.info("Directory & sub-directories is created at - {}", BaseDir.toAbsolutePath());
			}
	
		}catch(Exception e) {
			log.error("Unable to create directory {}. Reason {}", BaseDir.toAbsolutePath(), e.getMessage(), e);
		}
		
	}
}
