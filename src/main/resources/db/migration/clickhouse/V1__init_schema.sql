CREATE TABLE IF NOT EXISTS collections
(
    collection_id UUID,
    name String,
    description String
)
ENGINE = MergeTree
ORDER BY collection_id;

CREATE TABLE IF NOT EXISTS stats_agg
(
    collection_id UUID,
    param_name String,
    location LowCardinality(String),
    -- aggregate states
    hosts_state AggregateFunction(uniqCombined64, UInt64),
    endpoints_state AggregateFunction(uniqCombined64, UInt64),
    methods_state AggregateFunction(uniqCombined64, UInt64),
    contexts_state AggregateFunction(uniqExact, UInt64)
)
ENGINE = AggregatingMergeTree
ORDER BY (
    collection_id,
    location,
    param_name
);