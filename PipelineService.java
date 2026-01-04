package com.tcs.fileMonitorSystem;

import java.nio.file.Files;
import java.nio.file.Path;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class PipelineService {
	
	public static final Logger log = LogManager.getLogger(PipelineService.class);
	
	public static void validProcessPipeline(Path fileName, Path INCOMING, Path PROCESSING, Path PROCESSED, Path ERROR) {

	    Path incomingFile   = INCOMING.resolve(fileName);
	    Path processingFile = PROCESSING.resolve(fileName);

	    try {
	    	// Stage 1: INCOMING -> PROCESSING
		    FileMover.moveFile(incomingFile, PROCESSING);
		    log.info("Pipeline: moved to PROCESSING {}", PROCESSING);


		     // Stage 2: PROCESSING -> PROCESSED
		     FileMover.moveFile(processingFile, PROCESSED);
		     log.info("Pipeline: moved to PROCESSED {}", PROCESSED);

	    } catch (Exception e) {
	        log.error("Pipeline failed for {}. Sending to ERROR. Reason {}",
	                fileName, e.getMessage(), e);

	        // safe fail — move whatever exists
	        if (Files.exists(incomingFile)) {
	            FileMover.moveFile(incomingFile, ERROR);
	        } else if (Files.exists(processingFile)) {
	            FileMover.moveFile(processingFile, ERROR);
	        }
	    }
	}
	
	public static void InvalidProcessPipeline(Path fileName, Path INCOMING, Path ERROR) {

	    Path incomingFile = INCOMING.resolve(fileName);
	    try {

	    	// Stage 1: INCOMING -> ERROR
		    FileMover.moveFile(incomingFile, ERROR);
		    log.info("Pipeline: moved to PROCESSING {}", ERROR.toAbsolutePath());

	    } catch (Exception e) {
	        log.error("Pipeline failed for {}. Sending to ERROR. Reason {}",
	                fileName, e.getMessage(), e);

	        // safe fail — move whatever exists
	        if (Files.exists(incomingFile)) {
	            FileMover.moveFile(incomingFile, ERROR);
	        }
	    }
	}
	
	

}

