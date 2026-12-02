package com.moaskkyo.server.global.client.neis;

import com.moaskkyo.server.global.error.BusinessException;
import com.moaskkyo.server.global.error.ErrorCode;
import java.util.Set;
import java.util.TreeSet;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

@Component
@RequiredArgsConstructor
public class NeisSubjectClient {

    private static final int PAGE_SIZE = 1000;
    private static final String URL = "https://open.neis.go.kr/hub/hisTimetable"
            + "?KEY={key}&Type=json&pIndex={page}&pSize={size}"
            + "&ATPT_OFCDC_SC_CODE={office}&SD_SCHUL_CODE={school}&AY={year}";

    private final RestClient restClient;
    private final JsonMapper jsonMapper;
    private final NeisProperties properties;

    public Set<String> getNames(String office, String school, int year) {
        Set<String> names = new TreeSet<>();
        if (properties.apiKey() == null || properties.apiKey().isBlank()) {
            throw new BusinessException(ErrorCode.EXTERNAL_API_ERROR);
        }
        try {
            for (int page = 1; ; page++) {
                String body = restClient.get()
                        .uri(URL, properties.apiKey(), page, PAGE_SIZE, office, school, year)
                        .retrieve().body(String.class);
                if (body == null || body.isBlank()) {
                    throw new BusinessException(ErrorCode.EXTERNAL_API_ERROR);
                }
                JsonNode root = jsonMapper.readTree(body);
                if (page == 1 && "INFO-200".equals(root.path("RESULT").path("CODE").asString(""))) {
                    return names;
                }
                JsonNode data = root.path("hisTimetable");
                JsonNode header = data.path(0).path("head");
                int total = header.path(0).path("list_total_count").asInt(-1);
                JsonNode rows = data.path(1).path("row");
                long remaining = total - (long) (page - 1) * PAGE_SIZE;
                if (!"INFO-000".equals(header.path(1).path("RESULT").path("CODE").asString(""))
                        || remaining <= 0 || !rows.isArray() || rows.size() != Math.min(PAGE_SIZE, remaining)) {
                    throw new BusinessException(ErrorCode.EXTERNAL_API_ERROR);
                }
                for (JsonNode row : rows) {
                    String name = row.path("ITRT_CNTNT").asString("").strip();
                    if (!name.isEmpty()) {
                        names.add(name);
                    }
                }
                if (remaining <= PAGE_SIZE) {
                    return names;
                }
            }
        } catch (RestClientException | JacksonException e) {
            throw new BusinessException(ErrorCode.EXTERNAL_API_ERROR);
        }
    }
}
