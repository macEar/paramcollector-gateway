package com.macear.paramcollector.gateway.service;

import com.macear.paramcollector.gateway.dto.PageResponse;
import com.macear.paramcollector.gateway.dto.ParamLocation;
import com.macear.paramcollector.gateway.dto.ParamStatsResponse;
import com.macear.paramcollector.gateway.dto.ParamStatsSort;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.io.Writer;
import java.util.List;
import java.util.UUID;

@Service
public class StatsQueryService {

    private final JdbcTemplate jdbcTemplate;

    public StatsQueryService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public PageResponse<ParamStatsResponse> getParams(
            UUID collectionId,
            int page,
            int size,
            ParamStatsSort sort,
            String direction,
            List<ParamLocation> locations) {

        List<String> locationNames = toLocationNames(locations);
        boolean hasLocations = !locationNames.isEmpty();

        int offset = page * size;

        String orderBy = switch (sort) {
            case score -> "score";
            case unique_hosts -> "unique_hosts";
            case unique_endpoints -> "unique_endpoints";
            case unique_methods -> "unique_methods";
            case unique_contexts -> "unique_contexts";
            case param_name -> "param_name";
        };

        String where = """
                WHERE collection_id = toUUID(?) AND param_name != ''
                """ + (hasLocations ? " AND has(?, location) " : "");

        String baseAgg = """
                SELECT
                    param_name,
                    location,
                    uniqCombined64Merge(hosts_state) AS unique_hosts,
                    uniqCombined64Merge(endpoints_state) AS unique_endpoints,
                    uniqCombined64Merge(methods_state) as unique_methods,
                    uniqExactMerge(contexts_state) AS unique_contexts,
                    (
                        log(1 + unique_hosts) * 4 +
                        log(1 + unique_endpoints) * 2 +
                        log(1 + unique_contexts) * 1 +
                        log(1 + unique_methods) * 0.5
                    ) AS score
                FROM stats_agg
                """ + where + """
                GROUP BY
                    param_name,
                    location
                """;

        String dataSql = """
                SELECT *
                FROM
                (
                """ + baseAgg + """
                )
                ORDER BY""" + " " + orderBy + " " + direction + " " + """
                LIMIT ? OFFSET ?
                """;

        String countSql = """
                SELECT count()
                FROM
                (
                """ + baseAgg + """
                )
                """;

        Object[] dataArgs = hasLocations
                ? new Object[]{collectionId.toString(), locationNames.toArray(new String[0]), size, offset}
                : new Object[]{collectionId.toString(), size, offset};

        Object[] countArgs = hasLocations
                ? new Object[]{collectionId.toString(), locationNames.toArray(new String[0])}
                : new Object[]{collectionId.toString()};

        List<ParamStatsResponse> items = jdbcTemplate.query(dataSql, (rs, rowNum) -> new ParamStatsResponse(
                rs.getString("param_name"),
                rs.getString("location"),
                rs.getLong("unique_hosts"),
                rs.getLong("unique_endpoints"),
                rs.getLong("unique_methods"),
                rs.getLong("unique_contexts"),
                rs.getDouble("score")
        ), dataArgs);

        Long total = jdbcTemplate.queryForObject(countSql, Long.class, countArgs);

        return new PageResponse<>(
                items,
                page,
                size,
                total == null ? 0 : total
        );
    }

    public void streamWordlist(
            UUID collectionId,
            int limit,
            List<ParamLocation> locations,
            Writer writer
    ) {
        List<String> locationNames = toLocationNames(locations);
        boolean hasLocations = !locationNames.isEmpty();

        String sql = """
            SELECT param_name
            FROM
            (
                SELECT
                    param_name,
                    max(score) AS best_score
                FROM
                (
                    SELECT
                        param_name,
                        location,
                        (
                            log(1 + uniqCombined64Merge(hosts_state)) * 4 +
                            log(1 + uniqCombined64Merge(endpoints_state)) * 2 +
                            log(1 + uniqExactMerge(contexts_state)) * 1 +
                            log(1 + uniqCombined64Merge(methods_state)) * 0.5
                        ) AS score
                    FROM stats_agg
                    WHERE collection_id = ?
                    """ + (hasLocations ? " AND has(?, location) " : "") + """
                    GROUP BY
                        param_name,
                        location
                )
                GROUP BY param_name
                ORDER BY best_score DESC
                LIMIT ?
            )
            """;

        Object[] args = hasLocations
                ? new Object[]{collectionId.toString(), locationNames.toArray(new String[0]), limit}
                : new Object[]{collectionId.toString(), limit};

        jdbcTemplate.query(sql, rs -> {
            String word = rs.getString("param_name");

            if (word != null && !word.isBlank()) {
                writeWord(writer, word);
            }
        }, args);
    }

    private List<String> toLocationNames(List<ParamLocation> locations) {
        if (locations == null || locations.isEmpty()) {
            return List.of();
        }

        return locations.stream()
                .map(Enum::name)
                .toList();
    }

    private void writeWord(Writer writer, String word) {
        try {
            writer.write(word);
            writer.write('\n');
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
