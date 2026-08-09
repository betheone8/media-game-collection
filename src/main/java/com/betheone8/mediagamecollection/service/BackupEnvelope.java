package com.betheone8.mediagamecollection.service;

import java.util.List;

public record BackupEnvelope(
        String format,
        int version,
        String exportedAt,
        List<BackupItemRecord> items
) {
}
