package com.group5.movietheater.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FileDownloadDTO {
    private String fileName;
    private String fileType;
    private String downloadUrl;
    private byte[] fileContent;
}
