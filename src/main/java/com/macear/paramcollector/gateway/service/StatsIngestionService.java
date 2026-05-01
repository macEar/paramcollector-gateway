package com.macear.paramcollector.gateway.service;

import com.macear.paramcollector.gateway.dto.BatchRequest;
import com.macear.paramcollector.gateway.dto.ObservationItem;
import org.springframework.stereotype.Service;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.UUID;
import java.util.LinkedHashMap;
import java.util.Map;

@Service
public class StatsIngestionService {

    private final DataSource dataSource;

    public StatsIngestionService(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public int ingest(UUID collectionId, BatchRequest request) {
        Map<ObservationKey, ObservationItem> deduplicated = new LinkedHashMap<>();

        for (ObservationItem item : request.getItems()) {
            ObservationKey key = new ObservationKey(
                    item.getHostHash(),
                    item.getEndpointHash(),
                    item.getContextHash(),
                    item.getMethodHash(),
                    item.getLocation(),
                    item.getParamName()
            );

            deduplicated.putIfAbsent(key, item);
        }

        if (deduplicated.isEmpty()) {
            return 0;
        }

        String sql = """
                INSERT INTO stats_agg
                SELECT
                    collection_id,
                    param_name,
                    location,
                    uniqCombined64State(host_hash) AS hosts_state,
                    uniqCombined64State(endpoint_hash) AS endpoints_state,
                    uniqCombined64State(method_hash) AS methods_state,
                    uniqExactState(context_hash) AS contexts_state
                FROM input(
                    'collection_id UUID,
                    param_name String,
                    location String,
                    host_hash UInt64,
                    endpoint_hash UInt64,
                    method_hash UInt64,
                    context_hash UInt64'
                )
                GROUP BY
                    collection_id,
                    param_name,
                    location
                """;

        try (Connection connection = dataSource.getConnection();
            PreparedStatement ps = connection.prepareStatement(sql)) {

            for (ObservationItem item : deduplicated.values()) {
                ps.setString(1, collectionId.toString());
                ps.setString(2, item.getParamName());
                ps.setString(3, item.getLocation().name());
                ps.setLong(4, item.getHostHash());
                ps.setLong(5, item.getEndpointHash());
                ps.setLong(6, item.getMethodHash());
                ps.setLong(7, item.getContextHash());
                ps.addBatch();
            }

            ps.executeBatch();
            return deduplicated.size();

        } catch (SQLException e) {
            throw new RuntimeException("Failed to ingest observations batch", e);
        }
    }
}
