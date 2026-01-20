package com.westeros.diagnostics.runners;

import com.westeros.diagnostics.services.contract.Diagnostics;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class DiagnosticsRunner implements IRunDiagnoses {

    private final List<IDiagnose> diagnoses;

    @Override
    public List<Diagnostics> runAll() {
        return diagnoses.stream()
                .map(this::executeSafe)
                .toList();
    }

    private Diagnostics executeSafe(IDiagnose diagnose) {
        try {
            var raw = diagnose.run();
            var resolved = raw == null ? new Diagnostics() : raw;
            fillMissing(resolved, diagnose);
            return resolved;
        } catch (Exception ex) {
            return failure(diagnose, ex.getMessage());
        }
    }

    private void fillMissing(Diagnostics diagnostics, IDiagnose diagnose) {
        if (diagnostics.getName() == null) {
            diagnostics.setName(diagnose.getName());
        }
        if (diagnostics.getDescription() == null) {
            diagnostics.setDescription(diagnose.getDescription());
        }
    }

    private Diagnostics failure(IDiagnose diagnose, String message) {
        var failed = new Diagnostics();
        failed.setName(diagnose.getName());
        failed.setDescription(diagnose.getDescription());
        failed.setSuccess(false);
        failed.setErrorMessage(message);
        return failed;
    }
}
