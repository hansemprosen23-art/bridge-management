-- JTG initial inspection is managed as one record per bridge.
-- Run after confirming there are no duplicate bridge_id values.
IF NOT EXISTS (
    SELECT 1 FROM sys.indexes
    WHERE name = 'UX_initial_inspections_bridge_id'
      AND object_id = OBJECT_ID('initial_inspections')
)
BEGIN
    CREATE UNIQUE INDEX UX_initial_inspections_bridge_id
        ON initial_inspections(bridge_id);
END
GO
