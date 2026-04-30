package com.personal.webscrape.dto;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class BoxOfficeResponseDTO {
    List<BoxOfficeResponse> data;
}
