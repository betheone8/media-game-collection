package com.betheone8.mediagamecollection.service;

import com.betheone8.mediagamecollection.domain.MediaType;

public record ExhibitionMediaCount(MediaType mediaType, long count, int percent) {
}
