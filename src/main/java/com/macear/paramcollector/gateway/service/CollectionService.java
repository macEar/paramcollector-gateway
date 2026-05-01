package com.macear.paramcollector.gateway.service;

import com.macear.paramcollector.gateway.dto.CollectionResponse;
import com.macear.paramcollector.gateway.dto.CreateCollectionRequest;
import com.macear.paramcollector.gateway.dto.PageResponse;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class CollectionService {

    private final JdbcTemplate jdbcTemplate;

    public CollectionService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public CollectionResponse create(CreateCollectionRequest request) {
        UUID id = generateUniqueCollectionId();
        String description = request.description() == null ? "" : request.description();

        jdbcTemplate.update("""
                INSERT INTO collections (collection_id, name, description)
                VALUES (toUUID(?), ?, ?)
                """,
                id.toString(),
                request.name(),
                description);

        return new CollectionResponse(id, request.name(), description);
    }

    public PageResponse<CollectionResponse> list(int page, int size) {
        int offset = page * size;

        Long total = jdbcTemplate.queryForObject(
                "SELECT count() FROM collections",
                Long.class
        );

        List<CollectionResponse> items = jdbcTemplate.query("""
                SELECT collection_id, name, description
                FROM collections
                ORDER BY name, collection_id
                LIMIT ? OFFSET ?
                """,
                (rs, rowNum) -> new CollectionResponse(
                        UUID.fromString(rs.getString("collection_id")),
                        rs.getString("name"),
                        rs.getString("description")
                ), size, offset);

        return new PageResponse<>(
                items,
                page,
                size,
                total == null ? 0 : total
        );
    }

    public boolean delete(UUID collectionId) {
        if (!exists(collectionId)) {
            return false;
        }

        jdbcTemplate.update("ALTER TABLE collections DELETE WHERE collection_id = toUUID(?)", collectionId.toString());
        jdbcTemplate.update("ALTER TABLE stats_agg DELETE WHERE collection_id = toUUID(?)", collectionId.toString());

        return true;
    }

    public boolean exists(UUID collectionId) {
        Integer count = jdbcTemplate.queryForObject("""
                SELECT count()
                FROM collections
                WHERE collection_id = toUUID(?)
                """, Integer.class, collectionId.toString());

        return count != null && count > 0;
    }

    public boolean cleanup(UUID collectionId, int keepTop, String location) {
        if (!exists(collectionId)) {
            return false;
        }

        boolean hasLocation = location != null && !location.isBlank();

        String sql = """
                ALTER TABLE stats_agg DELETE
                WHERE collection_id = toUUID(?)
                """ + (hasLocation ? " AND location = ? " : "") + """
                AND param_name NOT IN (
                    SELECT param_name
                    FROM (
                        SELECT
                            param_name,
                            max(score) AS best_score
                        FROM (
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
                            WHERE collection_id = toUUID(?)
                """ + (hasLocation ? " AND location = ? " : "") + """
                            GROUP BY
                                param_name,
                                location
                        )
                        GROUP BY param_name
                        ORDER BY best_score DESC
                        LIMIT ?
                    )
                )
                """;

        if (hasLocation) {
            jdbcTemplate.update(
                    sql,
                    collectionId.toString(),
                    location,
                    collectionId.toString(),
                    location,
                    keepTop
            );
        } else {
            jdbcTemplate.update(
                    sql,
                    collectionId.toString(),
                    collectionId.toString(),
                    keepTop
            );
        }

        return true;
    }

    private UUID generateUniqueCollectionId() {
        for (int attempt = 0; attempt < 5; attempt++) {
            UUID id = UUID.randomUUID();

            if (!exists(id)) {
                return id;
            }
        }

        throw new IllegalStateException("Failed to generate unique collection_id");
    }
}
