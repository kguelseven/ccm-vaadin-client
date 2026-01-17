package org.korhan.ccm.api;

import org.korhan.ccm.config.CcmProperties;
import org.korhan.ccm.model.AttachmentResponse;
import org.korhan.ccm.model.CaseNoteRequest;
import org.korhan.ccm.model.CaseNoteResponse;
import org.korhan.ccm.model.CasePriority;
import org.korhan.ccm.model.CaseRequest;
import org.korhan.ccm.model.CaseResponse;
import org.korhan.ccm.model.CaseStatus;
import org.korhan.ccm.model.TagDto;
import org.korhan.ccm.model.TaskRequest;
import org.korhan.ccm.model.TaskResponse;
import org.korhan.ccm.model.TaskStatus;
import org.korhan.ccm.session.SessionCredentials;
import org.korhan.ccm.session.SessionUtils;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Service
public class CcmApiClient {
    private final RestTemplate restTemplate;
    private final String baseUrl;

    public CcmApiClient(RestTemplate restTemplate, CcmProperties properties) {
        this.restTemplate = restTemplate;
        this.baseUrl = properties.getBaseUrl();
    }

    public List<CaseResponse> getCases(CaseStatus status,
                                      CasePriority priority,
                                      Long assigneeId,
                                      Long customerId,
                                      List<String> tags,
                                      String dateFrom,
                                      String dateTo) {
        UriComponentsBuilder builder = UriComponentsBuilder.fromHttpUrl(baseUrl)
                .path("/cases");

        Optional.ofNullable(status).ifPresent(value -> builder.queryParam("status", value));
        Optional.ofNullable(priority).ifPresent(value -> builder.queryParam("priority", value));
        Optional.ofNullable(assigneeId).ifPresent(value -> builder.queryParam("assigneeId", value));
        Optional.ofNullable(customerId).ifPresent(value -> builder.queryParam("customerId", value));
        if (tags != null && !tags.isEmpty()) {
            builder.queryParam("tags", tags);
        }
        if (dateFrom != null && !dateFrom.isBlank()) {
            builder.queryParam("dateFrom", dateFrom);
        }
        if (dateTo != null && !dateTo.isBlank()) {
            builder.queryParam("dateTo", dateTo);
        }

        ResponseEntity<List<CaseResponse>> response = restTemplate.exchange(
                builder.build().toUri(),
                HttpMethod.GET,
                new HttpEntity<>(authHeaders()),
                new ParameterizedTypeReference<>() {
                });
        return response.getBody() == null ? Collections.emptyList() : response.getBody();
    }

    public CaseResponse createCase(CaseRequest request) {
        return restTemplate.exchange(
                baseUrl + "/cases",
                HttpMethod.POST,
                new HttpEntity<>(request, authHeaders()),
                CaseResponse.class
        ).getBody();
    }

    public CaseResponse updateCase(Long id, CaseRequest request) {
        return restTemplate.exchange(
                baseUrl + "/cases/" + id,
                HttpMethod.PUT,
                new HttpEntity<>(request, authHeaders()),
                CaseResponse.class
        ).getBody();
    }

    public void deleteCase(Long id) {
        restTemplate.exchange(
                baseUrl + "/cases/" + id,
                HttpMethod.DELETE,
                new HttpEntity<>(authHeaders()),
                Void.class
        );
    }

    public CaseResponse changeCaseStatus(Long id, CaseStatus status) {
        UriComponentsBuilder builder = UriComponentsBuilder.fromHttpUrl(baseUrl)
                .path("/cases/").path(id.toString()).path("/status")
                .queryParam("status", status);
        return restTemplate.exchange(
                builder.build().toUri(),
                HttpMethod.PUT,
                new HttpEntity<>(authHeaders()),
                CaseResponse.class
        ).getBody();
    }

    public CaseResponse assignCase(Long id, Long userId) {
        UriComponentsBuilder builder = UriComponentsBuilder.fromHttpUrl(baseUrl)
                .path("/cases/").path(id.toString()).path("/assign")
                .queryParam("userId", userId);
        return restTemplate.exchange(
                builder.build().toUri(),
                HttpMethod.PUT,
                new HttpEntity<>(authHeaders()),
                CaseResponse.class
        ).getBody();
    }

    public List<TaskResponse> getTasks(Long caseId) {
        ResponseEntity<List<TaskResponse>> response = restTemplate.exchange(
                baseUrl + "/cases/" + caseId + "/tasks",
                HttpMethod.GET,
                new HttpEntity<>(authHeaders()),
                new ParameterizedTypeReference<>() {
                });
        return response.getBody() == null ? Collections.emptyList() : response.getBody();
    }

    public TaskResponse createTask(Long caseId, TaskRequest request) {
        return restTemplate.exchange(
                baseUrl + "/cases/" + caseId + "/tasks",
                HttpMethod.POST,
                new HttpEntity<>(request, authHeaders()),
                TaskResponse.class
        ).getBody();
    }

    public TaskResponse updateTask(Long id, TaskRequest request) {
        return restTemplate.exchange(
                baseUrl + "/tasks/" + id,
                HttpMethod.PUT,
                new HttpEntity<>(request, authHeaders()),
                TaskResponse.class
        ).getBody();
    }

    public void deleteTask(Long id) {
        restTemplate.exchange(
                baseUrl + "/tasks/" + id,
                HttpMethod.DELETE,
                new HttpEntity<>(authHeaders()),
                Void.class
        );
    }

