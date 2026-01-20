package com.westeros.diagnostics.runners;

import com.westeros.diagnostics.services.contract.Diagnostics;
import org.springframework.stereotype.Component;

import java.io.File;
import java.nio.file.FileSystems;
import java.util.Iterator;

@Component
public class DiskSpaceDiagnostics implements IDiagnose {

    private static final long MIN_FREE_SPACE_BYTES = 200 * 1024 * 1024; // 200 MB
    private final File probeTarget = resolveProbeTarget();

    @Override
    public String getName() {
        return "DiskSpaceDiagnosticsV2";
    }

    @Override
    public String getDescription() {
        return "Validates that the filesystem has a safe free-space buffer.";
    }

    @Override
    public Diagnostics run() {
        var diagnostics = new Diagnostics();
        diagnostics.setName(getName());
        diagnostics.setDescription(getDescription());

        try {
            var freeSpace = probeTarget.getFreeSpace();
            var hasEnoughSpace = freeSpace >= MIN_FREE_SPACE_BYTES;
            diagnostics.setSuccess(hasEnoughSpace);
            diagnostics.setErrorMessage(hasEnoughSpace ? null :
                    "Low disk space: " + freeSpace + " bytes available on " + probeTarget.getPath());
        } catch (Exception ex) {
            diagnostics.setSuccess(false);
            diagnostics.setErrorMessage(ex.getMessage());
        }

        return diagnostics;
    }

    private File resolveProbeTarget() {
        Iterator<java.nio.file.Path> roots = FileSystems.getDefault().getRootDirectories().iterator();
        return roots.hasNext() ? roots.next().toFile() : new File("/");
    }
}
