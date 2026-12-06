CREATE TABLE public.table_info
(
    id             BIGINT                   NOT NULL GENERATED ALWAYS AS IDENTITY,
    created_at     TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    updated_at     TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    key            UUID                     NOT NULL DEFAULT uuidv7(),
    schema_info_id BIGINT                   NOT NULL,
    name           VARCHAR(255)             NOT NULL,
    CONSTRAINT pk_table_info PRIMARY KEY (id),
    CONSTRAINT uk_table_info__key UNIQUE (key),
    CONSTRAINT uk_table_info__schema_info_id__name UNIQUE (schema_info_id, name),
    CONSTRAINT fk_table_info__schema_info_id FOREIGN KEY (schema_info_id) REFERENCES public.schema_info (id)
);
