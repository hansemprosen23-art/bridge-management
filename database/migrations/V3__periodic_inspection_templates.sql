USE BridgeInspectionDB;
GO

/* The Appendix C defect-photo reference is additive and preserves all records. */
IF COL_LENGTH('periodic_inspection_items', 'photo_reference') IS NULL
BEGIN
    ALTER TABLE periodic_inspection_items ADD photo_reference NVARCHAR(500) NULL;
END
GO
