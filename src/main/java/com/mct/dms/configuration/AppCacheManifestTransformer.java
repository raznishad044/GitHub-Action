package com.mct.dms.configuration;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.core.io.Resource;
import org.springframework.util.FileCopyUtils;
import org.springframework.web.servlet.resource.ResourceTransformer;
import org.springframework.web.servlet.resource.ResourceTransformerChain;
import org.springframework.web.servlet.resource.TransformedResource;

import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;

public class AppCacheManifestTransformer implements ResourceTransformer {
    @Override
    public Resource transform(HttpServletRequest request, Resource resource, ResourceTransformerChain transformerChain) throws IOException {

            resource = transformerChain.transform(request, resource);

            // Only transform manifest files
            if (!resource.getFilename().endsWith(".appcache")) {
                return resource;
            }

            // Read the manifest content
            String content;
            try (Reader reader = new InputStreamReader(resource.getInputStream(), StandardCharsets.UTF_8)) {
                content = FileCopyUtils.copyToString(reader);
            }

            // Add timestamp to prevent caching issues
            String timestamp = "\n# Version: " + System.currentTimeMillis();
            content = content + timestamp;

            return new TransformedResource(resource, content.getBytes(StandardCharsets.UTF_8));
        }

}
