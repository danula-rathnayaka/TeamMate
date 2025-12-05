package iit.edu.tms.service.task;

import iit.edu.tms.exception.CSVImportException;
import iit.edu.tms.model.Participant;
import iit.edu.tms.service.result.ParseResult;
import iit.edu.tms.util.CSVParticipantParser;

import java.util.Set;
import java.util.concurrent.Callable;
import java.util.logging.Level;
import java.util.logging.Logger;

public class ParticipantParseTask implements Callable<ParseResult> {
    private final String line;
    private final int lineNumber;
    private final Set<String> idSet;
    private final Set<String> emailSet;
    private final Logger logger;

    public ParticipantParseTask(String line,
                                int lineNumber,
                                Set<String> idSet,
                                Set<String> emailSet,
                                Logger logger) {
        this.line = line;
        this.lineNumber = lineNumber;
        this.idSet = idSet;
        this.emailSet = emailSet;
        this.logger = logger;
    }

    @Override
    public ParseResult call() {  // SQ UPD - 2.1.7.1.1
        try {
            if (line == null || line.trim().isEmpty()) {
                return ParseResult.error("Line " + lineNumber + ": empty line", lineNumber);
            }

            String[] cols = line.split(",", -1);
            Participant p;
            try {
                p = CSVParticipantParser.parse(cols, lineNumber); // SQ UPD - 2.1.7.1.2 & 2.1.7.1.3
            } catch (CSVImportException e) {
                // parsing/validation error -> return error result
                return ParseResult.error(e.getMessage(), lineNumber);
            }

            boolean idAdded = idSet.add(p.getId());
            boolean emailAdded = emailSet.add(p.getEmail());

            if (!idAdded && !emailAdded) {
                // both duplicates
                return ParseResult.duplicateBoth(p.getId(), p.getEmail(), lineNumber);
            } else if (!idAdded) {
                return ParseResult.duplicateId(p.getId(), lineNumber);
            } else if (!emailAdded) {
                return ParseResult.duplicateEmail(p.getEmail(), lineNumber);
            }

            // success - return parsed participant
            return ParseResult.success(p, lineNumber); // SQ UPD - 2.1.7.1.4

        } catch (Exception ex) {
            // Defensive catch: never let a task throw unchecked exceptions that crash the pool
            logger.log(Level.SEVERE, "Unexpected error while parsing line " + lineNumber, ex);
            return ParseResult.error("Line " + lineNumber + ": " + ex.getMessage(), lineNumber);
        }
    }
}
