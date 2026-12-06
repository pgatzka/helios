CREATE TABLE public.schema_info
(
    id             BIGINT                   NOT NULL GENERATED ALWAYS AS IDENTITY,
    created_at     TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    updated_at     TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    key            UUID                     NOT NULL DEFAULT uuidv7(),
    info_source_id BIGINT                   NOT NULL,
    name           VARCHAR(255)             NOT NULL,
    CONSTRAINT pk_schema_info PRIMARY KEY (id),
    CONSTRAINT uk_schema_info__key UNIQUE (key),
    CONSTRAINT uk_schema_info__info_source_id__name UNIQUE (info_source_id, name),
    CONSTRAINT fk_schema_info__info_source_id FOREIGN KEY (info_source_id) REFERENCES public.info_source (id)
);
