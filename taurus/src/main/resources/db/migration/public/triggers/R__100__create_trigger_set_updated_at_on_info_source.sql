CREATE OR REPLACE TRIGGER set_updated_at
    BEFORE UPDATE
    ON public.info_source
    FOR EACH ROW
    WHEN (old IS DISTINCT FROM new)
EXECUTE FUNCTION public.set_updated_at();
