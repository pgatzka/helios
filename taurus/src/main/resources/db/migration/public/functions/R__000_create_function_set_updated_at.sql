CREATE OR REPLACE FUNCTION public.set_updated_at() RETURNS TRIGGER AS
$$
BEGIN
    new.updated_at = NOW();
RETURN new;
END;
$$ LANGUAGE plpgsql;
