package com.betheone8.mediagamecollection.service;

import com.betheone8.mediagamecollection.web.form.CollectionItemForm;

import java.util.List;

public record SmartFillResult(
        CollectionItemForm form,
        List<String> matchedFields,
        List<String> warnings,
        List<String> unmatchedLines
) {

    public int matchedFieldCount() {
        return matchedFields.size();
    }
}
