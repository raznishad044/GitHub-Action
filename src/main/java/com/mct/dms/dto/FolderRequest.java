package com.mct.dms.dto;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.mct.dms.entities.Subfolder;
import lombok.*;
import org.springframework.stereotype.Component;

import java.util.List;


@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Data
public class FolderRequest {
    private String name;
    private Long parentId;





}
