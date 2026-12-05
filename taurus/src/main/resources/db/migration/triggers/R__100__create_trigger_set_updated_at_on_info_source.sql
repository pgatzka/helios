CREATE OR REPLACE TRIGGER set_updated_at
    BEFORE UPDATE
    ON info_source
    FOR EACH ROW
    WHEN (old IS DISTINCT FROM new)
EXECUTE FUNCTION set_updated_at();
