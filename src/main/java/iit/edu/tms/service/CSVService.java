package iit.edu.tms.service;

import iit.edu.tms.exception.CSVImportException;
import iit.edu.tms.model.CSVImportResult;

public interface CSVService {
    CSVImportResult importParticipantsFromCSV(String csvPath) throws CSVImportException;
}
