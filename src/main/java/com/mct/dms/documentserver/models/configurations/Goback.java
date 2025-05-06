/**
 *
 * (c) Copyright Ascensio System SIA 2024
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 *
 */

package com.mct.dms.documentserver.models.configurations;

import com.mct.dms.documentserver.storage.FileStoragePathBuilder;
import jakarta.annotation.PostConstruct;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@Scope("prototype")
public class Goback { // the settings for the Open file location menu button and upper right corner
                      // button

//    @Autowired
//    private FileStoragePathBuilder storagePathBuilder;

    private final FileStoragePathBuilder fileStoragePathBuilder;

    // Constructor-based Dependency Injection
    @Autowired
    public Goback(FileStoragePathBuilder fileStoragePathBuilder) {
        this.fileStoragePathBuilder = fileStoragePathBuilder;
    }

//    @Value("${url.index}")
//    private String indexMapping;
//
//    @Getter
//    private String url; /*
//                         * the absolute URL to the website address which will be opened
//                         * when clicking the Open file location menu button
//                         */
//
////    @PostConstruct
////    private void init() {
////        this.url = storagePathBuilder.getServerUrl(false) + indexMapping;
////    }
//@PostConstruct
//private void init() {
//    log.debug("Initializing Goback bean");
//    if (fileStoragePathBuilder == null) {
//        log.error("FileStoragePathBuilder is not initialized");
//        throw new IllegalStateException("FileStoragePathBuilder is not initialized");
//    }
//    if (indexMapping == null) {
//        log.error("indexMapping is not set");
//        throw new IllegalStateException("indexMapping is not set");
//    }
//    this.url = fileStoragePathBuilder.getServerUrl(false) + indexMapping;
//    log.info("Goback URL initialized: {}", this.url);
//}




    @Value("${frontend.base.url}")
    private String baseUrl;

    @Value("${url.frontend}")
    private String indexMapping;

    @Getter
    private String url;

    @PostConstruct
    private void init() {
        log.debug("Initializing Goback bean");
        if (fileStoragePathBuilder == null) {
            log.error("FileStoragePathBuilder is not initialized");
            throw new IllegalStateException("FileStoragePathBuilder is not initialized");
        }
        if (indexMapping == null) {
            log.error("indexMapping is not set");
            throw new IllegalStateException("indexMapping is not set");
        }
        this.url = baseUrl + indexMapping;
        log.info("Goback URL initialized: {}", this.url);
    }
}