    public TaskResponse changeTaskStatus(Long id, TaskStatus status) {
        UriComponentsBuilder builder = UriComponentsBuilder.fromHttpUrl(baseUrl)
                .path("/tasks/").path(id.toString()).path("/status")
                .queryParam("status", status);
        return restTemplate.exchange(
                builder.build().toUri(),
                HttpMethod.PUT,
                new HttpEntity<>(authHeaders()),
                TaskResponse.class
        ).getBody();
    }

    public TaskResponse assignTask(Long id, Long userId) {
        UriComponentsBuilder builder = UriComponentsBuilder.fromHttpUrl(baseUrl)
                .path("/tasks/").path(id.toString()).path("/assign")
                .queryParam("userId", userId);
        return restTemplate.exchange(
                builder.build().toUri(),
                HttpMethod.PUT,
                new HttpEntity<>(authHeaders()),
                TaskResponse.class
        ).getBody();
    }

    public List<TagDto> getCaseTags(Long caseId) {
        ResponseEntity<List<TagDto>> response = restTemplate.exchange(
                baseUrl + "/cases/" + caseId + "/tags",
                HttpMethod.GET,
                new HttpEntity<>(authHeaders()),
                new ParameterizedTypeReference<>() {
                });
        return response.getBody() == null ? Collections.emptyList() : response.getBody();
    }

    public TagDto addTag(Long caseId, TagDto tag) {
        return restTemplate.exchange(
                baseUrl + "/cases/" + caseId + "/tags",
                HttpMethod.POST,
                new HttpEntity<>(tag, authHeaders()),
                TagDto.class
        ).getBody();
    }

    public void removeTag(Long caseId, Long tagId) {
        restTemplate.exchange(
                baseUrl + "/cases/" + caseId + "/tags/" + tagId,
                HttpMethod.DELETE,
                new HttpEntity<>(authHeaders()),
                Void.class
        );
    }

    public List<CaseNoteResponse> getNotes(Long caseId) {
        ResponseEntity<List<CaseNoteResponse>> response = restTemplate.exchange(
                baseUrl + "/cases/" + caseId + "/notes",
                HttpMethod.GET,
                new HttpEntity<>(authHeaders()),
                new ParameterizedTypeReference<>() {
                });
        return response.getBody() == null ? Collections.emptyList() : response.getBody();
    }

    public CaseNoteResponse addNote(Long caseId, CaseNoteRequest request) {
        return restTemplate.exchange(
                baseUrl + "/cases/" + caseId + "/notes",
                HttpMethod.POST,
                new HttpEntity<>(request, authHeaders()),
                CaseNoteResponse.class
        ).getBody();
    }

    public void deleteNote(Long noteId) {
        restTemplate.exchange(
                baseUrl + "/notes/" + noteId,
                HttpMethod.DELETE,
                new HttpEntity<>(authHeaders()),
                Void.class
        );
    }

    public List<AttachmentResponse> getAttachments(Long caseId) {
        ResponseEntity<List<AttachmentResponse>> response = restTemplate.exchange(
                baseUrl + "/cases/" + caseId + "/attachments",
                HttpMethod.GET,
                new HttpEntity<>(authHeaders()),
                new ParameterizedTypeReference<>() {
                });
        return response.getBody() == null ? Collections.emptyList() : response.getBody();
    }

    public AttachmentResponse uploadAttachment(Long caseId, String filename, String mimeType, byte[] bytes) {
        MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
        ByteArrayResource resource = new ByteArrayResource(bytes) {
            @Override
            public String getFilename() {
                return filename;
            }
        };

        HttpHeaders fileHeaders = new HttpHeaders();
        fileHeaders.setContentType(mimeType == null ? MediaType.APPLICATION_OCTET_STREAM : MediaType.parseMediaType(mimeType));
        fileHeaders.setContentDispositionFormData("file", filename);
        body.add("file", new HttpEntity<>(resource, fileHeaders));

        HttpHeaders headers = authHeaders();
        headers.setContentType(MediaType.MULTIPART_FORM_DATA);

        return restTemplate.exchange(
                baseUrl + "/cases/" + caseId + "/attachments",
                HttpMethod.POST,
                new HttpEntity<>(body, headers),
                AttachmentResponse.class
        ).getBody();
    }

    public void deleteAttachment(Long id) {
        restTemplate.exchange(
                baseUrl + "/attachments/" + id,
                HttpMethod.DELETE,
                new HttpEntity<>(authHeaders()),
                Void.class
        );
    }

    public DownloadedAttachment downloadAttachment(Long id) {
        ResponseEntity<byte[]> response = restTemplate.exchange(
                baseUrl + "/attachments/" + id + "/download",
                HttpMethod.GET,
                new HttpEntity<>(authHeaders()),
                byte[].class
        );
        MediaType contentType = response.getHeaders().getContentType();
        return new DownloadedAttachment(response.getBody(), contentType);
    }

    private HttpHeaders authHeaders() {
        SessionCredentials credentials = SessionUtils.getCredentials()
                .orElseThrow(() -> new IllegalStateException("No credentials in session"));
        HttpHeaders headers = new HttpHeaders();
        headers.setBasicAuth(credentials.username(), credentials.password());
        headers.setAccept(List.of(MediaType.APPLICATION_JSON));
        return headers;
    }

    public static class DownloadedAttachment {
        private final byte[] data;
        private final MediaType contentType;

        public DownloadedAttachment(byte[] data, MediaType contentType) {
            this.data = data == null ? new byte[0] : data;
            this.contentType = contentType == null ? MediaType.APPLICATION_OCTET_STREAM : contentType;
        }

        public byte[] getData() {
            return data;
        }

        public MediaType getContentType() {
            return contentType;
        }
    }
}
